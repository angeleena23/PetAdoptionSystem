package com.petadoption.models;

import java.sql.Timestamp;

public class User {
    private int userId;
    private String username;
    private String password;
    private String userType;
    private String name;
    private String phone;
    private String email;
    private String state;
    private String country;
    private String preferredPet;
    private Timestamp createdAt;
    
    public User() {}
    
    public User(String username, String password, String userType, String name, 
                String phone, String email, String state, String country, String preferredPet) {
        this.username = username;
        this.password = password;
        this.userType = userType;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.state = state;
        this.country = country;
        this.preferredPet = preferredPet;
    }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    
    public String getPreferredPet() { return preferredPet; }
    public void setPreferredPet(String preferredPet) { this.preferredPet = preferredPet; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
