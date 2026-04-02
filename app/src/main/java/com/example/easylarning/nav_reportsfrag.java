package com.example.easylarning;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class nav_reportsfrag extends Fragment {
    private EditText edtTo;
    private EditText edtFrom;
    private Spinner spinnerTimeOptions;
    private TableLayout tableLayout;

    public nav_reportsfrag() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_nav_reportsfrag, container, false);

        // Initialize EditTexts and TableLayout
        edtTo = view.findViewById(R.id.edtto);
        edtFrom = view.findViewById(R.id.edtfrom);
        tableLayout = view.findViewById(R.id.tableLayout);

        // Set EditTexts to not be editable
        edtTo.setFocusable(false);
        edtFrom.setFocusable(false);

        // Set onClickListener to show DatePickerDialog
        edtTo.setOnClickListener(v -> showDatePickerDialog(edtTo));
        edtFrom.setOnClickListener(v -> showDatePickerDialog(edtFrom));

        // Initialize Spinner
        spinnerTimeOptions = view.findViewById(R.id.spinnerTimeOptions);
        String[] languages = getResources().getStringArray(R.array.report_options);
        int[] icons = {
                R.drawable.baseline_navigate_next_24,
                R.drawable.daily_report,
                R.drawable.monthly_report,
                R.drawable.annual_report
        };

        LanguageAdapter adapter = new LanguageAdapter(getContext(), languages, icons);
        spinnerTimeOptions.setAdapter(adapter);

        // Button to generate report
        view.findViewById(R.id.btnGenerateReport).setOnClickListener(v -> generateReport());

        return view;
    }

