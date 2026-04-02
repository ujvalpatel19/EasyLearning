package com.example.easylarning;
import android.content.Intent;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class viewSolutions extends BaseActivity {

    private Spinner languageSpinner;
    private TextView solutionTextView;
    private Problem problem; // Assuming Problem is a Serializable class
    private HashMap<String, String> answersMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_solutions);

        // Initialize views
        languageSpinner = findViewById(R.id.language_spinner);
        solutionTextView = findViewById(R.id.solution_text_view);

        // Get the Problem object from the Intent
        Intent intent = getIntent();
        if (intent != null) {
            problem = (Problem) intent.getSerializableExtra("problem");

            if (problem != null) {
                answersMap.putAll(problem.getAnswers());
                // Optionally set the default language's solution if needed
                if (!answersMap.isEmpty()) {
                    String defaultLanguage = answersMap.keySet().iterator().next();
                    solutionTextView.setText(answersMap.get(defaultLanguage));
                }
            } else {
                solutionTextView.setText("Problem data not found.");
            }
        }

        // Set a listener for the language spinner
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Get the selected language
                String selectedLanguage = parent.getItemAtPosition(position).toString();
                displaySolutionForLanguage(selectedLanguage);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });

        String[] languages = getResources().getStringArray(R.array.languages_array);
        int[] icons = {
                R.drawable.hinticon,
                R.drawable.cplusplusicon,
                R.drawable.javaicons,
                R.drawable.pythonicon,
                R.drawable.javascripticons
        };

        LanguageAdapter adapter = new LanguageAdapter(this, languages, icons);
        Spinner languageSpinner = findViewById(R.id.language_spinner);
        languageSpinner.setAdapter(adapter);
    }

    // Display solution based on selected language
    private void displaySolutionForLanguage(String language) {
        String solution = answersMap.get(language);
        if (solution != null) {
            solution = solution.replace("`", "").trim();
            SpannableString highlightedSolution = highlightCode(solution, language);
            solutionTextView.setText(highlightedSolution);
        } else {
            solutionTextView.setText("No solution available for " + language);
        }
    }

    private SpannableString highlightCode(String code, String language) {
        SpannableString spannable = new SpannableString(code);

        // Define keywords for different languages
        String[] javaKeywords = new String[]{"public", "private", "class", "int", "float", "String", "void", "if", "else", "return"};
        String[] cppKeywords = new String[]{"int", "float", "double", "char", "if", "else", "return", "class"};
        String[] pythonKeywords = new String[]{"def", "return", "if", "else", "for", "while", "import", "class"};
        String[] jsKeywords = new String[]{"function", "return", "var", "let", "const", "if", "else", "class"};

        String[] keywords;

        // Select keywords based on the selected language
        switch (language.toLowerCase()) {
            case "java":
                keywords = javaKeywords;
                break;
            case "c++":
                keywords = cppKeywords;
                break;
            case "python":
                keywords = pythonKeywords;
                break;
            case "javascript":
                keywords = jsKeywords;
                break;
            default:
                keywords = new String[]{};
                break;
        }

        // Apply color to keywords
        for (String keyword : keywords) {
            int index = code.indexOf(keyword);
            while (index >= 0) {
                spannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.keywordColor)), index, index + keyword.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                index = code.indexOf(keyword, index + 1);
            }
        }

        // Highlight brackets and braces in yellow
        String bracketsPattern = "[\\[\\]{}()]";
        Pattern pattern = Pattern.compile(bracketsPattern);
        Matcher matcher = pattern.matcher(code);
        while (matcher.find()) {
            spannable.setSpan(
                    new ForegroundColorSpan(getResources().getColor(R.color.bracketsColor)), // Yellow for brackets and braces
                    matcher.start(),
                    matcher.end(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }

        return spannable;
    }
}