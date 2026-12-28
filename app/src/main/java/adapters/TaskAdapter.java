package com.codetitans.studenttaskmanagement.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.codetitans.studenttaskmanagement.R;
import com.codetitans.studenttaskmanagement.models.Task;
import com.google.android.material.card.MaterialCardView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<Task> tasks = new ArrayList<>();

    public void setTasks(List<Task> newTasks) {
        tasks.clear();
        if (newTasks != null) {
            tasks.addAll(newTasks);
        }
        notifyDataSetChanged();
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

        String title = task.getTitle() != null ? task.getTitle() : "مهمة بدون عنوان";
        String subject = (task.getSubject() != null && !task.getSubject().trim().isEmpty())
                ? "المادة: " + task.getSubject().trim()
                : "المادة: غير محددة";
        String priority = task.getPriority() != null ? task.getPriority() : "-";
        String status = task.getStatus() != null ? task.getStatus() : "-";
        String dueDate = task.getDueDate() != null ? task.getDueDate() : "-";

        holder.tvTaskTitle.setText(title);
        holder.tvTaskSubject.setText(subject);
        holder.tvTaskMeta.setText(status + " • أولوية: " + priority + " • " + dueDate);

        boolean isCompleted = "COMPLETED".equalsIgnoreCase(status) || "مكتملة".equals(status);
        boolean isOverdue = !isCompleted && isDateInPast(task.getDueDate());

        if (isOverdue) {
            holder.cardTask.setStrokeColor(Color.parseColor("#D32F2F"));
            holder.cardTask.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
            holder.tvOverdueBadge.setVisibility(View.VISIBLE);
        } else {
            holder.cardTask.setStrokeColor(Color.parseColor("#E0E0E0"));
            holder.cardTask.setCardBackgroundColor(Color.WHITE);
            holder.tvOverdueBadge.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    private boolean isDateInPast(String dueDateStr) {
        if (dueDateStr == null || dueDateStr.trim().isEmpty()) {
            return false;
        }
        String[] patterns = {"yyyy-MM-dd", "yyyy-MM-dd HH:mm", "dd/MM/yyyy"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
                sdf.setLenient(false);
                Date parsed = sdf.parse(dueDateStr.trim());
                if (parsed != null) {
                    return parsed.before(new Date());
                }
            } catch (ParseException ignored) {
            }
        }
        return false;
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardTask;
        TextView tvTaskTitle, tvTaskSubject, tvTaskMeta, tvOverdueBadge;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTask = itemView.findViewById(R.id.cardTask);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvTaskSubject = itemView.findViewById(R.id.tvTaskSubject);
            tvTaskMeta = itemView.findViewById(R.id.tvTaskMeta);
            tvOverdueBadge = itemView.findViewById(R.id.tvOverdueBadge);
        }
    }
}


