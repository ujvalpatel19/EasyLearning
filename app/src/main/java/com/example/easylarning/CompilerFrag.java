package com.example.easylarning;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;


public class CompilerFrag extends Fragment {

    private Spinner languageSpinner;
    private EditText codeInput;
    private Button runButton;
    private TextView outputView;
    private int lastHighlightedLine;

    public CompilerFrag() {
        super(R.layout.fragment_compiler);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        languageSpinner = view.findViewById(R.id.spinner_languages);
        codeInput = view.findViewById(R.id.code_input);
        runButton = view.findViewById(R.id.btn_run);
        outputView = view.findViewById(R.id.output_view);
        TextView lineNumbers = view.findViewById(R.id.line_numbers);
        lastHighlightedLine = -1;

        runButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String code = codeInput.getText().toString();
                String language = languageSpinner.getSelectedItem().toString();
                executeCode(language, code);
            }
        });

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

        LanguageAdapter adapter = new LanguageAdapter(getContext(), languages, icons);
        Spinner languageSpinner = view.findViewById(R.id.spinner_languages);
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

        codeInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int currentLine = codeInput.getLayout().getLineForOffset(codeInput.getSelectionStart()) + 1; // +1 to adjust for 0-index
                if (currentLine != lastHighlightedLine) {
                    lastHighlightedLine = currentLine;
                    updateLineNumbers(codeInput, lineNumbers);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        updateLineNumbers(codeInput, lineNumbers);
    }

    private void executeCode(String language, String code) {
        String clientId = "2526016a8ceecdab65ddf4dec422bdd5";
        String clientSecret = "8917d57179baf1db93464e235e3a03a00312d81beeb9b18fa5d8f060f5ce8314";
        String languageId = getLanguageId(language);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL("https://api.jdoodle.com/v1/execute");
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("POST");
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json");

                    JSONObject jsonBody = new JSONObject();
                    jsonBody.put("clientId", clientId);
                    jsonBody.put("clientSecret", clientSecret);
                    jsonBody.put("script", code);
                    jsonBody.put("language", languageId);
                    jsonBody.put("versionIndex", "0");

                    OutputStream outputStream = connection.getOutputStream();
                    outputStream.write(jsonBody.toString().getBytes());
                    outputStream.flush();
                    outputStream.close();

                    int responseCode = connection.getResponseCode();
                    if (responseCode == 200) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;

                        while ((line = reader.readLine()) != null) {
                            sb.append(line);
                        }
                        reader.close();

                        JSONObject jsonResponse = new JSONObject(sb.toString());
                        String output = jsonResponse.getString("output");
                        String memory = jsonResponse.getString("memory");
                        String cpuTime = jsonResponse.getString("cpuTime");

                        String formattedOutput = "Output:\n" + output +
                                "\nMemory Usage: " + memory +
                                "\nCPU Time: " + cpuTime + " ms";

                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                outputView.setText(formattedOutput);
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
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

        return languageMap.getOrDefault(language, "python3");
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
}