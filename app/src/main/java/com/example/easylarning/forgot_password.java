package com.example.easylarning;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.text.TextWatcher;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Objects;

public class forgot_password extends AppCompatActivity {

    private TextInputEditText emailEditText;
    private TextInputLayout emailLayout;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        Button btnSignIn = findViewById(R.id.btn_signup);
        emailEditText = findViewById(R.id.email_edittext);
        emailLayout = findViewById(R.id.email_layout);
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        emailEditText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateEmail();
            }
        });
        btnSignIn.setOnClickListener(v -> {
            if (validateEmail()) {
                String email = Objects.requireNonNull(emailEditText.getText()).toString().trim();
                checkEmailInFirestore(email);
            }
        });
    }

    private void checkEmailInFirestore(String email) {
        firestore.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (!task.getResult().isEmpty()) {
                            // Email exists in Firestore, send password reset email
                            sendPasswordResetEmail(email);
                        } else {
                            emailLayout.setError("Email does not exist");
                            emailLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
                        }
                    } else {
                        Log.e("ForgotPassword", "Error getting documents: ", task.getException());
                        emailLayout.setError("Error checking email");
                        emailLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
                    }
                });
    }

    private void sendPasswordResetEmail(String email) {
        firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        emailLayout.setError(null);
                        emailLayout.setHelperText("Password reset email sent successfully");
                        emailLayout.setHelperTextColor(ColorStateList.valueOf(Color.parseColor("#1E88E5")));
                        new Handler().postDelayed(() -> {
                            Intent i = new Intent(forgot_password.this, MainActivity.class);
                            startActivity(i);
                            finish();
                        },2000);

                    } else {
                        emailLayout.setError("Failed to send reset email");
                        emailLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
                        Log.e("ForgotPassword", "Error sending reset email: " +
                                task.getException().getMessage());
                    }
                });
    }


    private boolean validateEmail() {
        String email = emailEditText.getText().toString().trim().toLowerCase();
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        if (email.isEmpty()) {
            emailLayout.setError("Email is required");
            emailLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() || !email.matches(emailRegex)) {
            emailLayout.setError("Invalid email format");
            emailLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else {
            emailLayout.setError(null);
            return true;
        }
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    }
}