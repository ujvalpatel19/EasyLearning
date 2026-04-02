package com.example.easylarning;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<User> userList;

    public UserAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_users, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        // Display user index
        holder.indexTextView.setText(String.valueOf(position + 1));

        // Display user name
        holder.nameTextView.setText(user.getName());

        // Display user status: Online or Last Online
        if (user.isOnline()) {
            holder.statusTextView.setText("Online");
        } else {
            // Convert the lastOnline string (timestamp) to a readable date format
            holder.statusTextView.setText("Last Online: " +user.getLastOnline());
        }
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }


    public static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView indexTextView;
        TextView nameTextView;
        TextView statusTextView;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            indexTextView = itemView.findViewById(R.id.user_index);
            nameTextView = itemView.findViewById(R.id.user_name);
            statusTextView = itemView.findViewById(R.id.user_status);
        }
    }
}