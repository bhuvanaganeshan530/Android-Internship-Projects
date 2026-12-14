package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** The task list for the logged-in user. */
public class MainActivity extends AppCompatActivity implements TaskAdapter.Listener {

    private DatabaseHelper db;
    private SessionManager session;
    private TaskAdapter adapter;
    private RecyclerView recyclerTasks;
    private View emptyState;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            goToLogin();
            return;
        }
        userId = session.getUserId();
        db = new DatabaseHelper(this);

        setContentView(R.layout.activity_main);

        TextView textGreeting = findViewById(R.id.textGreeting);
        textGreeting.setText(getString(R.string.greeting, session.getUserName()));

        recyclerTasks = findViewById(R.id.recyclerTasks);
        emptyState = findViewById(R.id.textEmpty);
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this);
        recyclerTasks.setAdapter(adapter);

        Button buttonAdd = findViewById(R.id.buttonAddTask);
        Button buttonLogout = findViewById(R.id.buttonLogout);
        buttonAdd.setOnClickListener(v -> showAddTaskDialog());
        buttonLogout.setOnClickListener(v -> logout());

        refreshTasks();
    }

    /** Reloads this user's tasks and toggles the empty-state message. */
    private void refreshTasks() {
        List<Task> tasks = db.getTasks(userId);
        adapter.setTasks(tasks);

        boolean empty = tasks.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerTasks.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    // ------------------------------------------------------------- add task

    private void showAddTaskDialog() {
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        final EditText editTitle = form.findViewById(R.id.editTaskTitle);
        final EditText editNotes = form.findViewById(R.id.editTaskNotes);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_add_title)
                .setView(form)
                .setPositiveButton(R.string.button_save, null) // set below so we can keep it open
                .setNegativeButton(R.string.button_cancel, null)
                .create();

        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String title = editTitle.getText().toString().trim();
                    if (title.isEmpty()) {
                        editTitle.setError(getString(R.string.error_task_title_required));
                        return; // keep the dialog open
                    }
                    db.addTask(userId, title, editNotes.getText().toString());
                    refreshTasks();
                    dialog.dismiss();
                }));

        dialog.show();
    }

    // ------------------------------------------------- TaskAdapter.Listener

    @Override
    public void onCompletedChanged(Task task, boolean completed) {
        db.setTaskCompleted(userId, task.id, completed);
        // Post so the list is rebuilt after the checkbox callback has finished
        recyclerTasks.post(this::refreshTasks);
    }

    @Override
    public void onDeleteClicked(final Task task) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, task.title))
                .setPositiveButton(R.string.button_delete, (d, which) -> {
                    db.deleteTask(userId, task.id);
                    refreshTasks();
                    Toast.makeText(this, R.string.message_task_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.button_cancel, null)
                .show();
    }

    // --------------------------------------------------------------- logout

    private void logout() {
        session.logout();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        // Clear the back stack so Back can't return to someone's task list after logout
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}
