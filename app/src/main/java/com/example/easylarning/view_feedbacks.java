package com.example.easylarning;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class view_feedbacks extends Fragment {

    private RecyclerView recyclerView;
    private FeedbackAdapter feedbackAdapter;
    private List<Feedback> feedbackList;
    private FrameLayout loadingOverlay;

    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View rootView = inflater.inflate(R.layout.fragment_view_feedbacks, container, false);

        recyclerView = rootView.findViewById(R.id.submissionRecyclerView);
        loadingOverlay = rootView.findViewById(R.id.loadingOverlay);

        // Initialize the list and the adapter
        feedbackList = new ArrayList<>();
        feedbackAdapter = new FeedbackAdapter(feedbackList);

        // Set up the RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(feedbackAdapter);

        // Load the feedbacks from Firestore
        loadFeedbacks();

        return rootView;
    }

    private void loadFeedbacks() {
        loadingOverlay.setVisibility(View.VISIBLE);

        db.collection("feedbacks")
                .orderBy("rating", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot snapshot = task.getResult();
                        if (snapshot != null) {
                            // Fetch feedback documents
                            for (QueryDocumentSnapshot document : snapshot) {
                                // Create Feedback object from the Firestore document
                                Feedback feedback = document.toObject(Feedback.class);

                                // Fetch the corresponding username from the "users" collection using the uid
                                String uid = feedback.getUid();
                                db.collection("users").document(uid)
                                        .get()
                                        .addOnCompleteListener(userTask -> {
                                            if (userTask.isSuccessful()) {
                                                DocumentSnapshot userDoc = userTask.getResult();
                                                if (userDoc != null) {
                                                    String username = userDoc.getString("username");
                                                    feedback.setUsername(username);  // Set username in feedback object
                                                }
                                            }

                                            // Fetch the reviewMessage from the feedback document
                                            String reviewMessage = document.getString("reviewMessage");
                                            feedback.setReviewMessage(reviewMessage);  // Set review message in feedback object

                                            // Add the feedback to the list and notify the adapter
                                            feedbackList.add(feedback);
                                            feedbackAdapter.notifyDataSetChanged();
                                        });
                            }
                        }
                    } else {

                    }

                    // Hide loading overlay once data is fetched
                    loadingOverlay.setVisibility(View.GONE);
                });
    }
}