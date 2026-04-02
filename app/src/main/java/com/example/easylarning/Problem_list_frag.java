package com.example.easylarning;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.text.TextWatcher;
import android.widget.ListView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Problem_list_frag extends Fragment {

    private ListView listView;
    private ProblemAdapter adapter;
    private List<Problem> problemList;
    private List<Problem> filteredList;
    private DatabaseReference databaseReference;
    private EditText searchBox;
    private Button btnAll, btnEasy, btnMed, btnHard;
    private String currentDifficulty = null;
    private View loadingOverlay;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_problem_list_frag, container, false);

        // Initialize views
        listView = view.findViewById(R.id.listproblems);
        searchBox = view.findViewById(R.id.search_box);
        btnAll = view.findViewById(R.id.btnall);
        btnEasy = view.findViewById(R.id.btneasy);
        btnMed = view.findViewById(R.id.btnmed);
        btnHard = view.findViewById(R.id.btnhard);

        loadingOverlay = view.findViewById(R.id.loadingOverlay);
        showLoadingOverlay();

        // Initialize the problem list and adapter
        problemList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new ProblemAdapter(getContext(), filteredList);
        listView.setAdapter(adapter);

        // Initialize Firebase database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("problems");

        // Fetch problems from Firebase
        fetchProblems();

        // Set up text search
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Set up button click listeners
        btnAll.setOnClickListener(v -> {
            currentDifficulty = null; // No difficulty filter
            selectButton("all");
            filterList();
        });

        btnEasy.setOnClickListener(v -> {
            currentDifficulty = "easy";
            selectButton("easy");
            filterList();
        });

        btnMed.setOnClickListener(v -> {
            currentDifficulty = "medium";
            selectButton("medium");
            filterList();
        });

        btnHard.setOnClickListener(v -> {
            currentDifficulty = "hard";
            selectButton("hard");
            filterList();
        });

        // Select "All" button by default
        selectButton("all");

        return view;
    }

    private void fetchProblems() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                problemList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    // Extract data from the snapshot
                    String id = snapshot.child("id").getValue(String.class);
                    String slug = snapshot.child("slug").getValue(String.class);
                    String title = snapshot.child("title").getValue(String.class);
                    String difficulty = snapshot.child("difficulty").getValue(String.class);
                    String content = snapshot.child("content").getValue(String.class);

                    Map<String, String> answer = (Map<String, String>) snapshot.child("answer").getValue();

                    Problem problem = new Problem(id, slug, title, difficulty, content, answer);

                    // Add the problem to the list
                    problemList.add(problem);
                }
                filterList();
                hideLoadingOverlay();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                hideLoadingOverlay();
            }
        });
    }


    private void filterList() {
        // Clear the filtered list
        filteredList.clear();

        // Convert the query from search box to lowercase
        String searchQuery = searchBox.getText().toString().toLowerCase();

        // Iterate over the problem list and apply both text and difficulty filters
        for (Problem problem : problemList) {
            boolean matchesDifficulty = currentDifficulty == null || problem.getDifficulty().equalsIgnoreCase(currentDifficulty);
            boolean matchesSearchQuery = problem.getTitle().toLowerCase().contains(searchQuery);

            if (matchesDifficulty && matchesSearchQuery) {
                filteredList.add(problem); // Add matching items to the filtered list
            }
        }

        // Notify the adapter of changes
        adapter.notifyDataSetChanged();
    }

    private void selectButton(String buttonText) {
        // Reset button backgrounds
        btnAll.setSelected(false);
        btnEasy.setSelected(false);
        btnMed.setSelected(false);
        btnHard.setSelected(false);

        // Update the background of the selected button
        switch (buttonText) {
            case "all":
                btnAll.setSelected(true);
                break;
            case "easy":
                btnEasy.setSelected(true);
                break;
            case "medium":
                btnMed.setSelected(true);
                break;
            case "hard":
                btnHard.setSelected(true);
                break;
        }
    }

    private void showLoadingOverlay() {
        loadingOverlay.setVisibility(View.VISIBLE);
    }

    // Hide loading overlay
    private void hideLoadingOverlay() {
        loadingOverlay.setVisibility(View.GONE);
    }
}