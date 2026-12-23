package com.codetitans.studenttaskmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.codetitans.studenttaskmanagement.models.Task;
import com.codetitans.studenttaskmanagement.network.ApiClient;
import com.codetitans.studenttaskmanagement.network.TaskApi;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskListActivity extends AppCompatActivity {

    private RecyclerView recyclerTasks;
    private FloatingActionButton fabAddTask;
    private final List<Task> taskList = new ArrayList<>();
    private TaskAdapter adapter;
    private TaskApi taskApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        recyclerTasks = findViewById(R.id.recyclerTasks);
        fabAddTask = findViewById(R.id.fabAddTask);

        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        taskApi = ApiClient.getClient().create(TaskApi.class);

        adapter = new TaskAdapter(taskList, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onTaskClick(Task task) {
                Intent intent = new Intent(TaskListActivity.this, TaskDetailsActivity.class);
                intent.putExtra("task", task);
                startActivity(intent);
            }

            @Override
            public void onStatusChanged(Task task, boolean isCompleted) {
                String newStatus = isCompleted ? "Completed" : "Pending";
                updateTaskStatus(task, newStatus);
            }
        });
        recyclerTasks.setAdapter(adapter);

        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TaskListActivity.this, TaskFormActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        taskApi.listTasks("list").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(TaskListActivity.this, "فشل تحميل المهام", Toast.LENGTH_SHORT).show();
                    return;
                }

                JsonObject body = response.body();
                String status = body.has("status") && !body.get("status").isJsonNull()
                        ? body.get("status").getAsString()
                        : "";
                if (!"success".equalsIgnoreCase(status)) {
                    String msg = body.has("message") && !body.get("message").isJsonNull()
                            ? body.get("message").getAsString()
                            : "تعذر جلب المهام";
                    Toast.makeText(TaskListActivity.this, msg, Toast.LENGTH_SHORT).show();
                    return;
                }

                taskList.clear();
                if (body.has("tasks") && body.get("tasks").isJsonArray()) {
                    JsonArray arr = body.getAsJsonArray("tasks");
                    Gson gson = new Gson();
                    for (JsonElement el : arr) {
                        Task t = gson.fromJson(el, Task.class);
                        taskList.add(t);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(TaskListActivity.this, "خطأ اتصال: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTaskStatus(Task task, String newStatus) {
        taskApi.updateTask(
                "update",
                task.getTaskId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getPriority(),
                newStatus
        ).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                JsonObject body = response.body();
                String resStatus = (body != null && body.has("status") && !body.get("status").isJsonNull())
                        ? body.get("status").getAsString()
                        : "";

                if (response.isSuccessful() && "success".equalsIgnoreCase(resStatus)) {
                    task.setStatus(newStatus);
                    adapter.notifyDataSetChanged();
                } else {
                    loadTasks();
                    Toast.makeText(TaskListActivity.this, "تعذر تحديث الحالة", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                loadTasks();
                Toast.makeText(TaskListActivity.this, "خطأ أثناء تحديث الحالة", Toast.LENGTH_SHORT).show();
            }
        });
    }
}