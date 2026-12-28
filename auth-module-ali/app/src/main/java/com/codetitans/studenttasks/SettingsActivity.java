
package com.codetitans.studenttasks;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat swNotifications;
    private TextView tvNotifStatus;

    private boolean updatingSwitch = false;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {

                        boolean enabled =
                                granted && hasNotificationPermission();

                        NotificationPrefs.setEnabled(this, enabled);

                        showNotificationState(enabled);

                        if (!granted) {
                            Toast.makeText(
                                    this,
                                    "Notification permission was denied",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_settings);

        swNotifications = findViewById(R.id.swNotifications);
        tvNotifStatus = findViewById(R.id.tvNotifStatus);

        findViewById(R.id.ivBack).setOnClickListener(v ->
                finish());

        findViewById(R.id.rowProfile).setOnClickListener(v ->
                startActivity(new Intent(
                        this, ProfileActivity.class)));

        findViewById(R.id.rowPassword).setOnClickListener(v ->
                startActivity(new Intent(
                        this, ChangePasswordActivity.class)));

        findViewById(R.id.rowLogout).setOnClickListener(v ->
                startActivity(new Intent(
                        this, LogoutActivity.class)));

        swNotifications.setOnCheckedChangeListener(
                (button, checked) -> {

                    if (updatingSwitch) return;

                    if (checked && !hasNotificationPermission()) {

                        if (Build.VERSION.SDK_INT >=
                                Build.VERSION_CODES.TIRAMISU) {

                            permissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS);
                        }

                    } else {

                        NotificationPrefs.setEnabled(
                                this, checked);

                        showNotificationState(checked);
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (swNotifications != null) {

            boolean enabled =
                    NotificationPrefs.isEnabled(this)
                            && hasNotificationPermission();

            showNotificationState(enabled);
        }
    }

    private boolean hasNotificationPermission() {

        if (Build.VERSION.SDK_INT <
                Build.VERSION_CODES.TIRAMISU) {
            return true;
        }

        return ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void showNotificationState(boolean enabled) {

        updatingSwitch = true;

        swNotifications.setChecked(enabled);

        updatingSwitch = false;

        tvNotifStatus.setText(
                enabled
                        ? "Task reminders are on"
                        : "Task reminders are off");
    }
}
