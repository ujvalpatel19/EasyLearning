package com.example.easylarning;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.content.DialogInterface;
import androidx.appcompat.app.AlertDialog;
import android.text.TextWatcher;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class Registration extends BaseActivity {

    //create firebase db and auth variables
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    //field variables
    private TextInputLayout usernameLayout, emailLayout, passwordLayout, confirmPasswordLayout;
    private TextInputEditText usernameEditText, emailEditText, passwordEditText, confirmPasswordEditText;
    private TextView loginintent;
    private LottieAnimationView lottieLoader;
    private FrameLayout frame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration); // Updated to reflect the registration.xml

        // Initialize layouts and edit texts
        usernameLayout = findViewById(R.id.username_layout);
        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        confirmPasswordLayout = findViewById(R.id.confirm_password_layout);

        usernameEditText = findViewById(R.id.username_edittext);
        emailEditText = findViewById(R.id.email_edittext);
        passwordEditText = findViewById(R.id.password_edittext);
        confirmPasswordEditText = findViewById(R.id.confirm_password_edittext);
        loginintent = findViewById(R.id.txt_signup);
        lottieLoader = findViewById(R.id.successloader);
        frame = findViewById(R.id.animeframe);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Check if the user is already registered
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        boolean isRegistered = sharedPreferences.getBoolean("isRegistered", false);

        if (isRegistered) {
            // If the user is registered, go to Homepage or login directly
            Intent intent = new Intent(Registration.this, Homepage.class);
            startActivity(intent);
            finish();
        }

        // Button click listener
        findViewById(R.id.btn_signup).setOnClickListener(view -> validateInputs());

        loginintent.setOnClickListener(v -> {
            Intent i = new Intent(Registration.this,MainActivity.class);
            startActivity(i);
        });

        usernameEditText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateUsername();
            }
        });

        emailEditText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateEmail();
            }
        });

        passwordEditText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validatePassword();
            }
        });

        confirmPasswordEditText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateConfirmPassword();
            }
        });
    }

    private void validateInputs() {
        boolean isValid = true;

        // Validate fields
        boolean usernameValid = validateUsername();
        boolean emailValid = validateEmail();
        boolean passwordValid = validatePassword();
        boolean confirmPasswordValid = validateConfirmPassword();

        if (!usernameValid || !emailValid || !passwordValid || !confirmPasswordValid) {
            isValid = false;
        }

        if (isValid) {
            checkUniqueUser(emailEditText.getText().toString().trim().toLowerCase(), usernameEditText.getText().toString().trim(), passwordEditText.getText().toString().trim());
        }
    }

    private boolean validateUsername() {
        String username = usernameEditText.getText().toString().trim();
        if (TextUtils.isEmpty(username)) {
            usernameLayout.setError("Username is required");
            usernameLayout.setEndIconDrawable(R.drawable.baseline_error_24); // Replace with your alert icon
            usernameLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else if (username.length() > 15) {
            usernameLayout.setError("Username is maximum 15 characters");
            usernameLayout.setEndIconDrawable(R.drawable.baseline_error_24); // Replace with your alert icon
            usernameLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        }
        else if (username.length() < 6) {
            usernameLayout.setError("Username must be at least 6 characters");
            usernameLayout.setEndIconDrawable(R.drawable.baseline_error_24); // Replace with your alert icon
            usernameLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        }
        else if (!username.matches(".*[a-zA-Z]+.*")) {
            usernameLayout.setError("Username must be at least 6 characters");
            usernameLayout.setEndIconDrawable(R.drawable.baseline_error_24); // Replace with your alert icon
            usernameLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        }
        else {
            usernameLayout.setError(null);
            return true;
        }
    }

    private boolean validateEmail() {
        String email = emailEditText.getText().toString().trim().toLowerCase();
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches() || !email.matches(emailRegex)) {
            emailLayout.setError("Invalid email address");
            emailLayout.setEndIconDrawable(R.drawable.baseline_error_24);
            emailLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else {
            emailLayout.setError(null);
            return true;
        }
    }

    private boolean validatePassword() {
        String password = passwordEditText.getText().toString().trim();
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            passwordLayout.setError("Password must be at least 6 characters");
            passwordLayout.setEndIconDrawable(R.drawable.baseline_error_24);
            passwordLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else {
            passwordLayout.setError(null);
            return true;
        }
    }

    private boolean validateConfirmPassword() {
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();
        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordLayout.setError("Confirm password is required");
            confirmPasswordLayout.setEndIconDrawable(R.drawable.baseline_error_24);
            confirmPasswordLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else if (!TextUtils.equals(password, confirmPassword)) {
            confirmPasswordLayout.setError("Passwords do not match");
            confirmPasswordLayout.setEndIconDrawable(R.drawable.baseline_error_24);
            confirmPasswordLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else {
            confirmPasswordLayout.setError(null);
            return true;
        }
    }
    //check user is exist or not
    private void checkUniqueUser(String email, String username, String password) {

        if (!isNetworkAvailable()) {
            new AlertDialog.Builder(Registration.this)
                    .setTitle("No Internet Connection")
                    .setMessage("Please turn on the internet to proceed.")
                    .setCancelable(false)  // Prevents the dialog from being dismissed
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            //nothing
                        }
                    })
                    .show();
            return;
        }

        db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            if (!task.getResult().isEmpty()) {
                                emailLayout.setError("Email already exists");
                                emailLayout.setEndIconDrawable(R.drawable.baseline_error_24);
                            } else {
                                checkUsernameAndRegister(email, username, password);
                            }
                        } else {
                            Toast.makeText(Registration.this, "Error checking email.", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // check username is exist or not
    private void checkUsernameAndRegister(String email, String username, String password) {
        db.collection("users")
                .whereEqualTo("username", username)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            if (!task.getResult().isEmpty()) {
                                usernameLayout.setError("Username already exists");
                                usernameLayout.setEndIconDrawable(R.drawable.baseline_error_24);
                            } else {
                                registerUser(email, username, password);
                            }
                        } else {
                            Toast.makeText(Registration.this, "Error checking username.", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void registerUser(String email, String username, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                createUserInFirestore(user.getUid(), email, username);
                            }
                        } else {
                            Toast.makeText(Registration.this, "Authentication failed.", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
    private void createUserInFirestore(String uid, String email, String username) {

        Map<String, Object> user = new HashMap<>();
        user.put("uid", uid);
        user.put("email", email);
        user.put("username", username);
        user.put("joindate", FieldValue.serverTimestamp());

        db.collection("users").document(uid)
                .set(user)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            saveUserRegistrationStatus(uid);
                            showLoader();
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    hideLoader();
                                    updateUserStatus();
                                    Toast.makeText(Registration.this, "User registered successfully.", Toast.LENGTH_LONG).show();
                                    Intent i = new Intent(Registration.this, Homepage.class);
                                    startActivity(i);
                                    finish();
                                }
                            },1500);
                        } else {
                            Toast.makeText(Registration.this, "Failed to register user.", Toast.LENGTH_LONG).show();
                        }

                    }

                });
}
    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network network = connectivityManager.getActiveNetwork();
                if (network == null) {
                    return false;
                }
                NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(network);
                return networkCapabilities != null &&
                        (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            } else {
                NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
                return activeNetworkInfo != null && activeNetworkInfo.isConnected();
            }
        }
        return false;
    }

    public void updateUserStatus() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            String userId = firebaseUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference userRef = db.collection("users").document(userId);

            // Create a map for the user's status
            Map<String, Object> statusMap = new HashMap<>();
            statusMap.put("isOnline", true);
            statusMap.put("lastOnline", Timestamp.now());
            userRef.set(statusMap, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {
                    })
                    .addOnFailureListener(e -> {
                    });
        }
    }

    private void showLoader() {
        frame.setVisibility(View.VISIBLE);
        lottieLoader.playAnimation();
    }
    private void hideLoader() {
        lottieLoader.cancelAnimation();
        frame.setVisibility(View.GONE);
    }
    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    }
    private void saveUserRegistrationStatus(String uid) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isRegistered", true);
        editor.putString("uid", uid);
        editor.apply();
    }

}