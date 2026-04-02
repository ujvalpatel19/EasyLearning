package com.example.easylarning;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {

    private List<Feedback> feedbackList;

    public FeedbackAdapter(List<Feedback> feedbackList) {
        this.feedbackList = feedbackList;
    }

    @Override
    public FeedbackViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.userfeedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(FeedbackViewHolder holder, int position) {
        Feedback feedback = feedbackList.get(position);
        holder.username.setText(feedback.getUsername());  // Set username
        holder.reviewMessage.setText(feedback.getReviewMessage());  // Set review message
        holder.ratingBar.setRating(feedback.getRating());  // Set rating
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    public static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView username, reviewMessage;
        AppCompatRatingBar ratingBar;

        public FeedbackViewHolder(View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.username);
            reviewMessage = itemView.findViewById(R.id.reviewMessage);
            ratingBar = itemView.findViewById(R.id.ratingBar);
        }
    }
}
