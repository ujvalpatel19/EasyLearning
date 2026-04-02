package com.example.easylarning;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Context;
import android.content.DialogInterface;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeFrag extends Fragment {
    private CircularProgressIndicator easyprogressindicator;
    private CircularProgressIndicator medprogressindicator;
    private CircularProgressIndicator hardprogressindicator;
    private TextView Totalquestiontext;
    private TextView txteasy;
    private TextView txtmed;
    private TextView txthard;

    private String UID;


    private View loadingOverlay;

    public HomeFrag() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        // Initialize Firebase Realtime Database

        easyprogressindicator = view.findViewById(R.id.outerprogress);
        medprogressindicator = view.findViewById(R.id.middleprogresss);
        hardprogressindicator = view.findViewById(R.id.innerprogress);
        Totalquestiontext = view.findViewById(R.id.totalcounttextbox);
        txteasy = view.findViewById(R.id.easybox);
        txtmed = view.findViewById(R.id.mediumbox);
        txthard = view.findViewById(R.id.hardbox);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            UID = user.getUid();
        } else {
            UID = null;
        }

        if (!isNetworkAvailable()) {
            new AlertDialog.Builder(getContext())
                    .setTitle("No Internet Connection")
                    .setMessage("Please turn on the internet to proceed.")
                    .setCancelable(false)
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            //nothing
                        }
                    })
                    .show();
            return view;
        }

        showLoadingOverlay();

        getQuestionAndSolutionCount(UID, "Easy", (totalEasy, solvedEasy) -> {
            // Update UI with easy questions count
            txteasy.setText("Easy\n" + solvedEasy + "/" + totalEasy);
            easyprogress(totalEasy, solvedEasy);
        });

        getQuestionAndSolutionCount(UID, "Medium", (totalMed, solvedMed) -> {
            // Update UI with medium questions count
            txtmed.setText("Med\n" + solvedMed + "/" + totalMed);
            mediumprogress(totalMed, solvedMed);
        });

        getQuestionAndSolutionCount(UID, "Hard", (totalHard, solvedHard) -> {
            // Update UI with hard questions count
            txthard.setText("Hard\n" + solvedHard + "/" + totalHard);
            hardprogress(totalHard, solvedHard);
            hideLoadingOverlay();
        });

        getTotalProblemCount(count -> {
            Totalquestiontext.setText("Total\n" + count);
        });

        return view;
    }

    public void easyprogress(int totaleasy, int solvedeasy) {
        easyprogressindicator.setMax(100);
        int progress = totaleasy > 0 ? (solvedeasy * 100) / totaleasy : 0;
        if (solvedeasy == 0) {
            progress = 2;
        }
        easyprogressindicator.setProgress(progress);
    }

    public void mediumprogress(int total, int solved) {
        medprogressindicator.setMax(100);
        int progress = total > 0 ? (solved * 100) / total : 0;
        if (solved == 0) {
            progress = 2;
        }
        medprogressindicator.setProgress(progress);
    }

    public void hardprogress(int total, int solved) {
        hardprogressindicator.setMax(100);
        int progress = total > 0 ? (solved * 100) / total : 0;
        if (solved == 0) {
            progress = 2;
        }
        hardprogressindicator.setProgress(progress);
    }

    public void getTotalProblemCount(CountCallback callback) {
        // Get a reference to the 'problems' node in Realtime Database
        DatabaseReference problemsRef = FirebaseDatabase.getInstance().getReference("problems");

        // Query to get all child nodes under 'problems'
        problemsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int totalCount = (int) dataSnapshot.getChildrenCount();
                callback.onCallback(totalCount);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle possible errors
                callback.onCallback(0);
            }
        });
    }

    public interface CountCallback {
        void onCallback(int count);
    }

    public interface QuestionAndSolutionCountCallback {
        void onCallback(int totalCount, int solvedCount);
    }

    public void getQuestionAndSolutionCount(String uid, String difficulty, QuestionAndSolutionCountCallback callback) {
        // Get a reference to the 'problems' node in Realtime Database
        DatabaseReference problemsRef = FirebaseDatabase.getInstance().getReference("problems");

        // Query to get the total count of questions of the specified difficulty from the 'problems' node
        problemsRef.orderByChild("difficulty").equalTo(difficulty).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int totalCount = (int) dataSnapshot.getChildrenCount();

                // Query to get the count of solved questions of the specified difficulty by the user from Firestore
                FirebaseFirestore.getInstance().collection("submission")
                        .whereEqualTo("uid", uid)  // Filter by user ID
                        .whereEqualTo("difficulty", difficulty)  // Filter by problem type
                        .get()
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful() && task.getResult() != null) {
                                int solvedCount = task.getResult().size();
                                callback.onCallback(totalCount, solvedCount);
                            } else {
                                callback.onCallback(totalCount, 0);  // Handle error case
                            }
                        });
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onCallback(0, 0);
            }
        });
    }

    // Function to check internet connection
    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network network = connectivityManager.getActiveNetwork();
                if (network == null) {
                    return false;
                }
                NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(network);
                return networkCapabilities != null &&
                        (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            } else {
                NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
                return activeNetworkInfo != null && activeNetworkInfo.isConnected();
            }
        }
        return false;
    }

    private void showLoadingOverlay() {
        loadingOverlay.setVisibility(View.VISIBLE);
    }

    // Hide loading overlay
    private void hideLoadingOverlay() {
        loadingOverlay.setVisibility(View.GONE);
    }
}