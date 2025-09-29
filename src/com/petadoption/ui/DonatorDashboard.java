package com.petadoption.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.petadoption.database.DatabaseConnection;
import com.petadoption.models.*;
import java.util.List;

public class DonatorDashboard extends JFrame {
    private User currentUser;
    
    public DonatorDashboard(User user) {
        this.currentUser = user;
        setTitle("Donator Dashboard - " + user.getName());
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(52, 84, 139));
        
        JLabel titleLabel = new JLabel("DONATOR", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(52, 84, 139));
        titleLabel.setBackground(Color.WHITE);
        titleLabel.setOpaque(true);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel cardsPanel = new JPanel(new GridBagLayout());
        cardsPanel.setBackground(new Color(52, 84, 139));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        cardsPanel.add(createCard("set details", e -> showSelfDetails()), gbc);
        
        gbc.gridx = 1;
        cardsPanel.add(createCard("about pet", e -> showAddPetDialog()), gbc);
        
        gbc.gridx = 2;
        cardsPanel.add(createCard("pending requests", e -> showPendingRequests()), gbc);
        
        mainPanel.add(cardsPanel, BorderLayout.CENTER);
        add(mainPanel);
        setVisible(true);
    }
    
    private JPanel createCard(String text, java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(255, 192, 203));
        card.setPreferredSize(new Dimension(250, 200));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        label.setForeground(new Color(52, 84, 139));
        
        card.add(label, BorderLayout.SOUTH);
        
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                action.actionPerformed(null);
            }
        });
        
        return card;
    }
    
    private void showSelfDetails() {
        JDialog dialog = new JDialog(this, "My Details", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        JTextField nameField = new JTextField(currentUser.getName());
        JTextField phoneField = new JTextField(currentUser.getPhone());
        JTextField emailField = new JTextField(currentUser.getEmail());
        JTextField stateField = new JTextField(currentUser.getState());
        JTextField countryField = new JTextField(currentUser.getCountry());
        
        panel.add(createFormField("Name:", nameField));
        panel.add(createFormField("Phone:", phoneField));
        panel.add(createFormField("Email:", emailField));
        panel.add(createFormField("State:", stateField));
        panel.add(createFormField("Country:", countryField));
        
        JButton updateButton = new JButton("Update Details");
        updateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateButton.addActionListener(e -> {
            currentUser.setName(nameField.getText());
            currentUser.setPhone(phoneField.getText());
            currentUser.setEmail(emailField.getText());
            currentUser.setState(stateField.getText());
            currentUser.setCountry(countryField.getText());
            
            if (DatabaseConnection.updateUser(currentUser)) {
                JOptionPane.showMessageDialog(dialog, "Details updated successfully!");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update details", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(updateButton);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showAddPetDialog() {
        JDialog dialog = new JDialog(this, "Donate a Pet", true);
        dialog.setSize(500, 700);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        JLabel titleLabel = new JLabel("Add Pet for Donation");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JTextField nameField = new JTextField();
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Dog", "Cat", "Rabbit", "Love Birds"});
        JTextField breedField = new JTextField();
        JSpinner ageSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 20, 1));
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female"});
        JTextField weightField = new JTextField();
        JTextField medicalField = new JTextField();
        JCheckBox trainedCheck = new JCheckBox("Trained");
        JTextField vaccinationField = new JTextField();
        JTextField imageField = new JTextField();
        
        panel.add(createFormField("Pet Name:", nameField));
        panel.add(createFormField("Type:", typeCombo));
        panel.add(createFormField("Breed:", breedField));
        panel.add(createFormField("Age:", ageSpinner));
        panel.add(createFormField("Gender:", genderCombo));
        panel.add(createFormField("Weight (kg):", weightField));
        panel.add(createFormField("Medical Condition:", medicalField));
        panel.add(trainedCheck);
        panel.add(createFormField("Vaccination Status:", vaccinationField));
        panel.add(createFormField("Image Path (optional):", imageField));
        
        JButton donateButton = new JButton("Donate Pet");
        donateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        donateButton.setBackground(new Color(52, 84, 139));
        donateButton.setForeground(Color.WHITE);
        donateButton.setFont(new Font("Arial", Font.BOLD, 14));
        donateButton.addActionListener(e -> {
            Pet pet = new Pet(nameField.getText(), typeCombo.getSelectedItem().toString(),
                breedField.getText(), (Integer)ageSpinner.getValue(),
                genderCombo.getSelectedItem().toString(), Double.parseDouble(weightField.getText()),
                medicalField.getText(), trainedCheck.isSelected(), vaccinationField.getText(),
                currentUser.getUsername(), imageField.getText());
            
            if (DatabaseConnection.addPet(pet)) {
                JOptionPane.showMessageDialog(dialog, "Pet donated successfully! Thank you!");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to donate pet", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(donateButton);
        
        JScrollPane scrollPane = new JScrollPane(panel);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void showPendingRequests() {
        JDialog dialog = new JDialog(this, "Adoption Requests for My Pets", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        List<AdoptionRequest> requests = DatabaseConnection.getAdoptionRequestsByDonator(currentUser.getUsername());
        String[] columnNames = {"Request ID", "Adopter", "Adopter Username", "Pet Name", "Pet Type", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (AdoptionRequest req : requests) {
            model.addRow(new Object[]{
                req.getRequestId(), req.getAdopterName(), req.getAdopterUsername(),
                req.getPetName(), req.getPetType(), req.getStatus(), req.getRequestDate()
            });
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton approveButton = new JButton("Approve");
        approveButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int requestId = (Integer) table.getValueAt(selectedRow, 0);
                if (DatabaseConnection.updateAdoptionRequestStatus(requestId, "APPROVED")) {
                    table.setValueAt("APPROVED", selectedRow, 5);
                    JOptionPane.showMessageDialog(dialog, "Request approved!");
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to approve", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a request first");
            }
        });
        
        JButton rejectButton = new JButton("Reject");
        rejectButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int requestId = (Integer) table.getValueAt(selectedRow, 0);
                if (DatabaseConnection.updateAdoptionRequestStatus(requestId, "REJECTED")) {
                    table.setValueAt("REJECTED", selectedRow, 5);
                    JOptionPane.showMessageDialog(dialog, "Request rejected!");
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to reject", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a request first");
            }
        });
        
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private JPanel createFormField(String label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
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
