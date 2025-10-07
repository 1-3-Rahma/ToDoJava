package com.example.todo.ui;

import com.example.todo.model.ToDoItem;
import com.example.todo.model.ToDoManager;
import com.example.todo.notification.NotificationListener;
import com.example.todo.notification.NotificationManager;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements NotificationListener {
    private final DefaultListModel<ToDoItem> todoListModel = new DefaultListModel<>();
    private final JList<ToDoItem> todoJList = new JList<>(todoListModel);

    private final DefaultListModel<String> notifModel = new DefaultListModel<>();
    private final JList<String> notifJList = new JList<>(notifModel);

    public MainFrame() {
        super("ToDo Manager with Notifications");
        initComponents();
        NotificationManager.getInstance().addListener(this);
        loadData();
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(700, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        // Top: add panel
        JPanel addPanel = new JPanel(new BorderLayout(5,5));
        JTextField txtTitle = new JTextField();
        JButton btnAdd = new JButton("Add");
        addPanel.add(txtTitle, BorderLayout.CENTER);
        addPanel.add(btnAdd, BorderLayout.EAST);

        // Center: todo list and actions
        todoJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane todoScroll = new JScrollPane(todoJList);
        todoScroll.setBorder(BorderFactory.createTitledBorder("To-Do Items"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnComplete = new JButton("Complete");
        JButton btnDelete = new JButton("Delete");
        actions.add(btnComplete);
        actions.add(btnDelete);

        JPanel leftPanel = new JPanel(new BorderLayout(5,5));
        leftPanel.add(todoScroll, BorderLayout.CENTER);
        leftPanel.add(actions, BorderLayout.SOUTH);

        // Right: notifications
        notifJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane notifScroll = new JScrollPane(notifJList);
        notifScroll.setBorder(BorderFactory.createTitledBorder("Notifications"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, notifScroll);
        split.setDividerLocation(420);

        add(addPanel, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        // Action listeners
        btnAdd.addActionListener(e -> {
            String title = txtTitle.getText().trim();
            if (!title.isEmpty()) {
                ToDoItem it = ToDoManager.getInstance().addItem(title, "");
                todoListModel.addElement(it);
                txtTitle.setText("");
            }
        });

        btnDelete.addActionListener(e -> {
            ToDoItem sel = todoJList.getSelectedValue();
            if (sel != null) {
                boolean ok = ToDoManager.getInstance().removeItem(sel.getId());
                if (ok) todoListModel.removeElement(sel);
            }
        });

        btnComplete.addActionListener(e -> {
            ToDoItem sel = todoJList.getSelectedValue();
            if (sel != null) {
                boolean ok = ToDoManager.getInstance().markComplete(sel.getId());
                if (ok) todoJList.repaint();
            }
        });

        // double-click to view details (optional)
        todoJList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    ToDoItem sel = todoJList.getSelectedValue();
                    if (sel != null) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Title: " + sel.getTitle() + "\nCreated: " + sel.getCreatedAt()
                                        + "\nCompleted: " + sel.isCompleted(),
                                "Item details",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });
    }

    private void loadData() {
        todoListModel.clear();
        for (ToDoItem it : ToDoManager.getInstance().getAll()) todoListModel.addElement(it);
    }

    @Override
    public void onNotification(String message) {
        // add to top of notification list
        notifModel.add(0, message);
        // small popup (comment out if too noisy)
        JOptionPane.showMessageDialog(this, message, "Notification", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame f = new MainFrame();
            f.setVisible(true);
        });
    }
}
