package com.petadoption.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.petadoption.models.*;

public class DatabaseConnection {
    private static final String DB_URL = System.getenv("DATABASE_URL");
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
    
    public static User authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE user_id = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUsername(rs.getString("user_id")); 
                user.setPassword(rs.getString("password"));
                user.setUserType(rs.getString("user_type"));
                user.setName(rs.getString("name"));
                user.setPhone(rs.getString("phone"));
                user.setEmail(rs.getString("email"));
                user.setState(rs.getString("state"));
                user.setCountry(rs.getString("country"));
                user.setPreferredPet(rs.getString("preferred_pet"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static boolean registerUser(User user) {
        String sql = "INSERT INTO users (user_id, password, user_type, name, phone, email, state, country, preferred_pet) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getUserType());
            stmt.setString(4, user.getName());
            stmt.setString(5, user.getPhone());
            stmt.setString(6, user.getEmail());
            stmt.setString(7, user.getState());
            stmt.setString(8, user.getCountry());
            stmt.setString(9, user.getPreferredPet());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // USED FOR DONATOR PROFILE UPDATE
    public static boolean updateUser(User user) {
        String sql = "UPDATE users SET name = ?, phone = ?, email = ?, state = ?, country = ?, preferred_pet = ? WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getPhone());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getState());
            stmt.setString(5, user.getCountry());
            stmt.setString(6, user.getPreferredPet());
            stmt.setString(7, user.getUsername());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // NEW METHOD FOR STAFF
    public static boolean deleteUser(String username) {
        // Only allow deletion of ADOPTER or DONATOR accounts
        String sql = "DELETE FROM users WHERE user_id = ? AND user_type != 'STAFF'"; 
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            // Check for foreign key constraints (e.g., Donator has listed pets)
            if (e.getMessage().contains("foreign key constraint")) {
                // If a user (like a Donator) has related records, we can't delete them easily.
                // In a real app, you would archive them, but for this project, we notify.
                System.err.println("Cannot delete user due to existing related records (pets or requests).");
                return false;
            }
            e.printStackTrace();
        }
        return false;
    }
    
    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE user_type != 'STAFF' ORDER BY user_id"; 
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User user = new User();
                user.setUsername(rs.getString("user_id")); 
                user.setUserType(rs.getString("user_type"));
                user.setName(rs.getString("name"));
                user.setPhone(rs.getString("phone"));
                user.setEmail(rs.getString("email"));
                user.setState(rs.getString("state"));
                user.setCountry(rs.getString("country"));
                user.setPreferredPet(rs.getString("preferred_pet"));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }
    
    public static boolean addPet(Pet pet) {
        String sql = "INSERT INTO pets (name, species, breed, age, gender, vaccination_status, donator_id, image_path, status, size, color, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pet.getName());
            stmt.setString(2, pet.getType()); 
            stmt.setString(3, pet.getBreed());
            stmt.setInt(4, pet.getAge());
            stmt.setString(5, pet.getGender());
            stmt.setString(6, pet.getVaccinationStatus());
            stmt.setString(7, pet.getDonatorUsername());
            stmt.setString(8, ""); // Set image_path to empty string
            stmt.setString(9, "AVAILABLE"); // Set default status
            stmt.setString(10, "UNKNOWN"); // Set default size
            stmt.setString(11, "UNKNOWN"); // Set default color
            stmt.setString(12, pet.getMedicalCondition());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public static List<Pet> getAllPets() {
        List<Pet> pets = new ArrayList<>();
        String sql = "SELECT * FROM pets ORDER BY pet_id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Pet pet = createPetFromResultSet(rs);
                pets.add(pet);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pets;
    }
    
    public static List<Pet> getPetsByDonator(String donatorUsername) {
        List<Pet> pets = new ArrayList<>();
        String sql = "SELECT * FROM pets WHERE donator_id = ? ORDER BY pet_id"; 
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, donatorUsername);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Pet pet = createPetFromResultSet(rs);
                pets.add(pet);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pets;
    }
    
    public static boolean createAdoptionRequest(AdoptionRequest request) {
        String sql = "INSERT INTO adoption_requests (adopter_id, pet_id, status) VALUES (?, ?, ?)"; 
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, request.getAdopterUsername());
            stmt.setInt(2, request.getPetId());
            stmt.setString(3, request.getStatus());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public static List<AdoptionRequest> getAdoptionRequestsByAdopter(String adopterUsername) {
        List<AdoptionRequest> requests = new ArrayList<>();
        String sql = "SELECT ar.*, p.name as pet_name, p.species as pet_type, p.breed as pet_breed, p.donator_id " +
                     "FROM adoption_requests ar " +
                     "JOIN pets p ON ar.pet_id = p.pet_id " +
                     "WHERE ar.adopter_id = ? ORDER BY ar.request_date DESC"; 
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, adopterUsername);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                AdoptionRequest request = createRequestFromResultSet(rs);
                requests.add(request);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }
    
    public static List<AdoptionRequest> getAdoptionRequestsByDonator(String donatorUsername) {
        List<AdoptionRequest> requests = new ArrayList<>();
        String sql = "SELECT ar.*, p.name as pet_name, p.species as pet_type, p.breed as pet_breed, u.name as adopter_name, p.donator_id " +
                     "FROM adoption_requests ar " +
                     "JOIN pets p ON ar.pet_id = p.pet_id " +
                     "JOIN users u ON ar.adopter_id = u.user_id " + 
                     "WHERE p.donator_id = ? ORDER BY ar.request_date DESC"; 
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, donatorUsername);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                AdoptionRequest request = createRequestFromResultSet(rs);
                request.setAdopterName(rs.getString("adopter_name"));
                requests.add(request);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }
    
