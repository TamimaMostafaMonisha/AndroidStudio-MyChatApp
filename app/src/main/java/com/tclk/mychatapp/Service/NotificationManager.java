package com.tclk.mychatapp.Service;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.tclk.mychatapp.Models.Notification;
import java.util.*;

public class NotificationManager {
    private static final String TAG = "NotificationManager";
    private FirebaseFirestore db;
    private String currentUserId;

    public NotificationManager() {
        db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            currentUserId = auth.getCurrentUser().getUid();
        }
    }

    public void getNotifications(NotificationsCallback callback) {
        if (currentUserId == null) {
            callback.onError("User not logged in");
            return;
        }

        db.collection("notifications")
                .whereEqualTo("receiverId", currentUserId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Listen failed: " + error);
                        callback.onError(error.getMessage());
                        return;
                    }

                    List<Notification> notifications = new ArrayList<>();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Notification notification = mapToNotification(doc.getData());
                            notification.setNotificationId(doc.getId());
                            notifications.add(notification);
                        }
                    }
                    callback.onNotificationsReceived(notifications);
                });
    }

    public void markAsRead(String notificationId) {
        if (currentUserId == null) return;

        db.collection("notifications").document(notificationId)
                .update("isRead", true)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Notification marked as read"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to mark notification as read: " + e.getMessage()));
    }

    public void markAllAsRead() {
        if (currentUserId == null) return;

        db.collection("notifications")
                .whereEqualTo("receiverId", currentUserId)
                .whereEqualTo("isRead", false)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        batch.update(doc.getReference(), "isRead", true);
                    }
                    batch.commit().addOnSuccessListener(aVoid ->
                            Log.d(TAG, "All notifications marked as read"));
                });
    }

    public void sendMessageNotification(String receiverId, String senderName, String message, String chatId) {
        String notificationId = db.collection("notifications").document().getId();

        Map<String, Object> notificationData = new HashMap<>();
        notificationData.put("notificationId", notificationId);
        notificationData.put("receiverId", receiverId);
        notificationData.put("senderId", currentUserId);
        notificationData.put("senderName", senderName);
        notificationData.put("title", "New Message");
        notificationData.put("message", senderName + ": " + message);
        notificationData.put("type", "message");
        notificationData.put("chatId", chatId);
        notificationData.put("timestamp", System.currentTimeMillis());
        notificationData.put("isRead", false);

        db.collection("notifications").document(notificationId)
                .set(notificationData)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Notification sent"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to send notification: " + e.getMessage()));
    }

    private Notification mapToNotification(Map<String, Object> data) {
        Notification notification = new Notification();

        notification.setNotificationId((String) data.get("notificationId"));
        notification.setTitle((String) data.get("title"));
        notification.setMessage((String) data.get("message"));
        notification.setType((String) data.get("type"));
        notification.setSenderId((String) data.get("senderId"));
        notification.setSenderName((String) data.get("senderName"));
        notification.setChatId((String) data.get("chatId"));

        Object timestamp = data.get("timestamp");
        if (timestamp instanceof Long) {
            notification.setTimestamp((Long) timestamp);
        } else if (timestamp instanceof Double) {
            notification.setTimestamp(((Double) timestamp).longValue());
        }

        Boolean isRead = (Boolean) data.get("isRead");
        notification.setRead(isRead != null ? isRead : false);

        return notification;
    }

    public interface NotificationsCallback {
        void onNotificationsReceived(List<Notification> notifications);
        void onError(String error);
    }
}