package com.example.to_dolist;

public class Task {
    String title, date, priority;
    boolean completed;

    public Task(String title, String date, String priority) {
        this.title = title;
        this.date = date;
        this.priority = priority;
        this.completed = false;
    }
}