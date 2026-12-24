package com.codetitans.studenttaskmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class LogoutActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_logout);

        sessionManager = new SessionManager(this);
        sessionManager.restoreSession();

        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnCancel = findViewById(R.id.btnCancel);

        btnCancel.setOnClickListener(v -> finish());

        btnLogout.setOnClickListener(v -> {

            btnLogout.setEnabled(false);
            btnCancel.setEnabled(false);

            ApiClient.logout(new ApiClient.Callback() {

                @Override
                public void onSuccess(JSONObject response, String cookie) {

                    sessionManager.clear();

                    Toast.makeText(
                            LogoutActivity.this,
                            "Logged out successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    openLogin();
                }

                @Override
                public void onError(String message) {

                    btnLogout.setEnabled(true);
                    btnCancel.setEnabled(true);

                    Toast.makeText(
                            LogoutActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        });
    }

    private void openLogin() {

        Intent intent = new Intent(
                LogoutActivity.this,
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
