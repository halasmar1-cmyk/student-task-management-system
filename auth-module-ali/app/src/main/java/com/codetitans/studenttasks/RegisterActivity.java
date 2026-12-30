
package com.codetitans.studenttasks;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirm;

    private CheckBox cbShow;

    private Button btnRegister;

    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);

        cbShow = findViewById(R.id.cbShow);
        btnRegister = findViewById(R.id.btnRegister);
        progress = findViewById(R.id.progress);

        TextView tvLogin = findViewById(R.id.Login);

        tvLogin.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> doRegister());

        cbShow.setOnCheckedChangeListener(
                (button, checked) -> showPasswords(checked));
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);

        showPasswords(cbShow.isChecked());
    }

    private void showPasswords(boolean show) {

        int type = InputType.TYPE_CLASS_TEXT |
                (show
                        ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        : InputType.TYPE_TEXT_VARIATION_PASSWORD);

        for (EditText field :
                new EditText[]{etPassword, etConfirm}) {

            int selection = field.getSelectionStart();

            field.setInputType(type);

            int length = field.getText().length();

            field.setSelection(
                    Math.max(0, Math.min(selection, length)));
        }
    }

    private void doRegister() {

        String name = etName.getText().toString().trim();

        String email = etEmail.getText().toString().trim();

        String password = etPassword.getText().toString();

        String confirm = etConfirm.getText().toString();

        if (name.isEmpty()) {
            etName.setError("Full name is required");
            etName.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (password.length() < 8) {
            etPassword.setError(
                    "Password must contain at least 8 characters");
            etPassword.requestFocus();
            return;
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            etPassword.setError(
                    "Password is too long (maximum 72 UTF-8 bytes)");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            etConfirm.setError("Passwords do not match");
            etConfirm.requestFocus();
            return;
        }

        setLoading(true);

        ApiClient.register(name, email, password,
                new ApiClient.Callback() {

                    @Override
                    public void onSuccess(
                            JSONObject response,
                            String cookie) {

                        setLoading(false);

                        Toast.makeText(
                                RegisterActivity.this,
                                "Account created successfully. Please log in.",
                                Toast.LENGTH_LONG
                        ).show();

                        Intent intent = new Intent(
                                RegisterActivity.this,
                                LoginActivity.class);

                        intent.addFlags(
                                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP);

                        intent.putExtra("registered_email", email);

                        startActivity(intent);

                        finish();
                    }

                    @Override
                    public void onError(String message) {

                        setLoading(false);

                        new AlertDialog.Builder(
                                RegisterActivity.this)

                                .setTitle("Registration failed")
                                .setMessage(message)
                                .setPositiveButton("OK", null)
                                .show();
                    }
                });
    }

    private void setLoading(boolean loading) {

        btnRegister.setEnabled(!loading);

        progress.setVisibility(
                loading ? View.VISIBLE : View.GONE);
    }
}
