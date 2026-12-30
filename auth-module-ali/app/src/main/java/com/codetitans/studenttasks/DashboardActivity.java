package com.codetitans.studenttasks;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);
        sessionManager.restoreSession();

        if (!sessionManager.isLoggedIn()) {
            returnToLogin();
            return;
        }

        // Initialize views
        Button btnProfile = findViewById(R.id.btnProfile);
        Button btnSettings = findViewById(R.id.btnSettings);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnCancel = findViewById(R.id.btnCancel);
        Button btnAddTask = findViewById(R.id.btnAddTask);

        tvWelcome = findViewById(R.id.tvWelcome);

        // Profile
        btnProfile.setOnClickListener(v -> {
            startActivity(
                    new Intent(this, ProfileActivity.class)
            );
        });

        // Settings
        btnSettings.setOnClickListener(v -> {
            startActivity(
                    new Intent(this, SettingsActivity.class)
            );
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            startActivity(
                    new Intent(this, LogoutActivity.class)
            );
        });

        // Cancel
        btnCancel.setOnClickListener(v -> finish());

        // Add New Task
        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    AddTaskActivity.class
            );
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sessionManager != null && tvWelcome != null) {
            String name = sessionManager.getName();

            if (name == null || name.trim().isEmpty()) {
                name = "Student";
            }

            tvWelcome.setText("Welcome back, " + name);
        }
    }

    private void returnToLogin() {
        Intent intent = new Intent(
                DashboardActivity.this,
                LoginActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}