package com.example.easylarning;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class ProblemAdapter extends ArrayAdapter<Problem> {

    public ProblemAdapter(Context context, List<Problem> problems) {
        super(context, 0, problems);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.problem_recycler, parent, false);
        }

        Problem problem = getItem(position);

        TextView indexView = convertView.findViewById(R.id.problem_index);
        TextView titleView = convertView.findViewById(R.id.problem_title);
        TextView difficultyView = convertView.findViewById(R.id.easybox);

        if (problem != null) {
            indexView.setText(String.format("%d.", position + 1));
            titleView.setText(problem.getTitle());
            difficultyView.setText(problem.getDifficulty());
        }

        String difficulty = difficultyView.getText().toString().trim();

        switch (difficulty.toLowerCase()) {
            case "easy":
                difficultyView.setTextColor(Color.parseColor("#00BFA5")); // Light green
                difficultyView.setBackgroundColor(Color.parseColor("#2A4340")); // Dark green
                break;
            case "medium":
                difficultyView.setTextColor(Color.parseColor("#FFEB3B")); // Yellow
                difficultyView.setBackgroundColor(Color.parseColor("#50462D")); // Brown
                break;
            case "hard":
                difficultyView.setTextColor(Color.parseColor("#D32F2F")); // Red
                difficultyView.setBackgroundColor(Color.parseColor("#473332")); // Dark red
                break;
            default:
                difficultyView.setTextColor(Color.WHITE);
                difficultyView.setBackgroundColor(Color.GRAY);
                break;
        }

        convertView.setOnClickListener(v -> {
            // Create an Intent to open ProblemDetailsActivity
            Intent intent = new Intent(getContext(), problemDetails.class);
            intent.putExtra("problem", problem);
            getContext().startActivity(intent);
        });
        return convertView;
    }
}