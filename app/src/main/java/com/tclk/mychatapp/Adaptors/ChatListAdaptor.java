package com.tclk.mychatapp.Adaptors;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tclk.mychatapp.Models.Chat;
import com.tclk.mychatapp.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatListAdaptor extends RecyclerView.Adapter<ChatListAdaptor.ChatViewHolder> {

    private List<Chat> chats;
    private OnChatClickListener listener;
    private int[] avatarColors;
    private SimpleDateFormat timeFormat;

    public ChatListAdaptor(OnChatClickListener listener) {
        this.chats = new ArrayList<>();
        this.listener = listener;
        this.avatarColors = new int[]{
                Color.parseColor("#FF5733"), Color.parseColor("#33FF57"),
                Color.parseColor("#3357FF"), Color.parseColor("#F333FF"),
                Color.parseColor("#FF33A1"), Color.parseColor("#33FFF3"),
                Color.parseColor("#FFD733"), Color.parseColor("#8D33FF")
        };
        this.timeFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        Chat chat = chats.get(position);
        holder.bind(chat, avatarColors);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChatClick(chat);
            }
        });
    }

    @Override
    public int getItemCount() {
        return chats.size();
    }

    public void setChats(List<Chat> chats) {
        this.chats = chats;
        notifyDataSetChanged();
    }

    public void addChat(Chat chat) {
        chats.add(0, chat);
        notifyItemInserted(0);
    }

    public void updateChat(Chat updatedChat) {
        for (int i = 0; i < chats.size(); i++) {
            if (chats.get(i).getChatId().equals(updatedChat.getChatId())) {
                chats.set(i, updatedChat);
                notifyItemChanged(i);
                break;
            }
        }
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        private TextView tvUserName, tvLastMessage, tvTimestamp, tvUnreadCount, tvUserInitial;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvUnreadCount = itemView.findViewById(R.id.tvUnreadCount);
            tvUserInitial = itemView.findViewById(R.id.tvUserInitial);
        }

        public void bind(Chat chat, int[] avatarColors) {
            // Set user name
            String displayName = chat.getOtherUserName() != null ?
                    chat.getOtherUserName() : "Unknown User";
            tvUserName.setText(displayName);

            // Set last message
            if (chat.getLastMessage() != null && !chat.getLastMessage().isEmpty()) {
                String messagePreview = chat.getLastMessage();
                if (messagePreview.length() > 40) {
                    messagePreview = messagePreview.substring(0, 40) + "...";
                }
                tvLastMessage.setText(messagePreview);
            } else {
                tvLastMessage.setText("Start a conversation");
            }

            // Set timestamp
            String time = getTimeAgo(chat.getLastMessageTime());
            tvTimestamp.setText(time);

            // Set unread count
            if (chat.getUnreadCount() > 0) {
                tvUnreadCount.setText(String.valueOf(chat.getUnreadCount()));
                tvUnreadCount.setVisibility(View.VISIBLE);
            } else {
                tvUnreadCount.setVisibility(View.GONE);
            }

            // Set user initial and avatar color
            if (displayName != null && !displayName.isEmpty()) {
                String initial = displayName.substring(0, 1).toUpperCase();
                tvUserInitial.setText(initial);

                int colorIndex = Math.abs(displayName.hashCode()) % avatarColors.length;
                tvUserInitial.setBackgroundColor(avatarColors[colorIndex]);
            }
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
                SimpleDateFormat format = new SimpleDateFormat("MMM dd", Locale.getDefault());
                return format.format(new Date(timestamp));
            }
        }
    }
    public interface OnChatClickListener {
        void onChatClick(Chat chat);
    }
}