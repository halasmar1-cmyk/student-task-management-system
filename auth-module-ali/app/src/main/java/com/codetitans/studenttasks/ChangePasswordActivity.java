package com.codetitans.studenttasks;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText etCurrent, etNew, etConfirm;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        session = new SessionManager(this);
        session.restoreSession();

        etCurrent = findViewById(R.id.etCurrent);
        etNew = findViewById(R.id.etNew);
        etConfirm = findViewById(R.id.etConfirm);
        CheckBox cbShow = findViewById(R.id.cbShow);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnChange).setOnClickListener(v -> submit());

        cbShow.setOnCheckedChangeListener((button, checked) -> {
            int type = InputType.TYPE_CLASS_TEXT | (checked
                    ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    : InputType.TYPE_TEXT_VARIATION_PASSWORD);
            for (EditText field : new EditText[]{etCurrent, etNew, etConfirm}) {
                field.setInputType(type);
                field.setSelection(field.getText().length());
            }
        });
    }

    private void submit() {
        String current = etCurrent.getText().toString();
        String next = etNew.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (current.isEmpty()) {
            etCurrent.setError("Current password is required");
            etCurrent.requestFocus();
            return;
        }
        if (next.length() < 8) {
            etNew.setError("Password must contain at least 8 characters");
            etNew.requestFocus();
            return;
        }
        if (next.getBytes(StandardCharsets.UTF_8).length > 72) {
            etNew.setError("Password is too long (maximum 72 UTF-8 bytes)");
            etNew.requestFocus();
            return;
        }
        if (next.equals(current)) {
            etNew.setError("New password must be different from the current one");
            etNew.requestFocus();
            return;
        }
        if (!next.equals(confirm)) {
            etConfirm.setError("Passwords do not match");
            etConfirm.requestFocus();
            return;
        }

        setLoading(true);

        ProfileApi.changePassword(current, next, session, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response, String cookie) {
                setLoading(false);
                Toast.makeText(ChangePasswordActivity.this,
                        "Password updated successfully",
                        Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                new AlertDialog.Builder(ChangePasswordActivity.this)
                        .setTitle("Could not change password")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    private void setLoading(boolean loading) {
        findViewById(R.id.btnChange).setEnabled(!loading);
        findViewById(R.id.progress).setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}