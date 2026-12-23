package com.codetitans.studenttaskmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.codetitans.studenttaskmanagement.models.Task;
import com.codetitans.studenttaskmanagement.network.ApiClient;
import com.codetitans.studenttaskmanagement.network.TaskApi;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskDetailsActivity extends AppCompatActivity {

    private TextView tvDetailTitle, tvDetailMeta, tvDetailDescription;
    private Button btnEditTask, btnDeleteTask;
    private Task task;
    private TaskApi taskApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailMeta = findViewById(R.id.tvDetailMeta);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        btnEditTask = findViewById(R.id.btnEditTask);
        btnDeleteTask = findViewById(R.id.btnDeleteTask);

        taskApi = ApiClient.getClient().create(TaskApi.class);

        if (getIntent() != null && getIntent().hasExtra("task")) {
            task = (Task) getIntent().getSerializableExtra("task");
            bindTask();
        }

        btnEditTask.setOnClickListener(v -> {
            if (task == null) return;
            Intent intent = new Intent(TaskDetailsActivity.this, TaskFormActivity.class);
            intent.putExtra("task", task);
            startActivity(intent);
            finish();
        });

        btnDeleteTask.setOnClickListener(v -> confirmDelete());
    }

    private void bindTask() {
        if (task == null) return;
        tvDetailTitle.setText(task.getTitle());
        String meta = "الأولوية: " + (task.getPriority() != null ? task.getPriority() : "Medium")
                + " | الحالة: " + (task.getStatus() != null ? task.getStatus() : "Pending")
                + "\nتاريخ الاستحقاق: " + (task.getDueDate() != null ? task.getDueDate() : "-");
        tvDetailMeta.setText(meta);
        tvDetailDescription.setText(task.getDescription() != null ? task.getDescription() : "");
    }

    private void confirmDelete() {
        if (task == null) return;
        new AlertDialog.Builder(this)
                .setTitle("تأكيد الحذف")
                .setMessage("هل أنت متأكد من حذف هذه المهمة؟")
                .setPositiveButton("حذف", (dialog, which) -> deleteTask())
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void deleteTask() {
        btnDeleteTask.setEnabled(false);
        taskApi.deleteTask("delete", task.getTaskId()).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                btnDeleteTask.setEnabled(true);
                JsonObject body = response.body();
                String resStatus = (body != null && body.has("status") && !body.get("status").isJsonNull())
                        ? body.get("status").getAsString()
                        : "";
                if (response.isSuccessful() && "success".equalsIgnoreCase(resStatus)) {
                    Toast.makeText(TaskDetailsActivity.this, "تم حذف المهمة", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(TaskDetailsActivity.this, "تعذر حذف المهمة", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                btnDeleteTask.setEnabled(true);
                Toast.makeText(TaskDetailsActivity.this, "خطأ اتصال: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}



