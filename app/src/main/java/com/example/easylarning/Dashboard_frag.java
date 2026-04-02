package com.example.easylarning;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.EventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Dashboard_frag extends Fragment {
    private LinearProgressIndicator[] progressIndicators = new LinearProgressIndicator[12];
    int[] monthlyCounts;
    private TextView[] monthnum = new TextView[12];
    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private List<User> userList = new ArrayList<>();
    private FirebaseFirestore db;
    private FrameLayout loadingOverlay;


    private RecyclerView submissionRecyclerView;
    private SubmissionAdapter submissionAdapter;
    private List<UserSubmission> submissionList = new ArrayList<>();
    public Dashboard_frag() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard_frag, container, false);

        loadingOverlay = view.findViewById(R.id.loadingOverlay);
        db = FirebaseFirestore.getInstance();
        fetchTotalCountAndIndicators(view);

        progressIndicators[0] = view.findViewById(R.id.january_progress);
        progressIndicators[1] = view.findViewById(R.id.february_progress);
        progressIndicators[2] = view.findViewById(R.id.march_progress);
        progressIndicators[3] = view.findViewById(R.id.april_progress);
        progressIndicators[4] = view.findViewById(R.id.may_progress);
        progressIndicators[5] = view.findViewById(R.id.june_progress);
        progressIndicators[6] = view.findViewById(R.id.july_progress);
        progressIndicators[7] = view.findViewById(R.id.august_progress);
        progressIndicators[8] = view.findViewById(R.id.september_progress);
        progressIndicators[9] = view.findViewById(R.id.october_progress);
        progressIndicators[10] = view.findViewById(R.id.november_progress);
        progressIndicators[11] = view.findViewById(R.id.december_progress);
        monthlyCounts = new int[12];
        showLoadingOverlay();

        monthnum[0] = view.findViewById(R.id.jannum);
        monthnum[1] = view.findViewById(R.id.febnum);
        monthnum[2] = view.findViewById(R.id.marnum);
        monthnum[3] = view.findViewById(R.id.aprnum);
        monthnum[4] = view.findViewById(R.id.maynum);
        monthnum[5] = view.findViewById(R.id.junnum);
        monthnum[6] = view.findViewById(R.id.julnum);
        monthnum[7] = view.findViewById(R.id.augnum);
        monthnum[8] = view.findViewById(R.id.sepnum);
        monthnum[9] = view.findViewById(R.id.octnum);
        monthnum[10] = view.findViewById(R.id.novnum);
        monthnum[11] = view.findViewById(R.id.decnum);


        fetchTotalCountAndIndicators();

        recyclerView = view.findViewById(R.id.user_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        userAdapter = new UserAdapter(getContext(), userList);
        recyclerView.setAdapter(userAdapter);

        fetchOnlineUsersInRealTime();
        submissionRecyclerView = view.findViewById(R.id.myListView);
        submissionRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        submissionAdapter = new SubmissionAdapter(submissionList);
        submissionRecyclerView.setAdapter(submissionAdapter);
        fetchUserSubmissions();

        return view;
    }

    private void fetchTotalCountAndIndicators(View view) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference usersRef = db.collection("users");

        usersRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                int totalUsers = task.getResult().size();  // Get the total number of documents (users)
                TextView totalLearnersTextView = view.findViewById(R.id.totalusers);
                totalLearnersTextView.setText("Total\nLearners:\n" + totalUsers);
            } else {
                Log.d("FirestoreError", "Error getting documents: ", task.getException());
            }
        });

        // Fetch all submissions from the "submission" collection
        db.collection("submission")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(QuerySnapshot snapshots, FirebaseFirestoreException e) {
                        if (e != null) {
                            return; // Handle error if needed
                        }

                        // Get the total count of documents (all submissions)
                        int totalCount = snapshots.size();

                        // Now fetch submissions and calculate counts by difficulty
                        fetchSubmissionsByDifficulty(totalCount, view);
                    }
                });
    }

    private void fetchSubmissionsByDifficulty(int maxCount, View view) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Fetch all submissions from the "submission" collection
        db.collection("submission")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(QuerySnapshot snapshots, FirebaseFirestoreException e) {
                        if (e != null) {
                            // Handle error
                            return;
                        }

                        // Counters for each difficulty level
                        int easyCount = 0;
                        int mediumCount = 0;
                        int hardCount = 0;

                        // Process each document and increment the respective counter
                        for (QueryDocumentSnapshot document : snapshots) {
                            String difficulty = document.getString("difficulty");
                            if ("Easy".equalsIgnoreCase(difficulty)) {
                                easyCount++;
                            } else if ("Medium".equalsIgnoreCase(difficulty)) {
                                mediumCount++;
                            } else if ("Hard".equalsIgnoreCase(difficulty)) {
                                hardCount++;
                            }
                        }
                        // Update progress bars and text view
                        updateIndicators(easyCount, mediumCount, hardCount, maxCount, view);
                    }
                });
    }

    @SuppressLint("DefaultLocale")
    private void updateIndicators(int easyCount, int mediumCount, int hardCount, int maxCount, View view) {
        CircularProgressIndicator outerProgress = view.findViewById(R.id.outerprogress);
        CircularProgressIndicator middleProgress = view.findViewById(R.id.middleprogresss);
        CircularProgressIndicator innerProgress = view.findViewById(R.id.innerprogress);
        TextView totalCountTextBox = view.findViewById(R.id.totalcounttextbox);
        TextView easyBox = view.findViewById(R.id.easybox);
        TextView mediumBox = view.findViewById(R.id.mediumbox);
        TextView hardBox = view.findViewById(R.id.hardbox);

        // Calculate progress as a percentage of the total count
        if (maxCount > 0) {
            outerProgress.setProgress(easyCount * 100 / maxCount);
            middleProgress.setProgress(mediumCount * 100 / maxCount);
            innerProgress.setProgress(hardCount * 100 / maxCount);
        }

        // Update the total submissions count
        totalCountTextBox.setText(String.format("%d\nSubmissions", easyCount + mediumCount + hardCount));

        // Update each TextView with the submission count for easy, medium, and hard questions
        easyBox.setText(String.format("Easy: %d", easyCount));
        mediumBox.setText(String.format("Medium: %d", mediumCount));
        hardBox.setText(String.format("Hard: %d", hardCount));
    }

    public void fetchTotalCountAndIndicators() {
        // Initialize Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Query the 'submission' collection
        db.collection("submission")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Get the total count of submissions
                        int totalCount = task.getResult().size();
                        Log.d("FirestoreDebug", "Total submissions: " + totalCount); // Log the total count

                        // Check if there are any documents
                        if (totalCount == 0) {
                            Log.d("FirestoreInfo", "No submissions found.");
                            // You can handle the empty state here (e.g., show a message)
                            return;
                        }

                        // Iterate through each document
                        for (DocumentSnapshot snapshot : task.getResult()) {
                            Timestamp timestamp = snapshot.getTimestamp("date"); // Get the Timestamp object

                            if (timestamp != null) {
                                Date date = timestamp.toDate(); // Convert to Java Date
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTime(date); // Set the Date in the Calendar

                                int month = calendar.get(Calendar.MONTH); // Extract the month (0-indexed)
                                if (month >= 0 && month < 12) {
                                    monthlyCounts[month]++; // Increment the count for the corresponding month
                                } else {
                                    Log.d("FirestoreWarning", "Month out of range: " + month);
                                }
                            } else {
                                Log.d("FirestoreWarning", "Date is null for document: " + snapshot.getId());
                            }
                        }
                        // Log monthly counts
                        for (int i = 0; i < monthlyCounts.length; i++) {
                            updateProgressIndicators(monthlyCounts);
                            monthnum[i].setText(String.valueOf(monthlyCounts[i]));
                            Log.d("MonthlyCounts", "Month " + (i + 1) + ": " + monthlyCounts[i]);
                        }

                    } else {
                        Log.e("FirestoreError", "Error getting documents: ", task.getException());
                    }
                });
    }


    private void updateProgressIndicators(int[] monthlyCounts) {
        // Set progress for each month based on the count of submissions
        for (int i = 0; i < monthlyCounts.length; i++) {
            // Assume the maximum submissions for scaling the progress (for example, max could be 100)
            int progressValue = (monthlyCounts[i] * 100) / 150;
            progressIndicators[i].setProgress(progressValue);
        }
    }


    private void fetchOnlineUsersInRealTime() {
        db.collection("users")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @SuppressLint("NotifyDataSetChanged")
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            // Log the error for debugging
                            Log.e("FirestoreError", "Error fetching users: ", e);
                            return;
                        }

                        // Clear old data
                        userList.clear();

                        // Add new data
                        if (snapshots != null) {
                            for (DocumentSnapshot snapshot : snapshots.getDocuments()) {
                                String id = snapshot.getId();
                                String name = snapshot.getString("username");

                                // Handle the isOnline and lastOnline fields
                                Boolean isOnline = snapshot.getBoolean("isOnline");
                                if (isOnline == null) {
                                    isOnline = false;
                                }

                                String lastOnlineFormatted;
                                Timestamp lastOnlineTimestamp = snapshot.getTimestamp("lastOnline");
                                if (lastOnlineTimestamp != null) {
                                    Date lastOnlineDate = lastOnlineTimestamp.toDate();
                                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
                                    lastOnlineFormatted = sdf.format(lastOnlineDate);
                                } else {
                                    lastOnlineFormatted = "not found"; // Handle the case where lastOnline is null
                                    Log.d("FirestoreDebug", "Last online timestamp is null for user: " + id);
                                }

                                // Log the retrieved user information for debugging
                                Log.d("FirestoreDebug", "User ID: " + id + ", Name: " + name + ", Is Online: " + isOnline + ", Last Online: " + lastOnlineFormatted);

                                // Add user to the list
                                userList.add(new User(id, name, isOnline, lastOnlineFormatted));
                            }

                            // Notify the adapter of data changes
                            userAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }

    public void fetchUserSubmissions() {
        db.collection("submission")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        HashMap<String, HashSet<String>> userSubmissionsMap = new HashMap<>();
                        submissionList.clear();

                        // Collect submissions
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String uid = document.getString("uid");
                            String pid = document.getString("pid");

                            userSubmissionsMap
                                    .computeIfAbsent(uid, k -> new HashSet<>())
                                    .add(pid);
                        }

                        // Fetch usernames for each UID
                        db.collection("users").get().addOnCompleteListener(userTask -> {
                            if (userTask.isSuccessful()) {
                                HashMap<String, String> uidToUsernameMap = new HashMap<>();

                                // Map UID to Username
                                for (QueryDocumentSnapshot userDoc : userTask.getResult()) {
                                    String uid = userDoc.getId();
                                    String username = userDoc.getString("username");
                                    uidToUsernameMap.put(uid, username);
                                }

                                // Prepare submission list with usernames
                                for (Map.Entry<String, HashSet<String>> entry : userSubmissionsMap.entrySet()) {
                                    String uid = entry.getKey();
                                    int uniqueSubmissionCount = entry.getValue().size();

                                    // Get the username from UID
                                    String username = uidToUsernameMap.getOrDefault(uid, "Unknown");

                                    submissionList.add(new UserSubmission(username, uniqueSubmissionCount));
                                }

                                // Sort submissionList by submission count in descending order
                                submissionList.sort(Comparator.comparingInt(UserSubmission::getSubmissionCount).reversed());
                                submissionAdapter.notifyDataSetChanged();
                            } else {
                                Log.d("Firestore", "Error fetching usernames: ", userTask.getException());
                            }
                        });
                    } else {
                        Log.d("Firestore", "Error getting submissions: ", task.getException());
                    }
                });
    }
    private void showLoadingOverlay() {
        Log.d("LoadingOverlay", "Showing loader");
        loadingOverlay.setVisibility(View.VISIBLE);
        new Handler().postDelayed(this::hideLoadingOverlay, 1300);
    }

    private void hideLoadingOverlay() {
        loadingOverlay.setVisibility(View.GONE);
    }
}