package com.tclk.mychatapp.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tclk.mychatapp.Adaptors.ChatListAdaptor;
import com.tclk.mychatapp.Models.Chat;
import com.tclk.mychatapp.R;
import com.tclk.mychatapp.Service.ChatManager;
import java.util.ArrayList;
import java.util.List;

public class ChatListActivity extends AppCompatActivity implements
        ChatListAdaptor.OnChatClickListener,
        ChatManager.ChatsCallback {

    private RecyclerView recyclerViewChats;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabNewChat;

    private ChatListAdaptor chatAdaptor;
    private ChatManager chatManager;
    private List<Chat> chats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        initializeChatManager();
        loadChats();
    }

    private void initializeViews() {
        recyclerViewChats = findViewById(R.id.recyclerViewChats);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        fabNewChat = findViewById(R.id.fabNewChat);
        chats = new ArrayList<>();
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
        chatAdaptor = new ChatListAdaptor(this);
        recyclerViewChats.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewChats.setAdapter(chatAdaptor);
    }

    private void setupClickListeners() {
        fabNewChat.setOnClickListener(v -> openUsersActivity());
    }

    private void initializeChatManager() {
        chatManager = new ChatManager();
    }

    private void loadChats() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        chatManager.getChats(this);
    }

    @Override
    public void onChatsReceived(List<Chat> chats) {
        progressBar.setVisibility(View.GONE);
        this.chats = chats;
        chatAdaptor.setChats(chats);
        updateEmptyState();
    }

    @Override
    public void onError(String error) {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(this, "Error loading chats: " + error, Toast.LENGTH_SHORT).show();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (chats.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onChatClick(Chat chat) {
        // Open chat activity
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("receiverId", chat.getOtherUserId());
        intent.putExtra("receiverName", chat.getOtherUserName());
        intent.putExtra("chatId", chat.getChatId());
        startActivity(intent);
    }

    private void openUsersActivity() {
        Intent intent = new Intent(this, UsersActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh chats when returning to this activity
        loadChats();
    }
}