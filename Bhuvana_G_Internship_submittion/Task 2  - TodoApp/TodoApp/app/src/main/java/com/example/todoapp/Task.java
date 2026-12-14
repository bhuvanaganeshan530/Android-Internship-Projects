package com.example.todoapp;

/** One to-do item belonging to a user. */
public class Task {
    public final long id;
    public final String title;
    public final String notes;
    public final boolean completed;
    public final long createdAt;

    public Task(long id, String title, String notes, boolean completed, long createdAt) {
        this.id = id;
        this.title = title;
        this.notes = notes;
        this.completed = completed;
        this.createdAt = createdAt;
    }
}
