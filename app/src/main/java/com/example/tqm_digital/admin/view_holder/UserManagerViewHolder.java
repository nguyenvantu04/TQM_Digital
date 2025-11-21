package com.example.tqm_digital.admin.view_holder;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tqm_digital.R;
import com.example.tqm_digital.admin.adapter.UserManagerAdapter;
import com.example.tqm_digital.common.models.User;

public class UserManagerViewHolder extends RecyclerView.ViewHolder {
    private final TextView tvUsername;
    private final TextView tvEmail;
    private final TextView tvRole;

    public UserManagerViewHolder(@NonNull View itemView, UserManagerAdapter.OnUserClickListener clickListener, UserManagerAdapter.OnUserLongClickListener longClickListener) {
        super(itemView);
        tvUsername = itemView.findViewById(R.id.tvUsername);
        tvEmail = itemView.findViewById(R.id.tvEmail);
        tvRole = itemView.findViewById(R.id.tvRole);

        itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    clickListener.onUserClick(position);
                }
            }
        });

        itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    longClickListener.onUserLongClick(position);
                    return true;
                }
            }
            return false;
        });
    }

    public void bind(User user) {
        tvUsername.setText(user.getFullName());
        tvEmail.setText(user.getEmail());
        tvRole.setText(user.getRole());
    }
}