    public static List<AdoptionRequest> getAllAdoptionRequests() {
        List<AdoptionRequest> requests = new ArrayList<>();
        String sql = "SELECT ar.*, p.name as pet_name, p.species as pet_type, p.breed as pet_breed, u.name as adopter_name, p.donator_id " +
                     "FROM adoption_requests ar " +
                     "JOIN pets p ON ar.pet_id = p.pet_id " +
                     "JOIN users u ON ar.adopter_id = u.user_id " + 
                     "ORDER BY ar.request_date DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                AdoptionRequest request = createRequestFromResultSet(rs);
                request.setAdopterName(rs.getString("adopter_name"));
                requests.add(request);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }
    
    public static boolean updateAdoptionRequestStatus(int requestId, String status) {
        String sql = "UPDATE adoption_requests SET status = ? WHERE request_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, requestId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public static boolean deleteAdoptionRequest(int requestId) {
        String sql = "DELETE FROM adoption_requests WHERE request_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, requestId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private static Pet createPetFromResultSet(ResultSet rs) throws SQLException {
        Pet pet = new Pet();
        pet.setPetId(rs.getInt("pet_id"));
        pet.setName(rs.getString("name"));
        pet.setType(rs.getString("species"));
        pet.setBreed(rs.getString("breed"));
        pet.setAge(rs.getInt("age"));
        pet.setGender(rs.getString("gender"));
        pet.setVaccinationStatus(rs.getString("vaccination_status"));
        pet.setDonatorUsername(rs.getString("donator_id"));
        pet.setImagePath(rs.getString("image_path"));
        pet.setStatus(rs.getString("status"));
        pet.setMedicalCondition(rs.getString("description"));
        return pet;
    }
    
    private static AdoptionRequest createRequestFromResultSet(ResultSet rs) throws SQLException {
        AdoptionRequest request = new AdoptionRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setAdopterUsername(rs.getString("adopter_id")); 
        request.setPetId(rs.getInt("pet_id"));
        request.setDonatorUsername(rs.getString("donator_id")); 
        request.setStatus(rs.getString("status"));
        request.setRequestDate(rs.getTimestamp("request_date"));
        request.setPetName(rs.getString("pet_name"));
        request.setPetType(rs.getString("pet_type"));
        request.setPetBreed(rs.getString("pet_breed"));
        return request;
    }
}