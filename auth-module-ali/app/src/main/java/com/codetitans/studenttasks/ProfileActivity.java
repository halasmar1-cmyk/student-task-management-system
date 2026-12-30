package com.codetitans.studenttasks;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_profile);

        session = new SessionManager(this);
        session.restoreSession();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());

        // الزر الجديد: يفتح شاشة تغيير كلمة السر
        findViewById(R.id.btnChangePassword).setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class)));

        show(session.getName(), session.getEmail());
        setLoading(true);
        ProfileApi.get(session, callback(null, null));
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Full name is required");
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
        } else {
            setLoading(true);
            ProfileApi.update(name, email, session, callback(name, email));
        }
    }

    private ApiClient.Callback callback(String newName, String newEmail) {
        return new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject r, String cookie) {
                setLoading(false);

                String name = newName != null
                        ? newName
                        : r.optString("name", session.getName());
                String email = newEmail != null
                        ? newEmail
                        : r.optString("email", session.getEmail());

                session.saveProfile(name, email);
                show(name, email);

                if (newName != null) {
                    Toast.makeText(ProfileActivity.this,
                            "Profile updated",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(ProfileActivity.this,
                        message,
                        Toast.LENGTH_LONG).show();
            }
        };
    }

    private void show(String name, String email) {
        ((TextView) findViewById(R.id.tvName)).setText(name);
        etName.setText(name);
        etEmail.setText(email);
    }

    private void setLoading(boolean loading) {
        findViewById(R.id.btnSave).setEnabled(!loading);
        findViewById(R.id.progress).setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}