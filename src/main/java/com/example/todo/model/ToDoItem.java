package com.example.todo.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class ToDoItem implements Serializable {
    private final String id;
    private String title;
    private String description;
    private boolean completed;
    private final LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public ToDoItem(String title, String description) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    public void markComplete() {
        if (!completed) {
            completed = true;
            completedAt = LocalDateTime.now();
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s", completed ? "X" : " ", title);
    }
}
