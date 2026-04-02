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
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.DialogInterface;

import androidx.appcompat.app.AlertDialog;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import androidx.annotation.NonNull;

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
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends BaseActivity {

    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private LottieAnimationView lottieLoader;
    private FrameLayout frame;

    // firebase variables
    private FirebaseAuth mAuth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize the views
        emailEditText = findViewById(R.id.email_edittext);
        passwordEditText = findViewById(R.id.password_edittext);
        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        lottieLoader = findViewById(R.id.successloader);
        frame = findViewById(R.id.animeframe);

        // firebase initialization
        mAuth = FirebaseAuth.getInstance();

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        boolean isRegistered = sharedPreferences.getBoolean("isRegistered", false);

        if (isRegistered) {
            // If the user is registered, go to Homepage or login directly
            Intent intent = new Intent(MainActivity.this, Homepage.class);
            startActivity(intent);
            finish();
        }


        TextView forgot = findViewById(R.id.txt_forgotpass);
        forgot.setOnClickListener(v->
        {
            Intent i = new Intent(MainActivity.this,forgot_password.class);
            startActivity(i);
        });



        TextView txtSignin = findViewById(R.id.txt_signin);
        Button btnSignIn = findViewById(R.id.btn_signup);

        // Add TextWatchers for real-time validation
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

        // Handle Sign In button click
        btnSignIn.setOnClickListener(view -> {
            if (validateInputs()) {
                signInUser(emailEditText.getText().toString().trim().toLowerCase(), passwordEditText.getText().toString().trim());
            }
        });

        // Handle text Sign In link click
        txtSignin.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, Registration.class);
            startActivity(intent);
        });
    }

    private boolean validateInputs() {
        boolean isValid = true;

        // Validate email
        if (!validateEmail()) {
            isValid = false;
        }

        // Validate password
        if (!validatePassword()) {
            isValid = false;
        }

        // Show a Toast message if any field is invalid
        if (!isValid) {
            Toast.makeText(MainActivity.this, "Please correct the fields", Toast.LENGTH_SHORT).show();
        }

        return isValid;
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

    private boolean validatePassword() {
        String password = passwordEditText.getText().toString().trim();
        if (password.isEmpty()) {
            passwordLayout.setError("Password is required");
            passwordLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else if (password.length() < 6) { // Assuming minimum 6 characters for password
            passwordLayout.setError("Password must be at least 6 characters");
            passwordLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED));
            return false;
        } else {
            passwordLayout.setError(null);
            return true;
        }
    }

    private void signInUser(String email, String password) {

        if (!isNetworkAvailable()) {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("No Internet Connection")
                    .setMessage("Please turn on the internet to proceed.")
                    .setCancelable(false)
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            //nothing
                        }
                    })
                    .show();
            return;
        }
        // Use Firebase Auth to sign in with email and password
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();

                            if (user != null) {
                                String uid = user.getUid();
                                saveUserRegistrationStatus(uid);
                            }
                            updateUserStatus();

                            showLoader();
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    hideLoader();
                                    Intent i = new Intent(MainActivity.this, Homepage.class);
                                    startActivity(i);
                                    finish();
                                }
                            },1500);

                        } else {
                            //String errorMessage = task.getException().getMessage();
                            emailLayout.setError("Invalid email or password");
                            passwordEditText.setText("");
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
                        (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            } else {
                NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
                return activeNetworkInfo != null && activeNetworkInfo.isConnected();
            }
        }
        return false;
    }

    private void showLoader() {
        frame.setVisibility(View.VISIBLE);
        lottieLoader.playAnimation();
    }
    private void hideLoader() {
        lottieLoader.cancelAnimation();
        frame.setVisibility(View.GONE);
    }

    // Custom SimpleTextWatcher class to avoid implementing all methods of TextWatcher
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

    public void updateUserStatus() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            String userId = firebaseUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference userRef = db.collection("users").document(userId);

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
}