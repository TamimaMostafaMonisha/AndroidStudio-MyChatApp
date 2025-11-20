package com.tclk.mychatapp.Adaptors;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tclk.mychatapp.Models.User;
import com.tclk.mychatapp.R;

import java.util.ArrayList;
import java.util.List;

public class UsersAdaptor extends RecyclerView.Adapter<UsersAdaptor.UserViewHolder> {
    private List<User> users;
    private OnUserClickListener onUserClickListener;
    private int[] avatarColors = {
            Color.parseColor("#FF5733"), Color.parseColor("#33FF57"),
            Color.parseColor("#3357FF"), Color.parseColor("#F333FF"),
            Color.parseColor("#FF33A1"), Color.parseColor("#33FFF3"),
            Color.parseColor("#FFD733"), Color.parseColor("#8D33FF")
    };

    public UsersAdaptor(List<User> users, OnUserClickListener onUserClickListener) {
        this.users = users != null ? users : new ArrayList<>();
        this.onUserClickListener = onUserClickListener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.bind(user, onUserClickListener, avatarColors);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public void setUsers(List<User> users) {
        this.users = users != null ? users : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        private TextView userName, userEmail, userStatus, userInitial;
        private View onlineIndicator;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.userName);
            userEmail = itemView.findViewById(R.id.userEmail);
            userStatus = itemView.findViewById(R.id.userStatus);
            userInitial = itemView.findViewById(R.id.userInitial);
            onlineIndicator = itemView.findViewById(R.id.onlineIndicator);
        }

        public void bind(User user, OnUserClickListener listener, int[] avatarColors) {
            // Set user name with fallback
            String name = user.getName();
            if (name == null || name.isEmpty()) {
                name = user.getEmail() != null ?
                        user.getEmail().split("@")[0] : "Unknown User";
            }
            userName.setText(name);

            // Set user email
            String email = user.getEmail() != null ? user.getEmail() : "No email";
            userEmail.setText(email);

            // Set user initial for avatar
            if (!name.isEmpty()) {
                String initial = name.substring(0, 1).toUpperCase();
                userInitial.setText(initial);

                // Set random color for avatar based on user name
                int colorIndex = Math.abs(name.hashCode()) % avatarColors.length;
                userInitial.setBackgroundColor(avatarColors[colorIndex]);
            }

            // Set online status
            boolean isOnline = user.getFcmToken() != null && !user.getFcmToken().isEmpty();
            if (isOnline) {
                userStatus.setText("Online");
                userStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
                onlineIndicator.setVisibility(View.VISIBLE);
            } else {
                userStatus.setText("Offline");
                userStatus.setTextColor(itemView.getContext().getColor(android.R.color.darker_gray));
                onlineIndicator.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onUserClick(user);
                }
            });
        }
    }

    public interface OnUserClickListener {
        void onUserClick(User user);
    }
}
