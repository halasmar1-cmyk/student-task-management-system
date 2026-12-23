package com.codetitans.studenttaskmanagement;
import com.codetitans.studenttaskmanagement.activities.DashboardActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progress;
    private TextView tvRegister, tvForgot, tvTogglePassword;
    private SessionManager sessionManager;
    private boolean passwordVisible = false;
    private boolean openingDashboard = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);
        sessionManager.restoreSession();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgot = findViewById(R.id.tvForgot);
        tvTogglePassword = findViewById(R.id.tvTogglePassword);

        String registeredEmail =
                getIntent().getStringExtra("registered_email");

        if (registeredEmail != null) {
            etEmail.setText(registeredEmail);
        }

        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        tvForgot.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Password recovery")
                        .setMessage("Password recovery is not available in the current backend API.")
                        .setPositiveButton("OK", null)
                        .show());

        tvTogglePassword.setOnClickListener(v ->
                togglePasswordVisibility());

        btnLogin.setOnClickListener(v -> doLogin());


        if (sessionManager.isLoggedIn()) {
            openDashboard();
        }
    }


    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        if (intent != null) {
            String email =
                    intent.getStringExtra("registered_email");

            if (email != null && etEmail != null) {
                etEmail.setText(email);
            }
        }
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;

        etPassword.setInputType(passwordVisible
                ? InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        tvTogglePassword.setText(passwordVisible ? "Hide" : "Show");
        etPassword.setSelection(etPassword.getText().length());
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);

        ApiClient.login(email, password, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response, String cookie) {
                setLoading(false);

                if (cookie == null || cookie.trim().isEmpty()) {
                    showError("The server did not return a JSESSIONID session cookie.");
                    return;
                }

                String name = response.optString("name", "Student");
                int userId = response.optInt("userId", -1);

                sessionManager.save(name, userId, cookie);

                Toast.makeText(
                        LoginActivity.this,
                        "Welcome " + name,
                        Toast.LENGTH_SHORT
                ).show();

                openDashboard();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message);
            }
        });
    }

    private void openDashboard() {
        if (openingDashboard) return;

        openingDashboard = true;

        Intent intent = new Intent(this, DashboardActivity.class);

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    private void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Login failed")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
