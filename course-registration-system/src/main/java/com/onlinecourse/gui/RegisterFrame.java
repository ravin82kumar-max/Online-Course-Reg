package com.onlinecourse.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import org.json.JSONObject;

public class RegisterFrame extends JFrame {
    private JTextField firstNameField, lastNameField, usernameField, emailField, phoneField;
    private JPasswordField passwordField;
    private ApiClient apiClient;

    public RegisterFrame() {
        this.apiClient = new ApiClient();
        setupUI();
    }

    private void setupUI() {
        setTitle("Course Registration System - Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 550);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        // First Name
        addField(mainPanel, "First Name:", firstNameField = new JTextField());
        mainPanel.add(Box.createVerticalStrut(10));

        // Last Name
        addField(mainPanel, "Last Name:", lastNameField = new JTextField());
        mainPanel.add(Box.createVerticalStrut(10));

        // Username
        addField(mainPanel, "Username:", usernameField = new JTextField());
        mainPanel.add(Box.createVerticalStrut(10));

        // Email
        addField(mainPanel, "Email:", emailField = new JTextField());
        mainPanel.add(Box.createVerticalStrut(10));

        // Password
        JLabel passwordLabel = new JLabel("Password:");
        mainPanel.add(passwordLabel);
        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        mainPanel.add(passwordField);
        mainPanel.add(Box.createVerticalStrut(10));

        // Phone
        addField(mainPanel, "Phone Number:", phoneField = new JTextField());
        mainPanel.add(Box.createVerticalStrut(20));

        // Register Button
        JButton registerButton = new JButton("Register");
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setBackground(new Color(51, 102, 255));
        registerButton.setForeground(Color.WHITE);
        registerButton.addActionListener(e -> handleRegister());
        mainPanel.add(registerButton);
        mainPanel.add(Box.createVerticalStrut(10));

        // Login Link
        JLabel loginLink = new JLabel("<html><u>Already have an account? Login</u></html>");
        loginLink.setFont(new Font("Arial", Font.PLAIN, 12));
        loginLink.setForeground(new Color(51, 102, 255));
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new LoginFrame();
                dispose();
            }
        });
        mainPanel.add(loginLink);

        add(mainPanel);
        setVisible(true);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(jLabel);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(field);
    }

    private void handleRegister() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String phone = phoneField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            JSONObject response = apiClient.register(firstName, lastName, username, email, password, phone);
            if (response.has("data") && response.getJSONObject("data") != null) {
                JOptionPane.showMessageDialog(this, "Registration successful! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                new LoginFrame();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
