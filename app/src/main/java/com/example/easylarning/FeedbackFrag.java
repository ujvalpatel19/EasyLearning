package com.example.easylarning;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class FeedbackFrag extends Fragment {

    private RatingBar ratingBar;
    private EditText reviewEditText;
    private Button submitButton, updateButton, deleteButton, editButton;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String feedbackId; // To store the ID of the existing feedback

    public FeedbackFrag() {
        // Required empty public constructor
    }

    public static FeedbackFrag newInstance(String param1, String param2) {
        FeedbackFrag fragment = new FeedbackFrag();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize Firebase Firestore and Auth
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_feedback, container, false);

        // Initialize RatingBar, EditText and Buttons
        ratingBar = view.findViewById(R.id.ratingBar);
        reviewEditText = view.findViewById(R.id.et_feedback);
        submitButton = view.findViewById(R.id.btn_submit_feedback);
        updateButton = view.findViewById(R.id.btn_update_feedback);
        deleteButton = view.findViewById(R.id.btn_delete_feedback);
        editButton = view.findViewById(R.id.btn_edit_feedback); // Add your edit button here

        // Initially hide update and delete buttons
        updateButton.setVisibility(View.GONE);
        deleteButton.setVisibility(View.GONE);
        editButton.setVisibility(View.GONE);

        // Check for existing feedback
        checkExistingFeedback();

        // Set up the submit button click listener
        submitButton.setOnClickListener(v -> submitFeedback());

        // Set up the update button click listener
        updateButton.setOnClickListener(v -> updateFeedback());

        // Set up the delete button click listener
        deleteButton.setOnClickListener(v -> confirmDeleteFeedback());

        // Set up the edit button click listener
        editButton.setOnClickListener(v -> enableEditing());

        return view;
    }

    private void checkExistingFeedback() {
        // Get the current user UID
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();

            // Query for existing feedback
            db.collection("feedbacks")
                    .whereEqualTo("uid", uid)
                    .limit(1) // Get only one document
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                // Feedback exists, show the existing feedback
                                feedbackId = document.getId();
                                float rating = document.getDouble("rating").floatValue();
                                String reviewMessage = document.getString("reviewMessage");

                                ratingBar.setRating(rating);
                                reviewEditText.setText(reviewMessage);

                                // Show update, delete, and edit buttons
                                updateButton.setVisibility(View.GONE);
                                deleteButton.setVisibility(View.VISIBLE);
                                editButton.setVisibility(View.VISIBLE);
                                submitButton.setVisibility(View.GONE);
                                disableInput(); // Disable input fields
                            }
                        }
                    });
        } else {
            Toast.makeText(getActivity(), "User not logged in!", Toast.LENGTH_SHORT).show();
        }
    }

    private void submitFeedback() {
        // Get the current user UID
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();

            // Get rating and review
            float rating = ratingBar.getRating();
            String reviewMessage = reviewEditText.getText().toString();

            if (rating == 0) {
                Toast.makeText(getActivity(), "Please provide a rating!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (reviewMessage.isEmpty()) {
                Toast.makeText(getActivity(), "Please write a review!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Prepare data to upload to Firestore
            Map<String, Object> feedback = new HashMap<>();
            feedback.put("uid", uid);
            feedback.put("rating", rating);
            feedback.put("reviewMessage", reviewMessage);

            // Upload feedback to Firestore
            db.collection("feedbacks")
                    .add(feedback)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(getActivity(), "Feedback submitted successfully!", Toast.LENGTH_SHORT).show();
                        submitButton.setVisibility(View.GONE);
                        updateButton.setVisibility(View.GONE);
                        deleteButton.setVisibility(View.GONE);
                        editButton.setVisibility(View.GONE);
                        disableInput();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getActivity(), "Failed to submit feedback: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(getActivity(), "User not logged in!", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateFeedback() {
        if (feedbackId != null) {
            float rating = ratingBar.getRating();
            String reviewMessage = reviewEditText.getText().toString();

            if (rating == 0) {
                Toast.makeText(getActivity(), "Please provide a rating!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (reviewMessage.isEmpty()) {
                Toast.makeText(getActivity(), "Please write a review!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Prepare data to update in Firestore
            Map<String, Object> feedback = new HashMap<>();
            feedback.put("rating", rating);
            feedback.put("reviewMessage", reviewMessage);

            // Update feedback in Firestore
            db.collection("feedbacks").document(feedbackId)
                    .update(feedback)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getActivity(), "Feedback updated successfully!", Toast.LENGTH_SHORT).show();
                        disableInput();
                        updateButton.setVisibility(View.GONE);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getActivity(), "Failed to update feedback: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void confirmDeleteFeedback() {
        // Create an AlertDialog for confirmation
        new AlertDialog.Builder(getActivity())
                .setTitle("Delete Feedback")
                .setMessage("Are you sure you want to delete your feedback?")
                .setPositiveButton("Yes", (dialog, which) -> deleteFeedback())
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteFeedback() {
        if (feedbackId != null) {
            // Delete feedback from Firestore
            db.collection("feedbacks").document(feedbackId)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getActivity(), "Feedback deleted successfully!", Toast.LENGTH_SHORT).show();
                        // Reset the form
                        ratingBar.setRating(0);
                        reviewEditText.setText("");
                        submitButton.setVisibility(View.VISIBLE);
                        updateButton.setVisibility(View.GONE);
                        deleteButton.setVisibility(View.GONE);
                        editButton.setVisibility(View.GONE);
                        enableInput(); // Re-enable input fields
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getActivity(), "Failed to delete feedback: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void enableEditing() {
        enableInput();
        editButton.setVisibility(View.GONE);
        updateButton.setVisibility(View.VISIBLE);
    }

    private void disableInput() {
        ratingBar.setIsIndicator(true);
        reviewEditText.setEnabled(false);
    }

    private void enableInput() {
        ratingBar.setIsIndicator(false);
        reviewEditText.setEnabled(true);
    }
}