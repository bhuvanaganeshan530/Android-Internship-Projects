package com.example.todoapp;

import android.graphics.Paint;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Shows tasks in a RecyclerView; completed tasks get a strikethrough and faded text. */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface Listener {
        void onCompletedChanged(Task task, boolean completed);

        void onDeleteClicked(Task task);
    }

    private final List<Task> tasks = new ArrayList<>();
    private final Listener listener;

    public TaskAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setTasks(List<Task> newTasks) {
        tasks.clear();
        tasks.addAll(newTasks);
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
        final Task task = tasks.get(position);

        holder.title.setText(task.title);

        if (TextUtils.isEmpty(task.notes)) {
            holder.notes.setVisibility(View.GONE);
        } else {
            holder.notes.setVisibility(View.VISIBLE);
            holder.notes.setText(task.notes);
        }

        // Detach the listener before setChecked, otherwise recycling a row would fire it
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.completed);
        applyCompletedStyle(holder, task.completed);

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) ->
                listener.onCompletedChanged(task, isChecked));
        holder.delete.setOnClickListener(v -> listener.onDeleteClicked(task));
    }

    private void applyCompletedStyle(TaskViewHolder holder, boolean completed) {
        if (completed) {
            holder.title.setPaintFlags(holder.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.title.setAlpha(0.5f);
            holder.notes.setAlpha(0.5f);
        } else {
            holder.title.setPaintFlags(holder.title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.title.setAlpha(1f);
            holder.notes.setAlpha(1f);
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        final CheckBox checkBox;
        final TextView title;
        final TextView notes;
        final ImageButton delete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkTask);
            title = itemView.findViewById(R.id.textTaskTitle);
            notes = itemView.findViewById(R.id.textTaskNotes);
            delete = itemView.findViewById(R.id.buttonDeleteTask);
        }
    }
}
