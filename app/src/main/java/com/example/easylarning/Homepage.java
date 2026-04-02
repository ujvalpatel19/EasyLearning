package com.example.easylarning;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class Homepage extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private FrameLayout frameLayout;
    private TabLayout tabLayout;
    private ImageView navDrawerIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);

        // Initialize views
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        viewPager = findViewById(R.id.mainframe);
        frameLayout = findViewById(R.id.framecontainer);
        tabLayout = findViewById(R.id.tab_layout);

        // Setup NavigationView listener
        navigationView.setNavigationItemSelectedListener(this);

        // Setup ViewPager2 with TabLayout using an anonymous inner class
        setupViewPager(viewPager);
        setupTabLayout(tabLayout, viewPager);
        frameLayout.setVisibility(View.GONE);

        // Set OnClickListener for ImageView to open the drawer
        navDrawerIcon = findViewById(R.id.navigationdrawericon);
        navDrawerIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        Menu navMenu = navigationView.getMenu();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();

            // Reference to Firestore
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            // Fetch user document from Firestore
            db.collection("users").document(uid).get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            DocumentSnapshot document = task.getResult();
                            if (document != null && document.exists()) {
                                String userType = document.getString("type");

                                if ("A".equals(userType)) {
                                    // Admin user: Show Dashboard and Reports
                                    navMenu.findItem(R.id.nav_dashboard).setVisible(true);
                                    navMenu.findItem(R.id.nav_reports).setVisible(true);
                                    navMenu.findItem(R.id.nav_view_feedback).setVisible(true);
                                } else {
                                    // Non-admin user: Hide restricted items
                                    navMenu.findItem(R.id.nav_dashboard).setVisible(false);
                                    navMenu.findItem(R.id.nav_reports).setVisible(false);
                                    navMenu.findItem(R.id.nav_view_feedback).setVisible(false);
                                }
                            } else {
                                // Document does not exist or is missing "type" field
                                navMenu.findItem(R.id.nav_dashboard).setVisible(false);
                                navMenu.findItem(R.id.nav_reports).setVisible(false);
                                navMenu.findItem(R.id.nav_view_feedback).setVisible(false);
                            }
                        } else {
                            // Firestore fetch failed
                            navMenu.findItem(R.id.nav_dashboard).setVisible(false);
                            navMenu.findItem(R.id.nav_reports).setVisible(false);
                            navMenu.findItem(R.id.nav_view_feedback).setVisible(false);
                        }
                    });
        } else {
            // No user logged in: Hide restricted items
            navMenu.findItem(R.id.nav_dashboard).setVisible(false);
            navMenu.findItem(R.id.nav_reports).setVisible(false);
            navMenu.findItem(R.id.nav_view_feedback).setVisible(false);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment selectedFragment = null;

        if (item.getItemId() == R.id.nav_home) {
            viewPager.setVisibility(View.VISIBLE);
            tabLayout.setVisibility(View.VISIBLE);
            frameLayout.setVisibility(View.GONE);
        } else if (item.getItemId() == R.id.nav_dashboard) {
            selectedFragment = new Dashboard_frag();
            viewPager.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            frameLayout.setVisibility(View.VISIBLE);
        } else if (item.getItemId() == R.id.nav_reports) {
            selectedFragment = new nav_reportsfrag();
            viewPager.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            frameLayout.setVisibility(View.VISIBLE);
        } else if (item.getItemId() == R.id.nav_users) {
            selectedFragment = new nav_usersfrag();
            viewPager.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            frameLayout.setVisibility(View.VISIBLE);
        }else if (item.getItemId() == R.id.nav_submissions) {
            selectedFragment = new nav_submission();
            viewPager.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            frameLayout.setVisibility(View.VISIBLE);
        }
        else if (item.getItemId() == R.id.nav_settings) {
            selectedFragment = new nav_settingsfrag();
            viewPager.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            frameLayout.setVisibility(View.VISIBLE);
        }
        else if (item.getItemId() == R.id.nav_view_feedback) {
            selectedFragment = new view_feedbacks();
            viewPager.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            frameLayout.setVisibility(View.VISIBLE);
        }
        else if (item.getItemId() == R.id.nav_feedback) {
            selectedFragment = new FeedbackFrag();
            viewPager.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            frameLayout.setVisibility(View.VISIBLE);
        } else if (item.getItemId() == R.id.nav_logout) {
            logout();
            viewPager.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            frameLayout.setVisibility(View.VISIBLE);
        }

        if (selectedFragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.framecontainer, selectedFragment)
                    .commit();
        }

        // Close the navigation drawer after selection
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void setupViewPager(ViewPager2 viewPager) {
        // Initialize the adapter directly in this method
        viewPager.setAdapter(new FragmentStateAdapter(this) {
            private static final int NUM_PAGES = 3; // Number of pages (fragments) in the ViewPager2

            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0:
                        return new HomeFrag(); // Replace with your actual fragment for Tab 1
                    case 1:
                        return new Problem_list_frag(); // Replace with your actual fragment for Tab 2
                    case 2:
                        return new CompilerFrag(); // Replace with your actual fragment for Tab 3
                    default:
                        return new HomeFrag(); // Default fragment
                }
            }

            @Override
            public int getItemCount() {
                return NUM_PAGES;
            }
        });
    }

    private void setupTabLayout(TabLayout tabLayout, ViewPager2 viewPager) {
        // Attach the TabLayout to the ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                switch (position) {
                    case 0:
                        tab.setText("Home");
                        break;
                    case 1:
                        tab.setText("Problems");
                        break;
                    case 2:
                            tab.setText("Compiler");
                        break;
                }
            }
        }).attach();
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Exit")
                .setMessage("Are you sure you want to exit?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Call the default implementation to finish the activity and exit
                        Homepage.super.onBackPressed();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    public void logout() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            String userId = firebaseUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference userRef = db.collection("users").document(userId);

            Map<String, Object> statusMap = new HashMap<>();
            statusMap.put("isOnline", false);
            statusMap.put("lastOnline", Timestamp.now());

            userRef.set(statusMap, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {
                        FirebaseAuth.getInstance().signOut();

                        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.clear();
                        editor.apply();

                        Intent intent = new Intent(this, MainActivity.class);
                        startActivity(intent);

                        finish();
                    })
                    .addOnFailureListener(e -> {
                    });
        } else {
            // If the user is not logged in, just redirect
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void updateUserStatusToOffline() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        if (firebaseUser != null) {
            String userId = firebaseUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference userRef = db.collection("users").document(userId);

            Map<String, Object> statusMap = new HashMap<>();
            statusMap.put("isOnline", false);
            statusMap.put("lastOnline", Timestamp.now());
            userRef.set(statusMap, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {
                    })
                    .addOnFailureListener(e -> {
                    });
        }
    }

    private void updateUserStatusToOnline() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        if (firebaseUser != null) {
            String userId = firebaseUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference userRef = db.collection("users").document(userId);
            Map<String, Object> statusMap = new HashMap<>();
            statusMap.put("isOnline", true);
            userRef.set(statusMap, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {
                    })
                    .addOnFailureListener(e -> {
                    });
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        updateUserStatusToOffline();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        updateUserStatusToOffline();
    }
    @Override
    protected void onResume() {
        super.onResume();
        updateUserStatusToOnline();
    }
}