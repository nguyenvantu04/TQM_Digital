package com.example.tqm_digital.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tqm_digital.R;
import com.example.tqm_digital.admin.view_holder.UserManagerViewHolder;
import com.example.tqm_digital.common.models.User;

import java.util.ArrayList;
import java.util.List;

public class UserManagerAdapter extends RecyclerView.Adapter<UserManagerViewHolder> implements Filterable {

    private List<User> userList;
    private List<User> userListFull;
    private final OnUserClickListener clickListener;
    private final OnUserLongClickListener longClickListener;

    public interface OnUserClickListener {
        void onUserClick(int position);
    }

    public interface OnUserLongClickListener {
        void onUserLongClick(int position);
    }

    public UserManagerAdapter(List<User> userList, OnUserClickListener clickListener, OnUserLongClickListener longClickListener) {
        this.userList = userList;
        this.userListFull = new ArrayList<>(userList);
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public UserManagerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
        return new UserManagerViewHolder(view, clickListener, longClickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull UserManagerViewHolder holder, int position) {
        holder.bind(userList.get(position));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public void setUsers(List<User> users) {
        this.userList = users;
        this.userListFull = new ArrayList<>(users);
        notifyDataSetChanged();
    }

    public User getUserAt(int position) {
        return userList.get(position);
    }

    @Override
    public Filter getFilter() {
        return userFilter;
    }

    private final Filter userFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<User> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(userListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (User user : userListFull) {
                    if (user.getFullName().toLowerCase().contains(filterPattern) ||
                        user.getEmail().toLowerCase().contains(filterPattern)) {
                        filteredList.add(user);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            userList.clear();
            userList.addAll((List<User>) results.values);
            notifyDataSetChanged();
        }
    };
}
