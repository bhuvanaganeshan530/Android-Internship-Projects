package com.example.todoapp;

/** A logged-in user. The password hash never leaves the database layer. */
public class User {
    public final long id;
    public final String name;

    public User(long id, String name) {
        this.id = id;
        this.name = name;
    }
}
