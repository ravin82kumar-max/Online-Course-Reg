package com.onlinecourse.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class DashboardFrame extends JFrame {
    private ApiClient apiClient;
    private Long userId;
    private String userName;
    private JTabbedPane tabbedPane;

    public DashboardFrame(ApiClient apiClient, Long userId, String userName) {
        this.apiClient = apiClient;
        this.userId = userId;
        this.userName = userName;
        setupUI();
    }

    private void setupUI() {
        setTitle("Course Registration System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Top Panel with Welcome
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(51, 102, 255));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel welcomeLabel = new JLabel("Welcome, " + userName);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        topPanel.add(logoutButton, BorderLayout.EAST);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Available Courses", createCoursePanel());
        tabbedPane.addTab("My Enrollments", createMyEnrollmentsPanel());
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
        setVisible(true);
    }

    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search Panel
        JPanel searchPanel = new JPanel();
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Course ID", "Title", "Category", "Duration", "Instructor", "Enrolled", "Max", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Load courses
        searchButton.addActionListener(e -> {
            try {
                String keyword = searchField.getText().trim();
                JSONObject response = keyword.isEmpty() ? apiClient.getAvailableCourses() : apiClient.searchCourses(keyword);
                loadCoursesIntoTable(model, response);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Load all courses initially
        searchButton.doClick();

        return panel;
    }

    private void loadCoursesIntoTable(DefaultTableModel model, JSONObject response) {
        model.setRowCount(0);
        if (response.has("data")) {
            JSONArray courses = new JSONArray();
            Object dataObj = response.get("data");
            if (dataObj instanceof JSONArray) {
                courses = (JSONArray) dataObj;
            }

            for (int i = 0; i < courses.length(); i++) {
                JSONObject course = courses.getJSONObject(i);
                Object[] row = {
                    course.get("id"),
                    course.get("title"),
                    course.get("category"),
                    course.get("duration") + " hrs",
                    course.get("instructorName"),
                    course.get("enrolledStudents"),
                    course.get("maxStudents"),
                    "Enroll"
                };
                model.addRow(row);
            }
        }
    }

    private JPanel createMyEnrollmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Enrollment ID", "Course Name", "Status", "Progress", "Certificate"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Load enrollments
        loadEnrollments(model);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadEnrollments(model));
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadEnrollments(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            JSONObject response = apiClient.getStudentEnrollments(userId);
            if (response.has("data")) {
                JSONArray enrollments = new JSONArray();
                Object dataObj = response.get("data");
                if (dataObj instanceof JSONArray) {
                    enrollments = (JSONArray) dataObj;
                }

                for (int i = 0; i < enrollments.length(); i++) {
                    JSONObject enrollment = enrollments.getJSONObject(i);
                    Object[] row = {
                        enrollment.get("id"),
                        enrollment.get("courseName"),
                        enrollment.get("status"),
                        enrollment.get("completionPercentage") + "%",
                        enrollment.getBoolean("certificateEarned") ? "Yes" : "No"
                    };
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading enrollments: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


}
