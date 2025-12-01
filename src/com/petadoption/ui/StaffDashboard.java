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
        
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 50, 50)); 
        cardsPanel.setBackground(new Color(52, 84, 139));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // 1. Add Pet Card
        JPanel addPetCard = createCard("Add Pet", "List a new pet for adoption.", Color.WHITE, new Color(52, 84, 139));
        addPetCard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showAddPetDialog();
            }
        });
        cardsPanel.add(addPetCard);
        
        // 2. View All Pets Card
        JPanel viewPetsCard = createCard("View All Pets", "See all pets in the system.", Color.WHITE, new Color(52, 84, 139));
        viewPetsCard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showViewAllPets();
            }
        });
        cardsPanel.add(viewPetsCard);

        // 3. View Adoption Requests Card
        JPanel viewRequestsCard = createCard("View All Adoption Requests", "Check all pending requests.", Color.WHITE, new Color(52, 84, 139));
        viewRequestsCard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showViewAllRequests();
            }
        });
        cardsPanel.add(viewRequestsCard);
        
        // 4. View All Users Card
        JPanel viewUsersCard = createCard("View All Users", "Manage all system user profiles.", Color.WHITE, new Color(52, 84, 139));
        viewUsersCard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showViewAllUsers();
            }
        });
        cardsPanel.add(viewUsersCard);
        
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
        JTextField donatorField = new JTextField(); // Staff needs to manually enter donator ID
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
        panel.add(createFormField("Donator ID (e.g., DN001)", donatorField));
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
                    donatorField.getText(), 
                    "" // IMAGE PATH IS NOW EMPTY STRING
                );
                
                if (DatabaseConnection.addPet(newPet)) {
                    JOptionPane.showMessageDialog(dialog, "Pet added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add pet (database error or invalid Donator ID).", "Error", JOptionPane.ERROR_MESSAGE);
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
    
    // MODIFIED: Added Delete User functionality
    private void showViewAllUsers() {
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

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Delete User Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton deleteButton = new JButton("Delete Selected User");
        
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String usernameToDelete = (String) table.getValueAt(selectedRow, 0);
                
                int confirm = JOptionPane.showConfirmDialog(dialog, 
                    "Are you sure you want to delete user " + usernameToDelete + "?\nThis action cannot be undone.", 
                    "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (DatabaseConnection.deleteUser(usernameToDelete)) {
                        model.removeRow(selectedRow);
                        JOptionPane.showMessageDialog(dialog, "User " + usernameToDelete + " deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Failed to delete user. They might have pets or pending requests.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a user to delete.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        buttonPanel.add(deleteButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showViewAllPets() {
        JDialog dialog = new JDialog(this, "All Pets in System", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        
        List<Pet> pets = DatabaseConnection.getAllPets();
        String[] columnNames = {"ID", "Name", "Type", "Breed", "Age", "Gender", "Vax Status", "Donator ID", "Status", "Description"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (Pet pet : pets) {
            model.addRow(new Object[]{
                pet.getPetId(), pet.getName(), pet.getType(), 
                pet.getBreed(), pet.getAge(), pet.getGender(), 
                pet.getVaccinationStatus(), pet.getDonatorUsername(), pet.getStatus(), pet.getMedicalCondition()
            });
        }
        
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void showViewAllRequests() {
        JDialog dialog = new JDialog(this, "All Adoption Requests", true);
        dialog.setSize(1200, 600);
        dialog.setLocationRelativeTo(this);
        
        List<AdoptionRequest> requests = DatabaseConnection.getAllAdoptionRequests();
        String[] columnNames = {"Request ID", "Pet ID", "Pet Name", "Adopter", "Donator", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (AdoptionRequest req : requests) {
            model.addRow(new Object[]{
                req.getRequestId(), req.getPetId(), req.getPetName(), 
                req.getAdopterUsername(), req.getDonatorUsername(), req.getStatus(), req.getRequestDate()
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