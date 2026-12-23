
package com.codetitans.studenttaskmanagement;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.codetitans.studenttaskmanagement.models.Task;
import com.codetitans.studenttaskmanagement.network.ApiClient;
import com.codetitans.studenttaskmanagement.network.TaskApi;
import com.google.gson.JsonObject;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskFormActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etDueDate;
    private Spinner spPriority, spStatus;
    private Button btnSaveTask;
    private TaskApi taskApi;
    private Task editingTask;

    private final String[] priorities = {"High", "Medium", "Low"};
    private final String[] statuses = {"Pending", "Completed"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_form);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDueDate = findViewById(R.id.etDueDate);
        spPriority = findViewById(R.id.spPriority);
        spStatus = findViewById(R.id.spStatus);
        btnSaveTask = findViewById(R.id.btnSaveTask);

        taskApi = ApiClient.getClient().create(TaskApi.class);

        spPriority.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, priorities));
        spStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, statuses));

        etDueDate.setOnClickListener(v -> showDatePicker());

        if (getIntent() != null && getIntent().hasExtra("task")) {
            editingTask = (Task) getIntent().getSerializableExtra("task");
            populateForm(editingTask);
            setTitle("تعديل مهمة");
        } else {
            setTitle("إضافة مهمة");
        }

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            etDueDate.setText(formatted);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void populateForm(Task task) {
        etTitle.setText(task.getTitle());
        etDescription.setText(task.getDescription());
        etDueDate.setText(task.getDueDate());

        setSpinnerSelection(spPriority, priorities, task.getPriority());
        setSpinnerSelection(spStatus, statuses, task.getStatus());
    }

    private void setSpinnerSelection(Spinner spinner, String[] values, String target) {
        if (target == null) return;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(target)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();
        String priority = (String) spPriority.getSelectedItem();
        String status = (String) spStatus.getSelectedItem();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("العنوان مطلوب");
            etTitle.requestFocus();
            return;
        }

        btnSaveTask.setEnabled(false);

        Callback<JsonObject> callback = new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                btnSaveTask.setEnabled(true);
                JsonObject body = response.body();
                String resStatus = (body != null && body.has("status") && !body.get("status").isJsonNull())
                        ? body.get("status").getAsString()
                        : "";

                if (response.isSuccessful() && "success".equalsIgnoreCase(resStatus)) {
                    Toast.makeText(TaskFormActivity.this, "تم الحفظ بنجاح", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    String msg = (body != null && body.has("message") && !body.get("message").isJsonNull())
                            ? body.get("message").getAsString()
                            : "تعذر حفظ المهمة";
                    Toast.makeText(TaskFormActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                btnSaveTask.setEnabled(true);
                Toast.makeText(TaskFormActivity.this, "خطأ اتصال: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        if (editingTask == null) {
            taskApi.createTask("create", title, description, dueDate, priority, status).enqueue(callback);
        } else {
            taskApi.updateTask("update", editingTask.getTaskId(), title, description, dueDate, priority, status)
                    .enqueue(callback);
        }
    }
}

