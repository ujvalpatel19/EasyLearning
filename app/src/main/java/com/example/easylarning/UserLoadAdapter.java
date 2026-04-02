package com.example.easylarning;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class UserLoadAdapter extends RecyclerView.Adapter<UserLoadAdapter.UserViewHolder> {

    private List<UserChatModel> userList;
    private Context context;

    public UserLoadAdapter(List<UserChatModel> userList, Context context) {
        this.userList = userList;
        this.context = context;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.user_list, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserChatModel user = userList.get(position);
        holder.userNameText.setText(user.getUsername());
        Glide.with(context)
                .load(user.getProfileImageUrl())
                .into(holder.userImageView);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, UserChat.class);
            intent.putExtra("USER_UID", user.getUid());
            intent.putExtra("username",user.getUsername());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView userNameText;
        ImageView userImageView;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameText = itemView.findViewById(R.id.user_name_text);
            userImageView = itemView.findViewById(R.id.profile_pic_image_view);
        }
    }
}