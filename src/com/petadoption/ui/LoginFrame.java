package com.petadoption.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import com.petadoption.database.DatabaseConnection;
import com.petadoption.models.User;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    public LoginFrame() {
        setTitle("Pet Adoption Centre");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(52, 84, 139));
        
        JPanel loginPanel = new JPanel();
        loginPanel.setBackground(new Color(255, 192, 203));
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBorder(BorderFactory.createEmptyBorder(80, 50, 80, 50));
        loginPanel.setPreferredSize(new Dimension(400, 700));
        
        JLabel titleLabel = new JLabel("PET ADOPTION");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(52, 84, 139));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(titleLabel);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 50)));
        
        usernameField = createStyledTextField("USERNAME");
        passwordField = createStyledPasswordField("PASSWORD");
        
        loginPanel.add(usernameField);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        loginPanel.add(passwordField);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        JButton loginButton = createStyledButton("LOGIN");
        loginButton.addActionListener(e -> handleLogin());
        loginPanel.add(loginButton);
        
        loginPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JLabel signupLabel = new JLabel("New here? Sign up!");
        signupLabel.setForeground(new Color(52, 84, 139));
        signupLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        signupLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        signupLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                openSignUpDialog();
            }
        });
        loginPanel.add(signupLabel);
        
        mainPanel.add(loginPanel, BorderLayout.EAST);
        add(mainPanel);
        setVisible(true);
    }
    
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20);
        field.setMaximumSize(new Dimension(300, 40));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 2),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setText(placeholder);
        field.setForeground(Color.GRAY);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
        return field;
    }
    
    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField(20);
        field.setMaximumSize(new Dimension(300, 40));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 2),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setForeground(Color.GRAY);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (new String(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                    field.setEchoChar('*');
                }
            }
            public void focusLost(FocusEvent e) {
                if (new String(field.getPassword()).isEmpty()) {
                    field.setEchoChar((char) 0);
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
        return field;
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(300, 40));
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(52, 84, 139));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }
    
    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (username.equals("USERNAME") || password.equals("PASSWORD") || 
            username.trim().isEmpty() || password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        User user = DatabaseConnection.authenticateUser(username, password);
        if (user != null) {
            dispose();
            switch (user.getUserType()) {
                case "STAFF":
                    new StaffDashboard(user);
                    break;
                case "ADOPTER":
                    new AdopterDashboard(user);
                    break;
                case "DONATOR":
                    new DonatorDashboard(user);
                    break;
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openSignUpDialog() {
        JDialog signupDialog = new JDialog(this, "Sign Up", true);
        signupDialog.setSize(500, 650);
        signupDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Create New Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField stateField = new JTextField();
        JTextField countryField = new JTextField();
        JComboBox<String> petCombo = new JComboBox<>(new String[]{"Dog", "Cat", "Rabbit", "Love Birds"});
        JTextField usernameSignupField = new JTextField();
        JPasswordField passwordSignupField = new JPasswordField();
        JComboBox<String> userTypeCombo = new JComboBox<>(new String[]{"Adopter", "Donator"});
        
        panel.add(createFormField("Name:", nameField));
        panel.add(createFormField("Phone:", phoneField));
        panel.add(createFormField("Email:", emailField));
        panel.add(createFormField("State:", stateField));
        panel.add(createFormField("Country:", countryField));
        panel.add(createFormField("Preferred Pet:", petCombo));
        panel.add(createFormField("User Type:", userTypeCombo));
        panel.add(createFormField("Username:", usernameSignupField));
        panel.add(createFormField("Password:", passwordSignupField));
        
        JButton registerButton = new JButton("Register");
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.setBackground(new Color(52, 84, 139));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.addActionListener(e -> {
            String userType = userTypeCombo.getSelectedItem().toString().toUpperCase();
            String prefix = userType.equals("ADOPTER") ? "AD" : "DO";
            String fullUsername = prefix + usernameSignupField.getText();
            
            if (usernameSignupField.getText().length() != 3 || !usernameSignupField.getText().matches("\\d{3}")) {
                JOptionPane.showMessageDialog(signupDialog, 
                    "Username must be exactly 3 digits (e.g., 001, 123)", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            User newUser = new User(fullUsername, new String(passwordSignupField.getPassword()),
                userType, nameField.getText(), phoneField.getText(), emailField.getText(),
                stateField.getText(), countryField.getText(), petCombo.getSelectedItem().toString());
            
            if (DatabaseConnection.registerUser(newUser)) {
                JOptionPane.showMessageDialog(signupDialog, 
                    "Registration successful! Your username is: " + fullUsername);
                signupDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(signupDialog, 
                    "Registration failed. Username might already exist.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(registerButton);
        
        JScrollPane scrollPane = new JScrollPane(panel);
        signupDialog.add(scrollPane);
        signupDialog.setVisible(true);
    }
    
    private JPanel createFormField(String label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(jLabel);
        
        field.setMaximumSize(new Dimension(400, 30));
        panel.add(field);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        return panel;
    }
}
