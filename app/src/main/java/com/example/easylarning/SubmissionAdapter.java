package com.example.easylarning;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SubmissionAdapter extends RecyclerView.Adapter<SubmissionAdapter.SubmissionViewHolder> {
    private List<UserSubmission> submissionList;

    public SubmissionAdapter(List<UserSubmission> submissionList) {
        this.submissionList = submissionList;
    }

    @NonNull
    @Override
    public SubmissionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new SubmissionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SubmissionViewHolder holder, int position) {
        UserSubmission submission = submissionList.get(position);
        holder.text1.setText((position + 1) + ". " + submission.getUsername());
        holder.text2.setText("Total Submissions: " + submission.getSubmissionCount());
    }

    @Override
    public int getItemCount() {
        return submissionList.size();
    }

    public static class SubmissionViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;

        public SubmissionViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
            text1.setTextColor(Color.parseColor("#F89F1A"));
            text2.setTextColor(Color.parseColor("#00BFA5"));
        }
    }
}