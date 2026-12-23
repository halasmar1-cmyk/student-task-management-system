package com.codetitans.studenttasks;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    private SessionManager sessionManager;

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

        TextView tvWelcome =
                findViewById(R.id.tvWelcome);

        Button btnLogout =
                findViewById(R.id.btnLogout);

        Button btnCancel =
                findViewById(R.id.btnCancel);


        tvWelcome.setText(
                "Welcome back, " + sessionManager.getName()
        );


        btnLogout.setOnClickListener(v ->

                startActivity(
                        new Intent(
                                this,
                                LogoutActivity.class
                        )
                )
        );


        btnCancel.setOnClickListener(v ->
                finish());
    }

    private void returnToLogin() {

        Intent intent = new Intent(
                this,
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