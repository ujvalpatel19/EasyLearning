package com.example.easylarning;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {
    private List<ChatMessage> chatMessages;

    public ChatAdapter(List<ChatMessage> chatMessages) {
        this.chatMessages = chatMessages;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_message_item, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage chatMessage = chatMessages.get(position);
        holder.messageText.setText(chatMessage.getText());
        holder.messageTime.setText(chatMessage.getFormattedTimestamp());

        int margin = 30;

        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) holder.messageLayout.getLayoutParams();
        if (chatMessage.isSender()) {
            holder.messageLayout.setBackgroundResource(R.drawable.chatmessaage_sender);
            holder.messageText.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.white));
            layoutParams.gravity = Gravity.END;
            layoutParams.setMarginStart(margin);
        } else {
            holder.messageLayout.setBackgroundResource(R.drawable.chatmessage_reciver);
            holder.messageText.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.white));
            layoutParams.gravity = Gravity.START;
            layoutParams.setMarginEnd(margin);
        }

        holder.messageLayout.setLayoutParams(layoutParams);
    }

    @Override
    public int getItemCount() {
        return chatMessages.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        TextView messageTime;
        LinearLayout messageLayout;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.text_message_body);
            messageLayout = itemView.findViewById(R.id.message_layout);
            messageTime = itemView.findViewById(R.id.text_message_time);
        }
    }
}