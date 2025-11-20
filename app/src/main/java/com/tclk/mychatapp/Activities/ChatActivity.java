package com.tclk.mychatapp.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.tclk.mychatapp.Adaptors.MessageAdaptor;
import com.tclk.mychatapp.Models.ChatMessage;
import com.tclk.mychatapp.R;
import com.tclk.mychatapp.Service.ChatManager;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity implements ChatManager.MessagesCallback {

    private RecyclerView recyclerViewMessages;
    private EditText etMessage;
    private ImageButton btnSend;
    private MessageAdaptor messageAdaptor;
    private List<ChatMessage> messages;

    private ChatManager chatManager;
    private FirebaseUser currentUser;

    private String receiverId;
    private String receiverName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Get receiver data from intent
        receiverId = getIntent().getStringExtra("receiverId");
        receiverName = getIntent().getStringExtra("receiverName");

        if (receiverId == null || receiverName == null) {
            Toast.makeText(this, "Error: No receiver data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeFirebase();
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        initializeChatManager();
    }

    private void initializeFirebase() {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
    }

    private void initializeViews() {
        recyclerViewMessages = findViewById(R.id.recyclerViewMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        messages = new ArrayList<>();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(receiverName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        messageAdaptor = new MessageAdaptor(currentUser.getUid());
        recyclerViewMessages.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewMessages.setAdapter(messageAdaptor);
    }

    private void setupClickListeners() {
        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void initializeChatManager() {
        chatManager = new ChatManager();
        // Start listening for messages using YOUR ChatManager
        chatManager.getMessages(receiverId, this);
    }

    private void sendMessage() {
        String messageText = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(messageText)) {
            return;
        }

        // Send message using YOUR ChatManager
        chatManager.sendMessage(receiverId, messageText);
        etMessage.setText("");
    }

    @Override
    public void onMessagesReceived(List<ChatMessage> messages) {
        this.messages = messages;
        messageAdaptor.setMessages(messages);

        // Scroll to bottom
        if (messages.size() > 0) {
            recyclerViewMessages.scrollToPosition(messages.size() - 1);
        }

        // Mark messages as seen using YOUR ChatManager
        markMessagesAsSeen(messages);
    }

    @Override
    public void onError(String error) {
        Toast.makeText(this, "Error: " + error, Toast.LENGTH_SHORT).show();
    }

    private void markMessagesAsSeen(List<ChatMessage> messages) {
        for (ChatMessage message : messages) {
            if (!message.getSenderId().equals(currentUser.getUid()) && !message.isSeen()) {
                chatManager.markMessageAsSeen(message.getMessageId());
            }
        }
    }
}