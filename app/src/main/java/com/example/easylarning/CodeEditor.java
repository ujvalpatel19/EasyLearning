package com.example.easylarning;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

public class CodeEditor extends BaseActivity {

    private EditText codeInput;
    private Button runButton;
    private TextView outputView;
    private int lastHighlightedLine;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private Spinner languageSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_code_editor);

        codeInput = findViewById(R.id.code_input);
        languageSpinner = findViewById(R.id.spinner_languages);
        runButton = findViewById(R.id.btn_run);
        outputView = findViewById(R.id.output_view);
        TextView lineNumbers = findViewById(R.id.line_numbers);
        TextView problemTitleTextView = findViewById(R.id.problemtitle);
        lastHighlightedLine = -1;

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance(); // Initialize Firebase Auth

        Intent i = getIntent();
        String problemTitle = i.getStringExtra("problem_title");
        String problemId = i.getStringExtra("problem_id");
        String problemDifficulty = i.getStringExtra("problem_difficulty");

        if (problemTitle != null && !problemTitle.isEmpty()) {
            problemTitleTextView.setText(problemTitle);
        }

        codeInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int currentLine = codeInput.getLayout().getLineForOffset(codeInput.getSelectionStart()) + 1; // +1 to adjust for 0-index
                if (currentLine != lastHighlightedLine) {
                    lastHighlightedLine = currentLine;
                    updateLineNumbers(codeInput, lineNumbers);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        runButton.setOnClickListener(v -> {
            String code = codeInput.getText().toString();
            runCode(code, problemId, problemDifficulty);
        });

        updateLineNumbers(codeInput, lineNumbers);
        String[] languages = getResources().getStringArray(R.array.language_array);
        int[] icons = {
                R.drawable.cicon,
                R.drawable.csharpicon,
                R.drawable.cplusplusicon,
                R.drawable.javaicons,
                R.drawable.pythonicon,
                R.drawable.javascripticons,
                R.drawable.phpicon,
                R.drawable.nodejsicon,
                R.drawable.typescripticon,
                R.drawable.rubyicon,
                R.drawable.kotlinicon,
                R.drawable.swifticon,
                R.drawable.goicon,
                R.drawable.rusticon,
                R.drawable.darticon,
                R.drawable.bashicon
        };
        LanguageAdapter adapter = new LanguageAdapter(this, languages, icons);
        languageSpinner.setAdapter(adapter);

        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                codeInput.setText("");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void updateLineNumbers(EditText codeInput, TextView lineNumbers) {
        int lineCount = codeInput.getLineCount();
        int maxDigits = String.valueOf(lineCount).length();
        StringBuilder lineNumbersText = new StringBuilder();

        for (int i = 1; i <= lineCount; i++) {
            String formattedLineNumber = String.format("%" + maxDigits + "d", i);
            lineNumbersText.append(formattedLineNumber).append("\n");
        }
        SpannableString spannableString = new SpannableString(lineNumbersText.toString());
        if (lastHighlightedLine != -1 && lastHighlightedLine <= lineCount) {
            int start = (lastHighlightedLine - 1) * (maxDigits + 1);
            int end = start + maxDigits;
            spannableString.setSpan(new ForegroundColorSpan(Color.WHITE), start, end, 0);
        }

        lineNumbers.setText(spannableString);
    }

    private void runCode(String code, String problemId, String problemDifficulty) {
        new Thread(() -> {
            try {
                String lang = languageSpinner.getSelectedItem().toString();
                String language = getLanguageId(lang);
                String[] jdoodleResponse = executeJDoodleAPI(code, language);
                String output = jdoodleResponse[0];
                String statusCode = jdoodleResponse[1];
                runOnUiThread(() -> outputView.setText(output));

                if (output != null && statusCode.equals("200")) {
                    Toast.makeText(this, "status code : "+output, Toast.LENGTH_LONG).show();
                    saveSubmissionToFirebase(code, language, problemId, problemDifficulty); // Directly save on success
                }
                else
                {
                    Toast.makeText(this, "failed running", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(CodeEditor.this, e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private String[] executeJDoodleAPI(String code, String language) throws Exception {
        String apiUrl = "https://api.jdoodle.com/v1/execute"; // JDoodle API URL
        String clientId = "2526016a8ceecdab65ddf4dec422bdd5";
        String clientSecret = "79e97f8cce41a51b506e5c9666708e65fb15ec36fed9a9e591becba696697ee9";

        JSONObject requestBody = new JSONObject();
        requestBody.put("clientId", clientId);
        requestBody.put("clientSecret", clientSecret);
        requestBody.put("script", code);
        requestBody.put("language", language); // Add language to the request body
        requestBody.put("versionIndex", "0"); // Specify version index if necessary

        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestBody.toString().getBytes());
            os.flush();
        }

        StringBuilder response = new StringBuilder();
        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String line;
        while ((line = br.readLine()) != null) {
            response.append(line);
        }
        br.close();

        // Parse the response to extract output and detected language
        JSONObject jsonResponse = new JSONObject(response.toString());
        int statusCode = conn.getResponseCode();
        String output = jsonResponse.optString("output", "");

        return new String[]{output, String.valueOf(statusCode)};
    }

    private void saveSubmissionToFirebase(String code, String detectedLanguage, String problemId, String problemDifficulty) {
        String userId = auth.getCurrentUser().getUid();
        String date = String.valueOf(System.currentTimeMillis());

        Submission submission = new Submission(code, date, problemDifficulty, detectedLanguage, problemId, userId);
        db.collection("submission")
                .add(submission)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(CodeEditor.this, "Submission saved!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e("FirestoreError", "Error saving submission: " + e.getMessage());
                    Toast.makeText(CodeEditor.this, "Error saving submission", Toast.LENGTH_SHORT).show();
                });
    }

    private String getLanguageId(String language) {
        HashMap<String, String> languageMap = new HashMap<>();

        languageMap.put("C", "c");
        languageMap.put("C#", "csharp");
        languageMap.put("C++", "cpp");
        languageMap.put("Java", "java");
        languageMap.put("Python", "python3");
        languageMap.put("JavaScript", "nodejs");
        languageMap.put("PHP", "php");
        languageMap.put("NodeJs", "nodejs");
        languageMap.put("TypeScript", "typescript");
        languageMap.put("Ruby", "ruby");
        languageMap.put("Kotlin", "kotlin");
        languageMap.put("Swift", "swift");
        languageMap.put("Go", "go");
        languageMap.put("Rust", "rust");
        languageMap.put("Dart", "dart");
        languageMap.put("Bash", "bash");

        return languageMap.getOrDefault(language, "java"); // Default to Java if not found
    }
}