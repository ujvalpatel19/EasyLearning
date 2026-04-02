package com.example.easylarning;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class BaseActivity extends AppCompatActivity {

    private static int activeActivityCount = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    private void updateUserStatusToOffline() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            String userId = firebaseUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference userRef = db.collection("users").document(userId);

            Map<String, Object> statusMap = new HashMap<>();
            statusMap.put("isOnline", false);
            statusMap.put("lastOnline", Timestamp.now());

            userRef.set(statusMap, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {

                    })
                    .addOnFailureListener(e -> {

                    });
        }
    }
    private void updateUserStatusToOnline() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            String userId = firebaseUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference userRef = db.collection("users").document(userId);

            Map<String, Object> statusMap = new HashMap<>();
            statusMap.put("isOnline", true);

            userRef.set(statusMap, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {

                    })
                    .addOnFailureListener(e -> {

                    });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (activeActivityCount == 0) {
            updateUserStatusToOnline();
        }
        activeActivityCount++;
    }
    @Override
    protected void onPause() {
        super.onPause();
        activeActivityCount--;
        if (activeActivityCount == 0) {
            updateUserStatusToOffline();
        }
    }
}