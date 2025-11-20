package com.tclk.mychatapp.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tclk.mychatapp.Adaptors.UsersAdaptor;
import com.tclk.mychatapp.Models.User;
import com.tclk.mychatapp.R;
import com.tclk.mychatapp.Service.ChatManager;
import java.util.ArrayList;
import java.util.List;

public class UsersActivity extends AppCompatActivity implements
        UsersAdaptor.OnUserClickListener,
        ChatManager.UsersCallback {

    private RecyclerView recyclerViewUsers;
    private EditText etSearch;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private UsersAdaptor usersAdaptor;
    private ChatManager chatManager;
    private List<User> allUsers;
    private List<User> filteredUsers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupSearch();
        initializeChatManager();
        loadUsers();
    }

    private void initializeViews() {
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        etSearch = findViewById(R.id.etSearch);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        allUsers = new ArrayList<>();
        filteredUsers = new ArrayList<>();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        usersAdaptor = new UsersAdaptor(filteredUsers, this);
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewUsers.setAdapter(usersAdaptor);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterUsers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void initializeChatManager() {
        chatManager = new ChatManager();
    }

    private void loadUsers() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        recyclerViewUsers.setVisibility(View.GONE);

        chatManager.getAllUsers(this);
    }

    private void filterUsers(String query) {
        filteredUsers.clear();

        if (query.isEmpty()) {
            filteredUsers.addAll(allUsers);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (User user : allUsers) {
                if (user.getName() != null && user.getName().toLowerCase().contains(lowerCaseQuery) ||
                        user.getEmail() != null && user.getEmail().toLowerCase().contains(lowerCaseQuery)) {
                    filteredUsers.add(user);
                }
            }
        }

        usersAdaptor.setUsers(filteredUsers);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (filteredUsers.isEmpty()) {
            if (etSearch.getText().toString().isEmpty()) {
                tvEmpty.setText("No users found");
            } else {
                tvEmpty.setText("No users match your search");
            }
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerViewUsers.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerViewUsers.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onUsersReceived(List<User> users) {
        progressBar.setVisibility(View.GONE);

        allUsers.clear();
        allUsers.addAll(users);

        filteredUsers.clear();
        filteredUsers.addAll(users);

        usersAdaptor.setUsers(filteredUsers);
        updateEmptyState();

        if (users.isEmpty()) {
            Toast.makeText(this, "No other users found", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Found " + users.size() + " users", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(String error) {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(this, "Error loading users: " + error, Toast.LENGTH_SHORT).show();
        updateEmptyState();
    }

    @Override
    public void onUserClick(User user) {
        // Show loading when starting chat
        progressBar.setVisibility(View.VISIBLE);

        // Create or get existing chat with this user
        chatManager.createOrGetChat(user.getUserId(), new ChatManager.ChatCallback() {
            @Override
            public void onChatReceived(com.tclk.mychatapp.Models.Chat chat) {
                progressBar.setVisibility(View.GONE);
                // Open chat activity
                Intent intent = new Intent(UsersActivity.this, ChatActivity.class);
                intent.putExtra("receiverId", user.getUserId());
                intent.putExtra("receiverName", user.getName());
                intent.putExtra("chatId", chat.getChatId());
                startActivity(intent);
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(UsersActivity.this, "Error starting chat: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh users when returning to this activity
        loadUsers();
    }
}