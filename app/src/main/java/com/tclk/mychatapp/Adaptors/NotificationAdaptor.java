package com.tclk.mychatapp.Adaptors;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tclk.mychatapp.Models.Notification;
import com.tclk.mychatapp.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdaptor extends RecyclerView.Adapter<NotificationAdaptor.NotificationViewHolder> {

    private List<Notification> notifications;
    private OnNotificationClickListener listener;
    private SimpleDateFormat timeFormat;

    public NotificationAdaptor(OnNotificationClickListener listener) {
        this.notifications = new ArrayList<>();
        this.listener = listener;
        this.timeFormat = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view, timeFormat);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notifications.get(position);
        holder.bind(notification);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNotificationClick(notification);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications;
        notifyDataSetChanged();
    }

    public void addNotification(Notification notification) {
        notifications.add(0, notification); // Add to top
        notifyItemInserted(0);
    }

    public void markAsRead(int position) {
        if (position >= 0 && position < notifications.size()) {
            notifications.get(position).setRead(true);
            notifyItemChanged(position);
        }
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivNotificationIcon;
        private TextView tvNotificationTitle;
        private TextView tvNotificationMessage;
        private TextView tvNotificationTime;
        private View viewUnread;
        private SimpleDateFormat timeFormat;

        public NotificationViewHolder(@NonNull View itemView, SimpleDateFormat timeFormat) {
            super(itemView);
            this.timeFormat = timeFormat;
            ivNotificationIcon = itemView.findViewById(R.id.ivNotificationIcon);
            tvNotificationTitle = itemView.findViewById(R.id.tvNotificationTitle);
            tvNotificationMessage = itemView.findViewById(R.id.tvNotificationMessage);
            tvNotificationTime = itemView.findViewById(R.id.tvNotificationTime);
            viewUnread = itemView.findViewById(R.id.viewUnread);
        }

        public void bind(Notification notification) {
            // Set notification icon based on type
            switch (notification.getType()) {
                case "message":
                    ivNotificationIcon.setImageResource(R.drawable.ic_message);
                    break;
                case "friend_request":
                    ivNotificationIcon.setImageResource(R.drawable.ic_person_add);
                    break;
                default:
                    ivNotificationIcon.setImageResource(R.drawable.ic_notification);
            }

            tvNotificationTitle.setText(notification.getTitle());
            tvNotificationMessage.setText(notification.getMessage());

            // Format time
            String time = getTimeAgo(notification.getTimestamp());
            tvNotificationTime.setText(time);

            // Show/hide unread indicator
            viewUnread.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);
        }

        private String getTimeAgo(long timestamp) {
            long now = System.currentTimeMillis();
            long diff = now - timestamp;

            if (diff < 60000) { // Less than 1 minute
                return "Just now";
            } else if (diff < 3600000) { // Less than 1 hour
                long minutes = diff / 60000;
                return minutes + " min ago";
            } else if (diff < 86400000) { // Less than 1 day
                long hours = diff / 3600000;
                return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
            } else {
                return timeFormat.format(new Date(timestamp));
            }
        }
    }

    public interface OnNotificationClickListener {
        void onNotificationClick(Notification notification);
    }
}