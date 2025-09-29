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
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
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
        String sql = "INSERT INTO users (username, password, user_type, name, phone, email, state, country, preferred_pet) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
    
    public static boolean updateUser(User user) {
        String sql = "UPDATE users SET name = ?, phone = ?, email = ?, state = ?, country = ?, preferred_pet = ? WHERE username = ?";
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
    
    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE user_type != 'STAFF' ORDER BY username";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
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
        String sql = "INSERT INTO pets (name, type, breed, age, gender, weight, medical_condition, trained, vaccination_status, donator_username, image_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pet.getName());
            stmt.setString(2, pet.getType());
            stmt.setString(3, pet.getBreed());
            stmt.setInt(4, pet.getAge());
            stmt.setString(5, pet.getGender());
            stmt.setDouble(6, pet.getWeight());
            stmt.setString(7, pet.getMedicalCondition());
            stmt.setBoolean(8, pet.isTrained());
            stmt.setString(9, pet.getVaccinationStatus());
            stmt.setString(10, pet.getDonatorUsername());
            stmt.setString(11, pet.getImagePath());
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
        String sql = "SELECT * FROM pets WHERE donator_username = ? ORDER BY pet_id";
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
        String sql = "INSERT INTO adoption_requests (adopter_username, pet_id, donator_username) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, request.getAdopterUsername());
            stmt.setInt(2, request.getPetId());
            stmt.setString(3, request.getDonatorUsername());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public static List<AdoptionRequest> getAdoptionRequestsByAdopter(String adopterUsername) {
        List<AdoptionRequest> requests = new ArrayList<>();
        String sql = "SELECT ar.*, p.name as pet_name, p.type as pet_type, p.breed as pet_breed " +
                     "FROM adoption_requests ar " +
                     "JOIN pets p ON ar.pet_id = p.pet_id " +
                     "WHERE ar.adopter_username = ? ORDER BY ar.request_date DESC";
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
        String sql = "SELECT ar.*, p.name as pet_name, p.type as pet_type, p.breed as pet_breed, u.name as adopter_name " +
                     "FROM adoption_requests ar " +
                     "JOIN pets p ON ar.pet_id = p.pet_id " +
                     "JOIN users u ON ar.adopter_username = u.username " +
                     "WHERE ar.donator_username = ? ORDER BY ar.request_date DESC";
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
        String sql = "SELECT ar.*, p.name as pet_name, p.type as pet_type, p.breed as pet_breed, u.name as adopter_name " +
                     "FROM adoption_requests ar " +
                     "JOIN pets p ON ar.pet_id = p.pet_id " +
                     "JOIN users u ON ar.adopter_username = u.username " +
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
        pet.setType(rs.getString("type"));
        pet.setBreed(rs.getString("breed"));
        pet.setAge(rs.getInt("age"));
        pet.setGender(rs.getString("gender"));
        pet.setWeight(rs.getDouble("weight"));
        pet.setMedicalCondition(rs.getString("medical_condition"));
        pet.setTrained(rs.getBoolean("trained"));
        pet.setVaccinationStatus(rs.getString("vaccination_status"));
        pet.setDonatorUsername(rs.getString("donator_username"));
        pet.setImagePath(rs.getString("image_path"));
        pet.setStatus(rs.getString("status"));
        return pet;
    }
    
    private static AdoptionRequest createRequestFromResultSet(ResultSet rs) throws SQLException {
        AdoptionRequest request = new AdoptionRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setAdopterUsername(rs.getString("adopter_username"));
        request.setPetId(rs.getInt("pet_id"));
        request.setDonatorUsername(rs.getString("donator_username"));
        request.setStatus(rs.getString("status"));
        request.setRequestDate(rs.getTimestamp("request_date"));
        request.setPetName(rs.getString("pet_name"));
        request.setPetType(rs.getString("pet_type"));
        request.setPetBreed(rs.getString("pet_breed"));
        return request;
    }
}
