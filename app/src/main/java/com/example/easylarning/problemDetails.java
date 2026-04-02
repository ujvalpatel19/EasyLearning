package com.example.easylarning;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

public class problemDetails extends BaseActivity {

    private TextView problemTitle, problemContent;
    private Problem problem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_problem_details);

        // Initialize the views
        problemTitle = findViewById(R.id.problem_title_detail);
        problemContent = findViewById(R.id.problem_content_detail);

        // Get the data from the Intent
        Intent intent = getIntent();
        if (intent != null) {
            // Retrieve the Problem object
            problem = (Problem) intent.getSerializableExtra("problem"); // Assuming Problem implements Serializable

            // Set title and content
            if (problem != null) {
                problemTitle.setText(problem.getTitle());
                problemContent.setText(formatToHtml(problem.getContent()));
            } else {
                problemTitle.setText("No title available");
                problemContent.setText("No content available");
            }
        }
        Button submitSolutionButton = findViewById(R.id.submitsolution);
        Button viewSolutionButton = findViewById(R.id.viewsolution);
        viewSolutionButton.setOnClickListener(v -> {
            // Create an Intent to open ViewSolutionsActivity
            Intent solutionIntent = new Intent(problemDetails.this, viewSolutions.class);

            if (problem != null) {
                // Send only the Problem ID to the next activity
                solutionIntent.putExtra("problem", problem);
                Log.d("problem id",problem.getId());
            }

            // Start the activity to show solutions
            startActivity(solutionIntent);
        });

        submitSolutionButton.setOnClickListener(v -> {
            Intent submitintent = new Intent(problemDetails.this, CodeEditor.class);

            if (problem != null) {
                submitintent.putExtra("problem_id", problem.getId());
                submitintent.putExtra("problem_title", problem.getTitle());
                submitintent.putExtra("problem_difficulty", problem.getDifficulty());
                submitintent.putExtra("problem_content", problem.getContent());
            }
            startActivity(submitintent);
        });
    }

    private Spanned formatToHtml(String content) {
        // Replace symbols with HTML tags for formatting
        content = content.replace("\\", "")
                .replace("|", "")
                .replace(".", "")
                .replace("_", "")
                .replace("`", "")
                .replace("^", "")
                .replace("*", "");

        content = content.replaceAll("\\*\\*\\s*(.+?)\\s*\\*", "<strong>$1</strong>")  // Bold text
                .replaceAll("\\*\\s*(.+?)\\s*\\*", "<li>$1</li>")  // List item
                .replace("\n", "<br>"); // Replace new line with <br> for line breaks

        // Wrapping list items in <ul> tags if there are any
        if (content.contains("<li>")) {
            content = "<ul>" + content + "</ul>";
        }

        return Html.fromHtml(content, Html.FROM_HTML_MODE_LEGACY);
    }
}