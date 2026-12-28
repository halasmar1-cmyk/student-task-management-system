package com.codetitans.studenttaskmanagement.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.codetitans.studenttaskmanagement.R;
import com.codetitans.studenttaskmanagement.adapters.TaskAdapter;
import com.codetitans.studenttaskmanagement.models.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.codetitans.studenttaskmanagement.utils.NotificationHelper;

public class TaskListActivity extends AppCompatActivity {

    private EditText etSearchTasks;
    private Spinner spFilterStatus;
    private Spinner spSortTasks;
    private RecyclerView rvTasks;
    private View layoutEmptyState;
    private Button btnEmptyAction;

    private TaskAdapter adapter;
    private final List<Task> allTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        etSearchTasks = findViewById(R.id.etSearchTasks);
        spFilterStatus = findViewById(R.id.spFilterStatus);
        spSortTasks = findViewById(R.id.spSortTasks);
        rvTasks = findViewById(R.id.rvTasks);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        btnEmptyAction = layoutEmptyState.findViewById(R.id.btnEmptyAction);

        adapter = new TaskAdapter();
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(adapter);

        setupSpinners();
        loadSampleTasks();
        setupListeners();
        applyFiltersAndSort();
        requestNotificationPermissionIfNeeded();
        checkAndNotifyOverdueTasks();
    }

    private void setupSpinners() {
        String[] statuses = {"الكل", "PENDING", "IN_PROGRESS", "COMPLETED"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterStatus.setAdapter(statusAdapter);

        String[] sorts = {"حسب التاريخ", "حسب الأولوية", "حسب المادة"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, sorts);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSortTasks.setAdapter(sortAdapter);
    }

    private void setupListeners() {
        etSearchTasks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFiltersAndSort();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        AdapterView.OnItemSelectedListener refreshListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFiltersAndSort();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spFilterStatus.setOnItemSelectedListener(refreshListener);
        spSortTasks.setOnItemSelectedListener(refreshListener);

        btnEmptyAction.setOnClickListener(v -> {
            etSearchTasks.setText("");
            spFilterStatus.setSelection(0);
        });
    }

    private void applyFiltersAndSort() {
        String query = etSearchTasks.getText().toString().trim().toLowerCase();
        String selectedStatus = (String) spFilterStatus.getSelectedItem();
        String selectedSort = (String) spSortTasks.getSelectedItem();

        List<Task> filtered = new ArrayList<>();
        for (Task task : allTasks) {
            String title = task.getTitle() != null ? task.getTitle().toLowerCase() : "";
            String subject = task.getSubject() != null ? task.getSubject().toLowerCase() : "";
            String status = task.getStatus() != null ? task.getStatus() : "";

            boolean matchesQuery = query.isEmpty() || title.contains(query) || subject.contains(query);
            boolean matchesStatus = "الكل".equals(selectedStatus) || status.equalsIgnoreCase(selectedStatus);

            if (matchesQuery && matchesStatus) {
                filtered.add(task);
            }
        }

        if ("حسب الأولوية".equals(selectedSort)) {
            Collections.sort(filtered, Comparator.comparingInt(t -> priorityRank(t.getPriority())));
        } else if ("حسب المادة".equals(selectedSort)) {
            Collections.sort(filtered, (a, b) -> safe(a.getSubject()).compareToIgnoreCase(safe(b.getSubject())));
        } else {
            Collections.sort(filtered, (a, b) -> safe(a.getDueDate()).compareTo(safe(b.getDueDate())));
        }

        adapter.setTasks(filtered);

        boolean isEmpty = filtered.isEmpty();
        layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private int priorityRank(String priority) {
        if ("HIGH".equalsIgnoreCase(priority)) return 1;
        if ("MEDIUM".equalsIgnoreCase(priority)) return 2;
        if ("LOW".equalsIgnoreCase(priority)) return 3;
        return 4;
    }

    private String safe(String value) {
        return value != null ? value : "";
    }

    private void loadSampleTasks() {
        allTasks.clear();

        Task t1 = new Task();
        t1.setTitle("تسليم مشروع الجافا");
        t1.setSubject("برمجة 2");
        t1.setDueDate("2026-12-20");
        t1.setPriority("HIGH");
        t1.setStatus("PENDING");
        allTasks.add(t1);

        Task t2 = new Task();
        t2.setTitle("تلخيص الفصل الرابع");
        t2.setSubject("قواعد بيانات");
        t2.setDueDate("2026-12-30");
        t2.setPriority("MEDIUM");
        t2.setStatus("IN_PROGRESS");
        allTasks.add(t2);

        Task t3 = new Task();
        t3.setTitle("حل شيت الشبكات");
        t3.setSubject("شبكات");
        t3.setDueDate("2026-12-15");
        t3.setPriority("LOW");
        t3.setStatus("COMPLETED");
        allTasks.add(t3);
    }
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    checkAndNotifyOverdueTasks();
                }
            });

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            int status = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS);
            if (status != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void checkAndNotifyOverdueTasks() {
        int overdueCount = 0;
        for (Task task : allTasks) {
            boolean isCompleted = "COMPLETED".equalsIgnoreCase(task.getStatus());
            if (!isCompleted && task.getDueDate() != null && task.getDueDate().compareTo("2026-12-28") < 0) {
                overdueCount++;
            }
        }
        if (overdueCount > 0) {
            NotificationHelper.showOverdueNotification(
                    this,
                    1001,
                    "مهام متأخرة",
                    "لديك " + overdueCount + " مهمة تجاوزت موعد التسليم"
            );
        }
    }
}