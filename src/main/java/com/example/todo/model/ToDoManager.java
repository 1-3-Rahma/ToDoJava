package com.example.todo.model;

import com.example.todo.notification.NotificationManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ToDoManager {
    private final List<ToDoItem> items = new ArrayList<>();

    private ToDoManager() {}

    private static class Holder { private static final ToDoManager INSTANCE = new ToDoManager(); }
    public static ToDoManager getInstance() { return Holder.INSTANCE; }

    public synchronized ToDoItem addItem(String title, String description) {
        ToDoItem it = new ToDoItem(title, description);
        items.add(it);
        NotificationManager.getInstance().notify("Added: " + title);
        return it;
    }

    public synchronized boolean removeItem(String id) {
        Optional<ToDoItem> opt = items.stream().filter(i -> i.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            ToDoItem removed = opt.get();
            items.remove(removed);
            NotificationManager.getInstance().notify("Removed: " + removed.getTitle());
            return true;
        }
        return false;
    }

    public synchronized boolean markComplete(String id) {
        for (ToDoItem i : items) {
            if (i.getId().equals(id) && !i.isCompleted()) {
                i.markComplete();
                NotificationManager.getInstance().notify("Completed: " + i.getTitle());
                return true;
            }
        }
        return false;
    }

    // Read-only copy for UI
    public synchronized List<ToDoItem> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    // Helper for tests / reset in dev (call carefully)
    public synchronized void clearAll() {
        items.clear();
    }
}