//    private void showDatePickerDialog(final EditText editText) {
//        final Calendar calendar = Calendar.getInstance();
//        int year = calendar.get(Calendar.YEAR);
//        int month = calendar.get(Calendar.MONTH);
//        int day = calendar.get(Calendar.DAY_OF_MONTH);
//
//        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(),
//                (view, year1, monthOfYear, dayOfMonth) -> {
//                    String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1;
//                    editText.setText(selectedDate);
//                }, year, month, day);
//        datePickerDialog.show();
//    }

    private void showDatePickerDialog(final EditText editText) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(),
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1;
                    editText.setText(selectedDate);
                }, year, month, day);

            // Set minimum date to January 1, 2024 for "From" field
            Calendar minDateCalendar = Calendar.getInstance();
            minDateCalendar.set(2024, Calendar.JANUARY, 1); // January 1, 2024
            datePickerDialog.getDatePicker().setMinDate(minDateCalendar.getTimeInMillis());
            datePickerDialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());
        datePickerDialog.show();
    }


    private boolean isDateRangeValid(String fromDate, String toDate) {
        try {
            Calendar fromCalendar = Calendar.getInstance();
            Calendar toCalendar = Calendar.getInstance();

            String[] fromParts = fromDate.split("/");
            String[] toParts = toDate.split("/");

            // Set the from date
            fromCalendar.set(Integer.parseInt(fromParts[2]), Integer.parseInt(fromParts[1]) - 1, Integer.parseInt(fromParts[0]));
            // Set the to date
            toCalendar.set(Integer.parseInt(toParts[2]), Integer.parseInt(toParts[1]) - 1, Integer.parseInt(toParts[0]));

            // Return true if 'from' is before or equal to 'to'
            return !fromCalendar.after(toCalendar);
        } catch (Exception e) {
            Log.e("DateValidation", "Error parsing dates", e);
            return false; // If there’s an error in parsing, consider it invalid
        }
    }

    private void generateReport() {
        String fromDate = edtFrom.getText().toString();
        String toDate = edtTo.getText().toString();
        String reportType = (spinnerTimeOptions != null) ? spinnerTimeOptions.getSelectedItem().toString() : null;

        // Validate inputs
        if (TextUtils.isEmpty(fromDate) || TextUtils.isEmpty(toDate)) {
            Toast.makeText(getContext(), "Please select both dates", Toast.LENGTH_SHORT).show();
            Log.d("ReportGeneration", "From or To date is empty");
            return;
        }

        // Validate the date range
        if (!isDateRangeValid(fromDate, toDate)) {
            Toast.makeText(getContext(), "'From' date must be before 'To' date", Toast.LENGTH_SHORT).show();
            Log.d("ReportGeneration", "Invalid date range");
            return;
        }

        if ("Learner Submission Reports".equals(reportType)) {
            Log.d("ReportGeneration", "Fetching submission reports");
            fetchSubmissionsReport(convertToFirestoreTimestamp(fromDate), convertToFirestoreTimestamp(toDate));
        }else if ("Learner Joining reports".equals(reportType)) {
            Log.d("ReportGeneration", "Fetching learner joining reports");
            fetchLearnerJoiningReport(convertToFirestoreTimestamp(fromDate), convertToFirestoreTimestamp(toDate));
        }
        else {
            Toast.makeText(getContext(), "Please select a valid report type", Toast.LENGTH_SHORT).show();
            Log.d("ReportGeneration", "Invalid report type selected: " + reportType);
        }
    }

    private Timestamp convertToFirestoreTimestamp(String dateString) {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date date = format.parse(dateString);
            assert date != null;
            return new Timestamp(date);
        } catch (ParseException e) {
            Log.e("DateConversion", "Error converting date: " + dateString, e);
            return null;
        }
    }


    private void fetchSubmissionsReport(Timestamp fromDateFirestore, Timestamp toDateFirestore) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference submissionsRef = db.collection("submission");
        CollectionReference usersRef = db.collection("users");

        Log.d("DateRange", "From: " + fromDateFirestore + " To: " + toDateFirestore);

        // Clear the table before fetching new data
        tableLayout.removeAllViews();

        // Query for submissions that are greater than or equal to the fromDate and less than or equal to the toDate
        Query query = submissionsRef
                .whereGreaterThanOrEqualTo("date", fromDateFirestore)
                .whereLessThanOrEqualTo("date", toDateFirestore);

        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                QuerySnapshot querySnapshot = task.getResult();
                if (querySnapshot != null && !querySnapshot.isEmpty()) {
                    List<DocumentSnapshot> submissionDocuments = querySnapshot.getDocuments();

                    // Create a map to track user submission counts
                    Map<String, Integer> userSubmissionCount = new HashMap<>();

                    // Loop through submissions and count for each user
                    for (DocumentSnapshot submissionDoc : submissionDocuments) {
                        String learnerId = submissionDoc.getString("uid");
                        if (learnerId != null) {
                            userSubmissionCount.put(learnerId, userSubmissionCount.getOrDefault(learnerId, 0) + 1);
                        }
                    }

                    // Now fetch usernames based on learner IDs
                    if (!userSubmissionCount.isEmpty()) {
                        Log.d("ReportGeneration", "Submissions found, fetching usernames");
                        fetchUsernamesAndDisplay(userSubmissionCount, usersRef);
                    }

                } else {
                    Toast.makeText(getContext(), "No submissions found within date range", Toast.LENGTH_SHORT).show();
                    Log.d("ReportGeneration", "No submissions found within date range");
                }
            } else {
                Log.e("FirestoreError", "Error fetching documents: ", task.getException());
                Toast.makeText(getContext(), "Error fetching data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUsernamesAndDisplay(Map<String, Integer> userSubmissionCount, CollectionReference usersRef) {
        Map<String, Integer> usernameSubmissionCount = new HashMap<>();
        final int[] completedRequests = {0}; // Track completed requests

        for (String learnerId : userSubmissionCount.keySet()) {
            usersRef.whereEqualTo("uid", learnerId).get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    QuerySnapshot userDocs = task.getResult();
                    if (!userDocs.isEmpty()) {
                        DocumentSnapshot userDoc = userDocs.getDocuments().get(0);
                        String username = userDoc.getString("username");

                        if (username != null) {
                            usernameSubmissionCount.put(username, userSubmissionCount.get(learnerId));
                        }
                    }
                } else {
                    Log.e("FirestoreError", "Error fetching usernames: ", task.getException());
                }

                // Increment completedRequests count
                completedRequests[0]++;
                if (completedRequests[0] == userSubmissionCount.size()) {
                    displaySubmissionsInTable(usernameSubmissionCount);
                }
            });
        }
    }

    private void displaySubmissionsInTable(Map<String, Integer> userSubmissionCount) {
        tableLayout.removeAllViews();

        // Add header row
        TableRow headerRow = new TableRow(getContext());
        TextView learnerHeader = new TextView(getContext());
        learnerHeader.setText("Learner");
        learnerHeader.setTextColor(getResources().getColor(android.R.color.white));
        learnerHeader.setPadding(16, 16, 16, 16);
        learnerHeader.setBackgroundResource(R.drawable.tablebackground); // Apply border

        TextView countHeader = new TextView(getContext());
        countHeader.setText("Submissions");
        countHeader.setTextColor(getResources().getColor(android.R.color.white));
        countHeader.setPadding(16, 16, 16, 16);
        countHeader.setBackgroundResource(R.drawable.tablebackground); // Apply border

        headerRow.addView(learnerHeader);
        headerRow.addView(countHeader);
        tableLayout.addView(headerRow);

        // Add rows for each learner
        for (Map.Entry<String, Integer> entry : userSubmissionCount.entrySet()) {
            TableRow row = new TableRow(getContext());

            // Learner Name
            TextView learnerName = new TextView(getContext());
            learnerName.setText(entry.getKey());  // Display learner name (uid for now)
            learnerName.setTextColor(getResources().getColor(android.R.color.white));
            learnerName.setPadding(16, 16, 16, 16);
            learnerName.setBackgroundResource(R.drawable.tablebackground); // Apply border
            row.addView(learnerName);

            // Submission Count
            TextView submissionCount = new TextView(getContext());
            submissionCount.setText(String.valueOf(entry.getValue()));  // Display count of submissions
            submissionCount.setTextColor(getResources().getColor(android.R.color.white));
            submissionCount.setPadding(16, 16, 16, 16);
            submissionCount.setBackgroundResource(R.drawable.tablebackground); // Apply border
            row.addView(submissionCount);

            // Add row to the table
            tableLayout.addView(row);
        }

        // Add total submissions row
        int totalSubmissions = userSubmissionCount.values().stream().mapToInt(Integer::intValue).sum();
        TableRow totalRow = new TableRow(getContext());

        TextView totalLabel = new TextView(getContext());
        totalLabel.setText("Total");
        totalLabel.setTextColor(getResources().getColor(android.R.color.white));
        totalLabel.setPadding(16, 16, 16, 16);
        totalLabel.setBackgroundResource(R.drawable.tablebackground); // Apply border
        totalRow.addView(totalLabel);

        TextView totalValue = new TextView(getContext());
        totalValue.setText(String.valueOf(totalSubmissions));
        totalValue.setTextColor(getResources().getColor(android.R.color.white));
        totalValue.setPadding(16, 16, 16, 16);
        totalValue.setBackgroundResource(R.drawable.tablebackground); // Apply border
        totalRow.addView(totalValue);

        tableLayout.addView(totalRow);
    }

    private void fetchLearnerJoiningReport(Timestamp fromDateFirestore, Timestamp toDateFirestore) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference usersRef = db.collection("users");

        Log.d("DateRange", "From: " + fromDateFirestore + " To: " + toDateFirestore);

        // Clear the table before fetching new data
        tableLayout.removeAllViews();

        // Query for users whose join date is within the selected range
        Query query = usersRef
                .whereGreaterThanOrEqualTo("joindate", fromDateFirestore)
                .whereLessThanOrEqualTo("joindate", toDateFirestore);

        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                QuerySnapshot querySnapshot = task.getResult();
                if (querySnapshot != null && !querySnapshot.isEmpty()) {
                    List<DocumentSnapshot> userDocuments = querySnapshot.getDocuments();

                    // Create a map to store user details
                    Map<String, String> userJoinDates = new HashMap<>();

                    // Loop through users and extract username and joindate
                    for (DocumentSnapshot userDoc : userDocuments) {
                        String username = userDoc.getString("username");
                        Timestamp joindateTimestamp = userDoc.getTimestamp("joindate");
                        String joindate = joindateTimestamp != null ? new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(joindateTimestamp.toDate()) : "N/A";

                        if (username != null) {
                            userJoinDates.put(username, joindate);
                        }
                    }

                    // Display the results in the table layout
                    displayLearnerJoinDatesInTable(userJoinDates);

                } else {
                    Toast.makeText(getContext(), "No learners found within date range", Toast.LENGTH_SHORT).show();
                    Log.d("ReportGeneration", "No learners found within date range");
                }
            } else {
                Log.e("FirestoreError", "Error fetching user documents: ", task.getException());
                Toast.makeText(getContext(), "Error fetching data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayLearnerJoinDatesInTable(Map<String, String> userJoinDates) {
        tableLayout.removeAllViews(); // Clear previous rows

        // Add header row
        TableRow headerRow = new TableRow(getContext());

        // Index Header
        TextView indexHeader = new TextView(getContext());
        indexHeader.setText("No.");
        indexHeader.setTextColor(getResources().getColor(android.R.color.white));
        indexHeader.setPadding(16, 16, 16, 16);
        indexHeader.setBackgroundResource(R.drawable.tablebackground); // Apply border
        headerRow.addView(indexHeader);

        // Learner Header
        TextView learnerHeader = new TextView(getContext());
        learnerHeader.setText("Learner");
        learnerHeader.setTextColor(getResources().getColor(android.R.color.white));
        learnerHeader.setPadding(16, 16, 16, 16);
        learnerHeader.setBackgroundResource(R.drawable.tablebackground); // Apply border
        headerRow.addView(learnerHeader);

        // Join Date Header
        TextView joinDateHeader = new TextView(getContext());
        joinDateHeader.setText("Join Date");
        joinDateHeader.setTextColor(getResources().getColor(android.R.color.white));
        joinDateHeader.setPadding(16, 16, 16, 16);
        joinDateHeader.setBackgroundResource(R.drawable.tablebackground); // Apply border
        headerRow.addView(joinDateHeader);

        tableLayout.addView(headerRow);

        // Add rows for each learner with index
        int index = 1;
        for (Map.Entry<String, String> entry : userJoinDates.entrySet()) {
            TableRow row = new TableRow(getContext());

            // Index Column
            TextView indexText = new TextView(getContext());
            indexText.setText(String.valueOf(index));  // Display index number
            indexText.setTextColor(getResources().getColor(android.R.color.white));
            indexText.setPadding(16, 16, 16, 16);
            indexText.setBackgroundResource(R.drawable.tablebackground); // Apply border
            row.addView(indexText);

            // Learner Name
            TextView learnerName = new TextView(getContext());
            learnerName.setText(entry.getKey());  // Display learner name
            learnerName.setTextColor(getResources().getColor(android.R.color.white));
            learnerName.setPadding(16, 16, 16, 16);
            learnerName.setBackgroundResource(R.drawable.tablebackground); // Apply border
            row.addView(learnerName);

            // Join Date
            TextView joinDate = new TextView(getContext());
            joinDate.setText(entry.getValue());  // Display join date
            joinDate.setTextColor(getResources().getColor(android.R.color.white));
            joinDate.setPadding(16, 16, 16, 16);
            joinDate.setBackgroundResource(R.drawable.tablebackground); // Apply border
            row.addView(joinDate);

            // Add row to the table
            tableLayout.addView(row);

            // Increment the index for the next learner
            index++;
        }
    }
}