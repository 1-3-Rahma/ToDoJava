package com.example.todo.notification;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

public class NotificationManager {
    private final List<NotificationListener> listeners = new ArrayList<>();

    private NotificationManager() {}

    // Static inner-class singleton (lazy + thread-safe)
    private static class Holder { private static final NotificationManager INSTANCE = new NotificationManager(); }
    public static NotificationManager getInstance() { return Holder.INSTANCE; }

    public synchronized void addListener(NotificationListener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    public synchronized void removeListener(NotificationListener l) {
        listeners.remove(l);
    }

    public void notify(String message) {
        // Console log for debugging
        System.out.println("[NOTIFICATION] " + message);

        // Notify listeners on the Swing Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            List<NotificationListener> copy;
            synchronized (this) { copy = new ArrayList<>(listeners); }
            for (NotificationListener l : copy) {
                try { l.onNotification(message); }
                catch (Exception ex) { ex.printStackTrace(); }
            }
        });
    }
}
