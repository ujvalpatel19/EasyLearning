package com.example.easylarning;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class nav_usersfrag extends Fragment {

    private RecyclerView userRecyclerView;
    private UserLoadAdapter userAdapter;
    private List<UserChatModel> userList;
    private FirebaseFirestore firestore;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_nav_usersfrag, container, false);
        userRecyclerView = view.findViewById(R.id.listuser);
        userRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        userList = new ArrayList<>();
        userAdapter = new UserLoadAdapter(userList, getContext());
        userRecyclerView.setAdapter(userAdapter);

        firestore = FirebaseFirestore.getInstance();
        loadUsers();

        return view;
    }

    private void loadUsers() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        firestore.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String uid = document.getString("uid");

                            assert uid != null;
                            if (!uid.equals(currentUserId)) {
                                String username = document.getString("username");
                                String profileImageUrl = document.getString("profileImageUrl");

                                if (profileImageUrl == null || profileImageUrl.isEmpty()) {
                                    profileImageUrl = "https://cdn.pixabay.com/photo/2016/11/14/17/39/person-1824144_640.png";
                                }

                                UserChatModel user = new UserChatModel(uid, username, profileImageUrl);
                                userList.add(user);
                            }
                        }
                        userAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                });
    }
}