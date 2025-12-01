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
        
        // 2x2 grid layout
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 50, 50)); 
        cardsPanel.setBackground(new Color(52, 84, 139));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // 1. Add Pet Card
        JPanel addPetCard = createCard("Add Pet", "Click to list a new pet for adoption.", Color.WHITE, new Color(52, 84, 139));
        addPetCard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showAddPetDialog();
            }
        });
        cardsPanel.add(addPetCard);
        
        // 2. View My Pets Card
        JPanel viewPetsCard = createCard("View My Pets", "Review pets you have listed.", Color.WHITE, new Color(52, 84, 139));
        viewPetsCard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showMyPets();
            }
        });
        cardsPanel.add(viewPetsCard);

        // 3. View Pending Requests Card
        JPanel viewRequestsCard = createCard("View Adoption Requests", "Check and approve/reject requests.", Color.WHITE, new Color(52, 84, 139));
        viewRequestsCard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showPendingRequests();
            }
        });
        cardsPanel.add(viewRequestsCard);
        
        // 4. Update My Profile Card (NEW FEATURE)
        JPanel updateProfileCard = createCard("Update My Profile", "View and update your personal details.", Color.WHITE, new Color(52, 84, 139));
        updateProfileCard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showUpdateProfile();
            }
        });
        cardsPanel.add(updateProfileCard);
        
        mainPanel.add(cardsPanel, BorderLayout.CENTER);
        add(mainPanel);
        setVisible(true);
    }
    
    private JPanel createCard(String title, String description, Color bgColor, Color fgColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(fgColor, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(fgColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JLabel descLabel = new JLabel("<html><div style='text-align: center;'>" + description + "</div></html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        descLabel.setForeground(fgColor);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(descLabel);
        
        return card;
    }
    
    // MODIFIED METHOD: Now allows updating the profile
    private void showUpdateProfile() {
        JDialog dialog = new JDialog(this, "Update My Profile", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Fields to update
        JTextField nameField = new JTextField(currentUser.getName());
        JTextField phoneField = new JTextField(currentUser.getPhone());
        JTextField emailField = new JTextField(currentUser.getEmail());
        JTextField stateField = new JTextField(currentUser.getState());
        JTextField countryField = new JTextField(currentUser.getCountry());

        panel.add(new JLabel("Username (Cannot be changed): " + currentUser.getUsername()));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        panel.add(createFormField("Full Name", nameField));
        panel.add(createFormField("Phone Number", phoneField));
        panel.add(createFormField("Email", emailField));
        panel.add(createFormField("State", stateField));
        panel.add(createFormField("Country", countryField));
        
        JButton updateButton = new JButton("Update Profile");
        updateButton.addActionListener(e -> {
            currentUser.setName(nameField.getText());
            currentUser.setPhone(phoneField.getText());
            currentUser.setEmail(emailField.getText());
            currentUser.setState(stateField.getText());
            currentUser.setCountry(countryField.getText());
            
            if (DatabaseConnection.updateUser(currentUser)) {
                JOptionPane.showMessageDialog(dialog, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                // Update the dashboard title to reflect name change
                setTitle("Donator Dashboard - " + currentUser.getName());
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update profile.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(updateButton);
        
        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void showAddPetDialog() {
        JDialog dialog = new JDialog(this, "Add New Pet", true);
        dialog.setSize(500, 650);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JTextField nameField = new JTextField();
        String[] species = {"Dog", "Cat", "Rabbit", "Bird", "Other"};
        JComboBox<String> speciesCombo = new JComboBox<>(species);
        JTextField breedField = new JTextField();
        JTextField ageField = new JTextField();
        String[] genders = {"Male", "Female"};
        JComboBox<String> genderCombo = new JComboBox<>(genders);
        String[] status = {"Yes", "No"};
        JComboBox<String> vaccinationCombo = new JComboBox<>(status);
        JTextArea descriptionArea = new JTextArea(3, 20); // Medical Condition field
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);

        panel.add(createFormField("Name", nameField));
        panel.add(createFormField("Species/Type", speciesCombo));
        panel.add(createFormField("Breed", breedField));
        panel.add(createFormField("Age (in years)", ageField));
        panel.add(createFormField("Gender", genderCombo));
        panel.add(createFormField("Vaccination Status", vaccinationCombo));
        panel.add(createFormField("Medical Condition/Description", scrollPane));
        
        JButton addButton = new JButton("Add Pet");
        addButton.addActionListener(e -> {
            try {
                int age = Integer.parseInt(ageField.getText());
                
                Pet newPet = new Pet(
                    nameField.getText(), speciesCombo.getSelectedItem().toString(), 
                    breedField.getText(), age, genderCombo.getSelectedItem().toString(),
                    1.0, descriptionArea.getText(), false, 
                    vaccinationCombo.getSelectedItem().toString(), 
                    currentUser.getUsername(), 
                    "" // IMAGE PATH IS NOW EMPTY STRING
                );
                
                if (DatabaseConnection.addPet(newPet)) {
                    JOptionPane.showMessageDialog(dialog, "Pet added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add pet (database error).", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid number for age.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(addButton);
        
        JScrollPane mainScrollPane = new JScrollPane(panel);
        mainScrollPane.setBorder(BorderFactory.createEmptyBorder());
        dialog.add(mainScrollPane);
        dialog.setVisible(true);
    }
    
    private void showMyPets() {
        JDialog dialog = new JDialog(this, "My Listed Pets", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        
        List<Pet> pets = DatabaseConnection.getPetsByDonator(currentUser.getUsername());
        String[] columnNames = {"ID", "Name", "Type", "Breed", "Age", "Gender", "Vax Status", "Status", "Description"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (Pet pet : pets) {
            model.addRow(new Object[]{
                pet.getPetId(), pet.getName(), pet.getType(), 
                pet.getBreed(), pet.getAge(), pet.getGender(), 
                pet.getVaccinationStatus(), pet.getStatus(), pet.getMedicalCondition()
            });
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void showPendingRequests() {
        JDialog dialog = new JDialog(this, "Pending Adoption Requests", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        List<AdoptionRequest> requests = DatabaseConnection.getAdoptionRequestsByDonator(currentUser.getUsername());
        String[] columnNames = {"Request ID", "Pet Name", "Adopter Name", "Pet Type", "Breed", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (AdoptionRequest req : requests) {
            model.addRow(new Object[]{
                req.getRequestId(), req.getPetName(), req.getAdopterName(), 
                req.getPetType(), req.getPetBreed(), req.getStatus(), req.getRequestDate()
            });
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        
        JButton approveButton = new JButton("Approve Request");
        approveButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int requestId = (Integer) table.getValueAt(selectedRow, 0);
                if (DatabaseConnection.updateAdoptionRequestStatus(requestId, "APPROVED")) {
                    table.setValueAt("APPROVED", selectedRow, 5);
                    JOptionPane.showMessageDialog(dialog, "Request approved! The pet is now adopted.");
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to approve", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a request first");
            }
        });
        
        JButton rejectButton = new JButton("Reject Request");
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