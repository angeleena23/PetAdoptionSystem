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
        setSize(500, 350); // Smaller frame for classic look
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE); // Default background
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel titleLabel = new JLabel("PET ADOPTION LOGIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        // Username Field
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);
        
        // Password Field
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);
        
        // Login Button
        JButton loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(52, 84, 139));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(loginButton, gbc);
        
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                authenticateUser();
            }
        });
        
        // Signup Button
        JButton signupButton = new JButton("New User? Register Here");
        signupButton.setBackground(Color.LIGHT_GRAY);
        signupButton.setForeground(Color.BLACK);
        signupButton.setFocusPainted(false);
        gbc.gridy = 4;
        mainPanel.add(signupButton, gbc);
        
        signupButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showSignUpDialog();
            }
        });
        
        add(mainPanel);
        setVisible(true);
    }
    
    private void authenticateUser() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        User user = DatabaseConnection.authenticateUser(username, password);
        
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Login Successful as " + user.getUserType() + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            this.dispose(); 
            
            if ("ADOPTER".equalsIgnoreCase(user.getUserType())) {
                new AdopterDashboard(user);
            } else if ("DONATOR".equalsIgnoreCase(user.getUserType())) {
                new DonatorDashboard(user);
            } else if ("STAFF".equalsIgnoreCase(user.getUserType())) {
                new StaffDashboard(user);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Username or Password", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showSignUpDialog() {
        JDialog signupDialog = new JDialog(this, "User Registration", true);
        signupDialog.setSize(500, 700);
        signupDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Common Fields
        JTextField nameField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField stateField = new JTextField(20);
        JTextField countryField = new JTextField(20);
        
        // User Type
        String[] userTypes = {"ADOPTER", "DONATOR"};
        JComboBox<String> typeCombo = new JComboBox<>(userTypes);
        
        // Username and Password
        JTextField userField = new JTextField(20);
        JPasswordField passField = new JPasswordField(20);
        
        // Preferred Pet Fields (for ADOPTER)
        String[] petTypes = {"Dog", "Cat", "Rabbit", "Other"};
        JComboBox<String> petTypeCombo = new JComboBox<>(petTypes);
        
        // Age Fields (Keeping the new feature: Years/Months)
        JTextField ageValueField = new JTextField("0");
        String[] ageUnits = {"Years", "Months"};
        JComboBox<String> ageUnitCombo = new JComboBox<>(ageUnits);
        
        JPanel agePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        agePanel.setBackground(Color.WHITE);
        ageValueField.setPreferredSize(new Dimension(50, 30));
        ageUnitCombo.setPreferredSize(new Dimension(100, 30));
        agePanel.add(ageValueField);
        agePanel.add(ageUnitCombo);
        
        // Add all fields to the panel
        panel.add(createFormField("Full Name", nameField));
        panel.add(createFormField("Phone Number", phoneField));
        panel.add(createFormField("Email", emailField));
        panel.add(createFormField("State", stateField));
        panel.add(createFormField("Country", countryField));
        
        panel.add(createFormField("Select Account Type", typeCombo));
        panel.add(createFormField("Create Username (e.g., AD001)", userField));
        panel.add(createFormField("Create Password", passField));
        
        // Preferred Pet section
        JPanel preferredPetPanel = new JPanel();
        preferredPetPanel.setLayout(new BoxLayout(preferredPetPanel, BoxLayout.Y_AXIS));
        preferredPetPanel.setBackground(Color.WHITE);
        preferredPetPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel petHeader = new JLabel("Preferred Pet Information (Adopters Only)");
        petHeader.setFont(new Font("Arial", Font.BOLD, 14));
        preferredPetPanel.add(petHeader);
        preferredPetPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        preferredPetPanel.add(createFormField("Preferred Pet Type", petTypeCombo));
        preferredPetPanel.add(createFormField("Preferred Pet Age (Range)", agePanel));
        
        panel.add(preferredPetPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Registration Button
        JButton registerButton = new JButton("REGISTER");
        registerButton.setBackground(new Color(52, 84, 139));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        registerButton.addActionListener(e -> {
            String fullUsername = userField.getText();
            String agePreference = petTypeCombo.getSelectedItem().toString() + " | " + ageValueField.getText() + " " + ageUnitCombo.getSelectedItem().toString();

            User newUser = new User(
                fullUsername, new String(passField.getPassword()), 
                typeCombo.getSelectedItem().toString(), nameField.getText(), 
                phoneField.getText(), emailField.getText(),
                stateField.getText(), countryField.getText(), agePreference
            );
            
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