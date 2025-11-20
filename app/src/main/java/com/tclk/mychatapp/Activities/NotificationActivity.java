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
import com.tclk.mychatapp.Adaptors.NotificationAdaptor;
import com.tclk.mychatapp.Models.Notification;
import com.tclk.mychatapp.R;
import com.tclk.mychatapp.Service.NotificationManager;
import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity implements
        NotificationAdaptor.OnNotificationClickListener,
        NotificationManager.NotificationsCallback {

    private RecyclerView recyclerViewNotifications;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private NotificationAdaptor notificationAdaptor;
    private NotificationManager notificationManager;
    private List<Notification> notifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        initializeNotificationManager();
        loadNotifications();
    }

    private void initializeViews() {
        recyclerViewNotifications = findViewById(R.id.recyclerViewNotifications);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        notifications = new ArrayList<>();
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
        notificationAdaptor = new NotificationAdaptor(this);
        recyclerViewNotifications.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewNotifications.setAdapter(notificationAdaptor);
    }

    private void initializeNotificationManager() {
        notificationManager = new NotificationManager();
    }

    private void loadNotifications() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        notificationManager.getNotifications(this);
    }

    @Override
    public void onNotificationsReceived(List<Notification> notifications) {
        progressBar.setVisibility(View.GONE);
        this.notifications = notifications;
        notificationAdaptor.setNotifications(notifications);
        updateEmptyState();
    }

    @Override
    public void onError(String error) {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(this, "Error loading notifications: " + error, Toast.LENGTH_SHORT).show();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (notifications.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onNotificationClick(Notification notification) {
        // Mark as read
        notificationManager.markAsRead(notification.getNotificationId());
        notificationAdaptor.markAsRead(notifications.indexOf(notification));

        // Handle notification click based on type
        switch (notification.getType()) {
            case "message":
                openChat(notification);
                break;
            case "friend_request":
                // Handle friend request
                break;
            default:
                // Handle other notification types
                break;
        }
    }

    private void openChat(Notification notification) {
        if (notification.getSenderId() != null && notification.getSenderName() != null) {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("receiverId", notification.getSenderId());
            intent.putExtra("receiverName", notification.getSenderName());
            startActivity(intent);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh notifications when returning to this activity
        loadNotifications();
    }
}