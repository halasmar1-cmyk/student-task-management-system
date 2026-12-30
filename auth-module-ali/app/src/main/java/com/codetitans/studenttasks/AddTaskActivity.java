package com.codetitans.studenttasks;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTaskTitle;
    private EditText etTaskDescription;

    private LinearLayout btnDueDate;
    private TextView tvDueDate;

    private Spinner spinnerPriority;

    private Button btnSaveTask;
    private Button btnCancelTask;

    private ImageView ivBack;

    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        initializeViews();
        setupPrioritySpinner();
        setupListeners();
    }

    // Initialize XML views
    private void initializeViews() {

        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDescription = findViewById(R.id.etTaskDescription);

        btnDueDate = findViewById(R.id.btnDueDate);
        tvDueDate = findViewById(R.id.tvDueDate);

        spinnerPriority = findViewById(R.id.spinnerPriority);

        btnSaveTask = findViewById(R.id.btnSaveTask);
        btnCancelTask = findViewById(R.id.btnCancelTask);

        ivBack = findViewById(R.id.ivBack);
    }

    // Setup Priority Spinner
    private void setupPrioritySpinner() {

        String[] priorities = {
                "Low",
                "Medium",
                "High"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        priorities
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerPriority.setAdapter(adapter);

        // Default priority
        spinnerPriority.setSelection(1);
    }

    // Setup click listeners
    private void setupListeners() {

        // Open Date Picker
        btnDueDate.setOnClickListener(v -> openDatePicker());

        // Save Task
        btnSaveTask.setOnClickListener(v -> saveTask());

        // Cancel
        btnCancelTask.setOnClickListener(v -> finish());

        // Back Button
        ivBack.setOnClickListener(v -> finish());
    }

    // Open Calendar
    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,
                        (view, selectedYear, selectedMonth, selectedDay) -> {

                            selectedDate = String.format(
                                    Locale.getDefault(),
                                    "%02d/%02d/%04d",
                                    selectedDay,
                                    selectedMonth + 1,
                                    selectedYear
                            );

                            tvDueDate.setText(selectedDate);

                            tvDueDate.setTextColor(
                                    getResources().getColor(
                                            android.R.color.darker_gray
                                    )
                            );
                        },
                        year,
                        month,
                        day
                );

        datePickerDialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        datePickerDialog.show();
    }

    // Validate and prepare Task
    private void saveTask() {

        String title = etTaskTitle.getText()
                .toString()
                .trim();

        String description = etTaskDescription.getText()
                .toString()
                .trim();

        String priority = spinnerPriority.getSelectedItem()
                .toString();

        // Validate title
        if (title.isEmpty()) {

            etTaskTitle.setError("Please enter task title");
            etTaskTitle.requestFocus();

            return;
        }

        // Validate due date
        if (selectedDate.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select a due date",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Task information is ready
        Toast.makeText(
                this,
                "Task details validated successfully",
                Toast.LENGTH_SHORT
        ).show();

        // Return task information to the previous screen
        android.content.Intent resultIntent =
                new android.content.Intent();

        resultIntent.putExtra("task_title", title);
        resultIntent.putExtra("task_description", description);
        resultIntent.putExtra("task_due_date", selectedDate);
        resultIntent.putExtra("task_priority", priority);

        setResult(RESULT_OK, resultIntent);

        finish();
    }
}
