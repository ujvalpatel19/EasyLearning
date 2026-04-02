package com.example.easylarning;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class nav_submission extends Fragment {

    private RecyclerView submissionRecyclerView;
    private SubmissionAdapterNav submissionAdapter;
    private SearchView submissionSearchView;
    private List<SubmissionNav> submissionList = new ArrayList<>();
    private FirebaseFirestore firestore;
    private List<SubmissionNav> originalList = new ArrayList<>();
    FrameLayout loadingOverlay;


    public nav_submission() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_nav_submission, container, false);

        submissionRecyclerView = view.findViewById(R.id.submissionRecyclerView);
        submissionSearchView = view.findViewById(R.id.submissionSearchView);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);

        submissionRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize the adapter with submissionList
        submissionAdapter = new SubmissionAdapterNav(getContext(), submissionList);
        submissionRecyclerView.setAdapter(submissionAdapter);

        firestore = FirebaseFirestore.getInstance();
        showLoader();
        fetchSubmissionData();

        // Set up the SearchView's text listener
        submissionSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                submissionAdapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                submissionAdapter.filter(newText);
                return false;
            }

        });

        return view;
    }

    // Fetches the submission data from Firestore
    private void fetchSubmissionData() {
        firestore.collection("submission")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        submissionList.clear();
                        originalList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String problemId = document.getString("pid");
                            String language = document.getString("lang");
                            Timestamp date = document.getTimestamp("date");
                            String code = document.getString("code");

                            SubmissionNav submission = new SubmissionNav(problemId, language, date, code);
                            submissionList.add(submission);
                            originalList.add(submission);
                        }
                        submissionAdapter.notifyDataSetChanged();
                        hideLoader();
                    }
                    else {
                        hideLoader();
                        Toast.makeText(getContext(), "Error fetching data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showLoader() {
        // Make the loading overlay visible
        loadingOverlay.setVisibility(View.VISIBLE);
    }

    private void hideLoader() {
        // Hide the loading overlay when data is loaded
        loadingOverlay.setVisibility(View.GONE);
    }

}