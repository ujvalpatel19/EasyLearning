package com.example.easylarning;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.List;

public class SubmissionAdapterNav extends RecyclerView.Adapter<SubmissionAdapterNav.SubmissionViewHolder> {

    private Context context;
    private List<SubmissionNav> submissionList;
    private List<SubmissionNav> originalList;
    private boolean allTitlesFetched = false;// To store the original list for filtering

    public SubmissionAdapterNav(Context context, List<SubmissionNav> submissionList) {
        this.context = context;
        this.submissionList = submissionList;
        this.originalList = new ArrayList<>(submissionList); // Initialize the original list
    }

    @NonNull
    @Override
    public SubmissionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.submission_item, parent, false);
        return new SubmissionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubmissionViewHolder holder, int position) {
        SubmissionNav submission = submissionList.get(position);
        fetchProblemDetails(submission, holder);
        holder.tvSubmissionDate.setText(submission.getFormattedDate());
        setLanguageIcon(holder, submission.getLanguage());

        holder.itemView.setOnClickListener(view -> showCodeDialog(submission.getCode()));
    }

    @Override
    public int getItemCount() {
        return submissionList.size();
    }

    // Fetch the problem details from Firebase Realtime Database
    private void fetchProblemDetails(SubmissionNav submission, SubmissionViewHolder holder) {
        DatabaseReference problemRef = FirebaseDatabase.getInstance().getReference("problems")
                .child(submission.getProblemId());

        problemRef.child("title").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                String title = task.getResult().getValue(String.class);
                holder.tvProblemTitle.setText(title);
                submission.setTitle(title); // Ensure this is set correctly
            } else {
                holder.tvProblemTitle.setText("Title not available");
            }
        }).addOnFailureListener(e -> {
            holder.tvProblemTitle.setText("Error fetching title");
        });
    }

    // Set language icon based on the language
    private void setLanguageIcon(SubmissionViewHolder holder, String language) {
        switch (language.toLowerCase()) {
            case "java":
                holder.imgLanguageIcon.setImageResource(R.drawable.javaicons);
                break;
            case "python":
                holder.imgLanguageIcon.setImageResource(R.drawable.pythonicon);
                break;
            case "c++":
                holder.imgLanguageIcon.setImageResource(R.drawable.cplusplusicon);
                break;
            default:
                holder.imgLanguageIcon.setImageResource(R.drawable.rusticon);
                break;
        }
    }

    // Function to show the custom dialog with code and copy button
    private void showCodeDialog(String code) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_code_display, null);
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(context);
        dialogBuilder.setView(dialogView);

        TextView tvCode = dialogView.findViewById(R.id.tvCodeDisplay);
        Button btnCopy = dialogView.findViewById(R.id.btnCopyCode);
        tvCode.setText(code);

        btnCopy.setOnClickListener(view -> copyCodeToClipboard(code));

        AlertDialog dialog = dialogBuilder.create();
        dialog.show();
    }

    // Function to copy code to clipboard
    private void copyCodeToClipboard(String code) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Submission Code", code);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(context, "Code copied", Toast.LENGTH_SHORT).show();
    }

    public void filter(String query) {
        if (originalList == null || originalList.isEmpty()) {
            return; // If the original list is not initialized, do nothing
        }

        submissionList.clear(); // Clear the current list
        if (query.isEmpty()) {
            // If the query is empty, restore the full original list
            submissionList.addAll(originalList);
        } else {
            // Perform case-insensitive search on titles in the offline list
            for (SubmissionNav submission : originalList) {
                if (submission.getTitle() != null && submission.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    submissionList.add(submission);
                }
            }
        }

        // Notify the adapter that the dataset has changed
        notifyDataSetChanged();
    }


    // ViewHolder class for RecyclerView
    public static class SubmissionViewHolder extends RecyclerView.ViewHolder {
        TextView tvProblemTitle, tvSubmissionDate;
        ImageView imgLanguageIcon;

        public SubmissionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProblemTitle = itemView.findViewById(R.id.tvProblemTitle);
            tvSubmissionDate = itemView.findViewById(R.id.tvSubmissionDate);
            imgLanguageIcon = itemView.findViewById(R.id.ivLanguageIcon);
        }
    }
}