package com.petadoption.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.petadoption.database.DatabaseConnection;
import com.petadoption.models.*;
import java.util.List;

public class AdopterDashboard extends JFrame {
    private User currentUser;
    
    public AdopterDashboard(User user) {
        this.currentUser = user;
        setTitle("Adopter Dashboard - " + user.getName());
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(52, 84, 139));
        
        JLabel titleLabel = new JLabel("ADOPTOR", SwingConstants.CENTER);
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
        cardsPanel.add(createCard("self details", e -> showSelfDetails()), gbc);
        
        gbc.gridx = 1;
        cardsPanel.add(createCard("preffered pet", e -> showPreferredPet()), gbc);
        
        gbc.gridx = 2;
        cardsPanel.add(createCard("search engine", e -> showSearchEngine()), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        cardsPanel.add(createCard("pending requests", e -> showPendingRequests()), gbc);
        
        gbc.gridx = 2;
        cardsPanel.add(createCard("approved requests", e -> showApprovedRequests()), gbc);
        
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
        JComboBox<String> petCombo = new JComboBox<>(new String[]{"Dog", "Cat", "Rabbit", "Love Birds"});
        petCombo.setSelectedItem(currentUser.getPreferredPet());
        
        panel.add(createFormField("Name:", nameField));
        panel.add(createFormField("Phone:", phoneField));
        panel.add(createFormField("Email:", emailField));
        panel.add(createFormField("State:", stateField));
        panel.add(createFormField("Country:", countryField));
        panel.add(createFormField("Preferred Pet:", petCombo));
        
        JButton updateButton = new JButton("Update Details");
        updateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateButton.addActionListener(e -> {
            currentUser.setName(nameField.getText());
            currentUser.setPhone(phoneField.getText());
            currentUser.setEmail(emailField.getText());
            currentUser.setState(stateField.getText());
            currentUser.setCountry(countryField.getText());
            currentUser.setPreferredPet(petCombo.getSelectedItem().toString());
            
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
    
    private void showPreferredPet() {
        JDialog dialog = new JDialog(this, "Preferred Pet Settings", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        JLabel infoLabel = new JLabel("Set your preferences for pet adoption:");
        infoLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(infoLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Dog", "Cat", "Rabbit", "Love Birds"});
        JTextField breedField = new JTextField();
        JSpinner minAgeSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 20, 1));
        JSpinner maxAgeSpinner = new JSpinner(new SpinnerNumberModel(10, 0, 20, 1));
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Any", "Male", "Female"});
        JComboBox<String> trainedCombo = new JComboBox<>(new String[]{"Any", "Trained", "Untrained"});
        
        panel.add(createFormField("Type:", typeCombo));
        panel.add(createFormField("Breed:", breedField));
        panel.add(createFormField("Min Age:", minAgeSpinner));
        panel.add(createFormField("Max Age:", maxAgeSpinner));
        panel.add(createFormField("Gender:", genderCombo));
        panel.add(createFormField("Training:", trainedCombo));
        
        JButton saveButton = new JButton("Save Preferences");
        saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveButton.addActionListener(e -> {
            currentUser.setPreferredPet(typeCombo.getSelectedItem().toString());
            DatabaseConnection.updateUser(currentUser);
            JOptionPane.showMessageDialog(dialog, "Preferences saved!");
            dialog.dispose();
        });
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(saveButton);
        
        JScrollPane scrollPane = new JScrollPane(panel);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void showSearchEngine() {
        JDialog dialog = new JDialog(this, "Search Pets", true);
        dialog.setSize(1200, 600);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        List<Pet> pets = DatabaseConnection.getAllPets();
        String[] columnNames = {"ID", "Name", "Type", "Breed", "Age", "Gender", "Weight", "Medical", "Trained", "Vaccination", "Donator"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (Pet pet : pets) {
            if (pet.getStatus().equals("AVAILABLE")) {
                model.addRow(new Object[]{
                    pet.getPetId(), pet.getName(), pet.getType(), pet.getBreed(),
                    pet.getAge(), pet.getGender(), pet.getWeight(), pet.getMedicalCondition(),
                    pet.isTrained() ? "Yes" : "No", pet.getVaccinationStatus(),
                    pet.getDonatorUsername()
                });
            }
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton adoptButton = new JButton("Request Adoption");
        adoptButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int petId = (Integer) table.getValueAt(selectedRow, 0);
                String donator = (String) table.getValueAt(selectedRow, 10);
                AdoptionRequest request = new AdoptionRequest(currentUser.getUsername(), petId, donator);
                if (DatabaseConnection.createAdoptionRequest(request)) {
                    JOptionPane.showMessageDialog(dialog, "Adoption request sent!");
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to send request", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a pet first");
            }
        });
        buttonPanel.add(adoptButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showPendingRequests() {
        JDialog dialog = new JDialog(this, "My Pending Requests", true);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        List<AdoptionRequest> requests = DatabaseConnection.getAdoptionRequestsByAdopter(currentUser.getUsername());
        String[] columnNames = {"Request ID", "Pet Name", "Pet Type", "Breed", "Donator", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (AdoptionRequest req : requests) {
            if (req.getStatus().equals("PENDING")) {
                model.addRow(new Object[]{
                    req.getRequestId(), req.getPetName(), req.getPetType(),
                    req.getPetBreed(), req.getDonatorUsername(), req.getStatus(), req.getRequestDate()
                });
            }
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton deleteButton = new JButton("Delete Request");
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int requestId = (Integer) table.getValueAt(selectedRow, 0);
                if (DatabaseConnection.deleteAdoptionRequest(requestId)) {
                    model.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(dialog, "Request deleted!");
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to delete request", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a request first");
            }
        });
        buttonPanel.add(deleteButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showApprovedRequests() {
        JDialog dialog = new JDialog(this, "My Approved Requests", true);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(this);
        
        List<AdoptionRequest> requests = DatabaseConnection.getAdoptionRequestsByAdopter(currentUser.getUsername());
        String[] columnNames = {"Request ID", "Pet Name", "Pet Type", "Breed", "Donator", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (AdoptionRequest req : requests) {
            if (req.getStatus().equals("APPROVED")) {
                model.addRow(new Object[]{
                    req.getRequestId(), req.getPetName(), req.getPetType(),
                    req.getPetBreed(), req.getDonatorUsername(), req.getStatus(), req.getRequestDate()
                });
            }
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane);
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
