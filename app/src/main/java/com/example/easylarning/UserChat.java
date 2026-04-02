package com.example.easylarning;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserChat extends BaseActivity {
    FirebaseFirestore db;
    private String chatRoomId;
    private EditText messageInput;
    private ImageView sendButton;
    private RecyclerView chatRecyclerView;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessages;
    String otherUid;// List to hold chat messages

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_chat);

        // Initialize UI components
        TextView Topname = findViewById(R.id.other_username);
        messageInput = findViewById(R.id.chat_message_input);
        sendButton = findViewById(R.id.message_send_btn);
        chatRecyclerView = findViewById(R.id.chat_recycler_view);

        Intent i = getIntent();
        otherUid = i.getStringExtra("USER_UID");
        String name = i.getStringExtra("username");
        Topname.setText(name);

        db = FirebaseFirestore.getInstance();
        String senderId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessages);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatAdapter);

        checkAndCreateChatRoom(senderId, otherUid, "Hello!");

        // Send message on button click
        sendButton.setOnClickListener(view -> {
            String messageText = messageInput.getText().toString().trim();
            if (!messageText.isEmpty()) {
                sendMessage(messageText); // true indicates that this is from the sender
                messageInput.setText(""); // Clear the input after sending
            } else {
                Toast.makeText(UserChat.this, "Message cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        ImageButton back = findViewById(R.id.back_btn);
        back.setOnClickListener(v -> onBackPressed());
    }

    private void checkAndCreateChatRoom(String senderId, String receiverId, String messageText) {
        // Query to check for an existing chat room
        db.collection("chats")
                .whereEqualTo("users.senderid", senderId)
                .whereEqualTo("users.receiverid", receiverId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        // Chat room exists, retrieve the ID
                        chatRoomId = task.getResult().getDocuments().get(0).getId();
                        Log.d("Chat", "Chat room already exists: " + chatRoomId);
                        // Start listening for messages in the existing chat room
                        listenForMessages(chatRoomId);
                    } else {
                        // Check for the reverse relationship
                        db.collection("chats")
                                .whereEqualTo("users.senderid", receiverId)
                                .whereEqualTo("users.receiverid", senderId)
                                .get()
                                .addOnCompleteListener(task2 -> {
                                    if (task2.isSuccessful() && !task2.getResult().isEmpty()) {
                                        // Chat room exists, retrieve the ID
                                        chatRoomId = task2.getResult().getDocuments().get(0).getId();
                                        Log.d("Chat", "Chat room already exists (reverse): " + chatRoomId);
                                        // Start listening for messages in the existing chat room
                                        listenForMessages(chatRoomId);
                                    } else {
                                        // Chat room does not exist, create a new one
                                        createChatRoom(senderId, receiverId, messageText);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Log.w("Chat", "Error checking chat room existence (reverse)", e);
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Log.w("Chat", "Error checking chat room existence", e);
                });
    }

    private void createChatRoom(String senderId, String receiverId, String messageText) {
        Map<String, Object> chatRoom = new HashMap<>();
        chatRoom.put("users", new HashMap<String, String>() {{
            put("senderid", senderId);
            put("receiverid", receiverId);
        }});

        // Add the first message
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> firstMessage = new HashMap<>();
        firstMessage.put("text", messageText);
        firstMessage.put("timestamp", System.currentTimeMillis());
        firstMessage.put("senderId", senderId);  // Use senderId instead of a boolean

        messages.add(firstMessage);
        chatRoom.put("messages", messages);

        db.collection("chats")
                .add(chatRoom)
                .addOnSuccessListener(documentReference -> {
                    chatRoomId = documentReference.getId();
                    Log.d("Chat", "Chat room created with ID: " + chatRoomId);
                    listenForMessages(chatRoomId);
                })
                .addOnFailureListener(e -> {
                    Log.w("Chat", "Error creating chat room", e);
                    Toast.makeText(this, "Error creating chat room", Toast.LENGTH_SHORT).show(); // User feedback
                });
    }



    private void sendMessage(String messageText) {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Create the message map with sender and receiver IDs
        Map<String, Object> newMessage = new HashMap<>();
        newMessage.put("text", messageText);
        newMessage.put("timestamp", System.currentTimeMillis());
        newMessage.put("senderId", currentUserId); // Current user's ID as the sender
        newMessage.put("receiverId", otherUid);    // Other user's ID as the receiver

        // Update the chat room with the new message
        db.collection("chats").document(chatRoomId)
                .update("messages", FieldValue.arrayUnion(newMessage))
                .addOnSuccessListener(aVoid -> {
                    Log.d("Chat", "Message sent");
                })
                .addOnFailureListener(e -> {
                    Log.w("Chat", "Error sending message", e);
                });
    }
    private void listenForMessages(String chatId) {
        db.collection("chats").document(chatId)
                .addSnapshotListener((documentSnapshot, e) -> {
                    if (e != null) {
                        Log.w("Chat", "Listen failed.", e);
                        return;
                    }

                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        // Clear the current message list
                        chatMessages.clear();
                        List<Map<String, Object>> messages = (List<Map<String, Object>>) documentSnapshot.get("messages");
                        if (messages != null) {
                            for (Map<String, Object> message : messages) {
                                String text = (String) message.get("text");
                                long timestamp = (long) message.get("timestamp");
                                String senderId = (String) message.get("senderId"); // Get senderId
                                String receiverId = (String) message.get("receiverId"); // Get receiverId

                                // Determine if the message is from the current user
                                boolean isSender = senderId != null && senderId.equals(FirebaseAuth.getInstance().getCurrentUser().getUid());

                                // Add the message to the list
                                chatMessages.add(new ChatMessage(text, isSender, timestamp, senderId, receiverId));
                            }
                            chatAdapter.notifyDataSetChanged(); // Notify the adapter to update the RecyclerView
                            chatRecyclerView.scrollToPosition(chatMessages.size() - 1); // Scroll to the latest message
                        }
                    }
                });
    }
}