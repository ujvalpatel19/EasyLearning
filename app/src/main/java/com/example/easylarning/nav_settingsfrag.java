package com.example.easylarning;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class nav_settingsfrag extends Fragment {

    private static final int IMAGE_REQUEST_CODE = 1000;
    private static final int STORAGE_PERMISSION_CODE = 101;

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private StorageReference storageRef;

    private TextView usernameTextView, emailTextView;
    private ImageView profileImageView;
    private Button changePasswordButton;

    public nav_settingsfrag() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_nav_settingsfrag, container, false);

        // Initialize Firebase instances
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageRef = storage.getReference();

        // UI components
        profileImageView = view.findViewById(R.id.profile_image);
        usernameTextView = view.findViewById(R.id.setusername);
        emailTextView = view.findViewById(R.id.setemail);
        changePasswordButton = view.findViewById(R.id.changePasswordButton);

        // Fetch and display user data
        fetchUserData();

        // Change Password functionality
        changePasswordButton.setOnClickListener(v -> showPopupMenu(v));

        // Click listener for profile image to upload
        profileImageView.setOnClickListener(v -> checkStoragePermission());

        return view;
    }

    private void fetchUserData() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            emailTextView.setText(user.getEmail());

            // Fetch other user details from Firestore
            DocumentReference userRef = db.collection("users").document(user.getUid());
            userRef.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String username = documentSnapshot.getString("username");
                    usernameTextView.setText(username);

                    String profileImageUrl = documentSnapshot.getString("profileImageUrl");
                    if (profileImageUrl != null) {
                        // Load the image without third-party libraries
                        new LoadImageTask(profileImageView).execute(profileImageUrl);
                    } else {
                        profileImageView.setImageResource(R.drawable.default_image);
                    }
                }
            });
        }
    }

    private void checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Check for the new permission introduced in Android 13
            if (ContextCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                // Request the permission
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, STORAGE_PERMISSION_CODE);
            } else {
                // Permission already granted
                openImageChooser();
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { // Android 10 (API 29) or higher
            // Check for READ_EXTERNAL_STORAGE for Android 10 and 11
            if (ContextCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                // Request the permission
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
            } else {
                // Permission already granted
                openImageChooser();
            }
        } else {
            // For versions below Android 10, just open the image chooser
            openImageChooser();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
                openImageChooser();
            } else {
                // Permission denied
                Toast.makeText(getActivity(), "Permission denied to read your media files", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, IMAGE_REQUEST_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == IMAGE_REQUEST_CODE && resultCode == getActivity().RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            uploadImageToFirebase(imageUri);
        }
    }

    private void uploadImageToFirebase(Uri imageUri) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            StorageReference fileReference = storageRef.child("profile_images/" + userId + ".jpg");

            fileReference.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        fileReference.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                            String downloadUrl = downloadUri.toString();
                            saveImageUrlToFirestore(userId, downloadUrl);

                            // Immediately update the profileImageView with the new image URI
                            new LoadImageTask(profileImageView).execute(downloadUrl);
                            Toast.makeText(getActivity(), "Image uploaded successfully", Toast.LENGTH_SHORT).show();
                        });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getActivity(), "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void saveImageUrlToFirestore(String userId, String imageUrl) {
        DocumentReference userRef = db.collection("users").document(userId);
        userRef.update("profileImageUrl", imageUrl)
                .addOnSuccessListener(aVoid -> Log.d("nav_settingsfrag", "Image URL updated successfully"))
                .addOnFailureListener(e -> Log.e("nav_settingsfrag", "Error updating image URL", e));
    }

    private void sendPasswordResetEmail() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            String email = user.getEmail();
            auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(getActivity(), "Reset link sent to " + email, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getActivity(), "Failed to send reset link", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void showPopupMenu(View view) {
        // Create a Dialog with custom style
        Dialog dialog = new Dialog(getActivity(), R.style.CustomDialog);
        dialog.setContentView(R.layout.popup_menu); // Use your confirmation dialog layout
        dialog.setCancelable(true);

        // Find buttons in the dialog
        Button confirmButton = dialog.findViewById(R.id.confirmButton);
        Button cancelButton = dialog.findViewById(R.id.cancelButton);
        confirmButton.setBackgroundColor(getResources().getColor(R.color.light_green)); // Set to a lighter color
        cancelButton.setBackgroundColor(getResources().getColor(R.color.light_red)); // Set to a lighter color

        // Set up the confirm button action
        confirmButton.setOnClickListener(v -> {
            sendPasswordResetEmail(); // Send reset link
            dialog.dismiss(); // Close the dialog
        });

        // Set up the cancel button action
        cancelButton.setOnClickListener(v -> dialog.dismiss()); // Close the dialog

        // Show the dialog
        dialog.show();
    }

    // AsyncTask to load the image in the background
    private static class LoadImageTask extends AsyncTask<String, Void, Bitmap> {
        @SuppressLint("StaticFieldLeak")
        private final ImageView imageView;

        LoadImageTask(ImageView imageView) {
            this.imageView = imageView;
        }

        @Override
        protected Bitmap doInBackground(String... params) {
            String urlString = params[0];
            Bitmap bitmap = null;
            try {
                // Create URL object
                URL url = new URL(urlString);
                // Open connection
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();
                // Get input stream
                InputStream input = connection.getInputStream();
                // Decode the stream into a Bitmap
                bitmap = BitmapFactory.decodeStream(input);
            } catch (Exception e) {
                Log.e("LoadImageTask", "Error loading image", e);
            }
            return bitmap;
        }

        @Override
        protected void onPostExecute(Bitmap result) {
            if (result != null) {
                imageView.setImageBitmap(result);
            } else {
                imageView.setImageResource(R.drawable.default_image); // Fallback image
            }
        }
    }
}