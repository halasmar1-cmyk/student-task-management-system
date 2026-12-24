package com.codetitans.studenttaskmanagement.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.codetitans.studenttaskmanagement.R;
import com.codetitans.studenttaskmanagement.SessionManager;
import com.codetitans.studenttaskmanagement.LoginActivity;
import com.codetitans.studenttaskmanagement.LogoutActivity;
import com.codetitans.studenttaskmanagement.TaskListActivity;
import com.codetitans.studenttaskmanagement.TaskFormActivity;
import com.codetitans.studenttaskmanagement.network.ApiClient;
import com.codetitans.studenttaskmanagement.network.TaskApi;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private TextView tvWelcome;
    private TextView tvTotalTasks;
    private TextView tvCompletedTasks;
    private TextView tvPendingTasks;
    private TextView tvInProgressTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        sessionManager.restoreSession();

        if (!sessionManager.isLoggedIn()) {
            openLogin();
            return;
        }

        setContentView(R.layout.activity_dashboard);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalTasks = findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = findViewById(R.id.tvCompletedTasks);
        tvPendingTasks = findViewById(R.id.tvPendingTasks);
        tvInProgressTasks = findViewById(R.id.tvInProgressTasks);

        tvWelcome.setText("Welcome Back, " 
                + sessionManager.getName() + "!");

        findViewById(R.id.btnManageTasks).setOnClickListener(v ->
                startActivity(new Intent(this, TaskListActivity.class)));

        findViewById(R.id.btnAddTask).setOnClickListener(v ->
                startActivity(new Intent(this, TaskFormActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v ->
                startActivity(new Intent(this, LogoutActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sessionManager != null && sessionManager.isLoggedIn()) {
            loadStatistics();
        }
    }

    private void loadStatistics() {

        TaskApi taskApi = ApiClient.getClient().create(TaskApi.class);

        taskApi.listTasks("list").enqueue(new Callback<JsonObject>() {

            @Override
            public void onResponse(Call<JsonObject> call,
                                   Response<JsonObject> response) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (!response.isSuccessful() || response.body() == null) {
                    showError();
                    return;
                }

                JsonObject body = response.body();

                if (!body.has("tasks") || !body.get("tasks").isJsonArray()) {

                    if (body.has("message") &&
                            "Please login first".equalsIgnoreCase(
                                    body.get("message").getAsString())) {

                        sessionManager.clear();
                        openLogin();
                        return;
                    }

                    showError();
                    return;
                }

                JsonArray tasks = body.getAsJsonArray("tasks");

                int total = tasks.size();
                int completed = 0;
                int pending = 0;
                int inProgress = 0;

                for (JsonElement element : tasks) {

                    JsonObject task = element.getAsJsonObject();

                    if (!task.has("status") || task.get("status").isJsonNull()) {
                        continue;
                    }

                    String status = task.get("status").getAsString();

                    if ("Completed".equalsIgnoreCase(status)) {
                        completed++;
                    } else if ("Pending".equalsIgnoreCase(status)) {
                        pending++;
                    } else if ("In Progress".equalsIgnoreCase(status)) {
                        inProgress++;
                    }
                }

                tvTotalTasks.setText(String.valueOf(total));
                tvCompletedTasks.setText(String.valueOf(completed));
                tvPendingTasks.setText(String.valueOf(pending));
                tvInProgressTasks.setText(String.valueOf(inProgress));
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (!isFinishing() && !isDestroyed()) {
                    showError();
                }
            }
        });
    }

    private void showError() {

        tvTotalTasks.setText("--");
        tvCompletedTasks.setText("--");
        tvPendingTasks.setText("--");
        tvInProgressTasks.setText("--");

        Toast.makeText(this,
                "Unable to load task statistics",
                Toast.LENGTH_SHORT).show();
    }

    private void openLogin() {

        Intent intent = new Intent(this, LoginActivity.class);

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
