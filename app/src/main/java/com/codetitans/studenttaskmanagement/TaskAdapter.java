package com.codetitans.studenttaskmanagement;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.codetitans.studenttaskmanagement.models.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onTaskClick(Task task);
        void onStatusChanged(Task task, boolean isCompleted);
    }

    private final List<Task> tasks;
    private final OnTaskActionListener listener;

    public TaskAdapter(List<Task> tasks, OnTaskActionListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvDueDate.setText(task.getDueDate() != null ? task.getDueDate() : "");
        holder.tvPriority.setText(task.getPriority() != null ? task.getPriority() : "Medium");

        String priority = task.getPriority() != null ? task.getPriority() : "Medium";
        if ("High".equalsIgnoreCase(priority)) {
            holder.priorityBar.setBackgroundColor(Color.parseColor("#D32F2F"));
        } else if ("Low".equalsIgnoreCase(priority)) {
            holder.priorityBar.setBackgroundColor(Color.parseColor("#388E3C"));
        } else {
            holder.priorityBar.setBackgroundColor(Color.parseColor("#F57C00"));
        }

        holder.cbCompleted.setOnCheckedChangeListener(null);
        boolean completed = "Completed".equalsIgnoreCase(task.getStatus());
        holder.cbCompleted.setChecked(completed);

        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onStatusChanged(task, isChecked);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        View priorityBar;
        CheckBox cbCompleted;
        TextView tvTitle, tvDueDate, tvPriority;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            priorityBar = itemView.findViewById(R.id.priorityBar);
            cbCompleted = itemView.findViewById(R.id.cbCompleted);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvPriority = itemView.findViewById(R.id.tvPriority);
        }
    }
}
