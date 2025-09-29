package com.petadoption.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import com.petadoption.database.DatabaseConnection;
import com.petadoption.models.*;
import java.util.List;

public class StaffDashboard extends JFrame {
    private User currentUser;
    
    public StaffDashboard(User user) {
        this.currentUser = user;
        setTitle("Staff Dashboard - " + user.getName());
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(52, 84, 139));
        
        JLabel titleLabel = new JLabel("STAFF", SwingConstants.CENTER);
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
        cardsPanel.add(createCard("pet profiles", e -> showPetProfiles()), gbc);
        
        gbc.gridx = 1;
        cardsPanel.add(createCard("pending requests", e -> showPendingRequests()), gbc);
        
        gbc.gridx = 2;
        cardsPanel.add(createCard("add new pet profiles", e -> showAddPetDialog()), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        cardsPanel.add(createCard("all user profiles", e -> showAllUsers()), gbc);
        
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
    
    private void showPetProfiles() {
        JDialog dialog = new JDialog(this, "All Pet Profiles", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        
        List<Pet> pets = DatabaseConnection.getAllPets();
        String[] columnNames = {"ID", "Name", "Type", "Breed", "Age", "Gender", "Weight", "Medical Condition", "Trained", "Vaccination", "Donator", "Status"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (Pet pet : pets) {
            model.addRow(new Object[]{
                pet.getPetId(), pet.getName(), pet.getType(), pet.getBreed(),
                pet.getAge(), pet.getGender(), pet.getWeight(), pet.getMedicalCondition(),
                pet.isTrained() ? "Yes" : "No", pet.getVaccinationStatus(),
                pet.getDonatorUsername(), pet.getStatus()
            });
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void showPendingRequests() {
        JDialog dialog = new JDialog(this, "All Pending Requests", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        
        List<AdoptionRequest> requests = DatabaseConnection.getAllAdoptionRequests();
        String[] columnNames = {"Request ID", "Adopter", "Adopter Username", "Pet Name", "Pet Type", "Donator", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (AdoptionRequest req : requests) {
            model.addRow(new Object[]{
                req.getRequestId(), req.getAdopterName(), req.getAdopterUsername(),
                req.getPetName(), req.getPetType(), req.getDonatorUsername(),
                req.getStatus(), req.getRequestDate()
            });
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void showAddPetDialog() {
        JDialog dialog = new JDialog(this, "Add New Pet", true);
        dialog.setSize(500, 700);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        JTextField nameField = new JTextField();
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Dog", "Cat", "Rabbit", "Love Birds"});
        JTextField breedField = new JTextField();
        JSpinner ageSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 20, 1));
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female"});
        JTextField weightField = new JTextField();
        JTextField medicalField = new JTextField();
        JCheckBox trainedCheck = new JCheckBox("Trained");
        JTextField vaccinationField = new JTextField();
        JTextField donatorField = new JTextField();
        JTextField imageField = new JTextField();
        
        panel.add(createFormField("Name:", nameField));
        panel.add(createFormField("Type:", typeCombo));
        panel.add(createFormField("Breed:", breedField));
        panel.add(createFormField("Age:", ageSpinner));
        panel.add(createFormField("Gender:", genderCombo));
        panel.add(createFormField("Weight (kg):", weightField));
        panel.add(createFormField("Medical Condition:", medicalField));
        panel.add(trainedCheck);
        panel.add(createFormField("Vaccination Status:", vaccinationField));
        panel.add(createFormField("Donator Username:", donatorField));
        panel.add(createFormField("Image Path:", imageField));
        
        JButton addButton = new JButton("Add Pet");
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButton.addActionListener(e -> {
            Pet pet = new Pet(nameField.getText(), typeCombo.getSelectedItem().toString(),
                breedField.getText(), (Integer)ageSpinner.getValue(),
                genderCombo.getSelectedItem().toString(), Double.parseDouble(weightField.getText()),
                medicalField.getText(), trainedCheck.isSelected(), vaccinationField.getText(),
                donatorField.getText(), imageField.getText());
            
            if (DatabaseConnection.addPet(pet)) {
                JOptionPane.showMessageDialog(dialog, "Pet added successfully!");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to add pet", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(addButton);
        
        JScrollPane scrollPane = new JScrollPane(panel);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void showAllUsers() {
        JDialog dialog = new JDialog(this, "All User Profiles", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        
        List<User> users = DatabaseConnection.getAllUsers();
        String[] columnNames = {"Username", "Type", "Name", "Phone", "Email", "State", "Country", "Preferred Pet"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (User user : users) {
            model.addRow(new Object[]{
                user.getUsername(), user.getUserType(), user.getName(),
                user.getPhone(), user.getEmail(), user.getState(),
                user.getCountry(), user.getPreferredPet()
            });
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
