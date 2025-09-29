package com.petadoption.models;

import java.sql.Timestamp;

public class Pet {
    private int petId;
    private String name;
    private String type;
    private String breed;
    private int age;
    private String gender;
    private double weight;
    private String medicalCondition;
    private boolean trained;
    private String vaccinationStatus;
    private String donatorUsername;
    private String imagePath;
    private String status;
    private Timestamp createdAt;
    
    public Pet() {}
    
    public Pet(String name, String type, String breed, int age, String gender, 
               double weight, String medicalCondition, boolean trained, 
               String vaccinationStatus, String donatorUsername, String imagePath) {
        this.name = name;
        this.type = type;
        this.breed = breed;
        this.age = age;
        this.gender = gender;
        this.weight = weight;
        this.medicalCondition = medicalCondition;
        this.trained = trained;
        this.vaccinationStatus = vaccinationStatus;
        this.donatorUsername = donatorUsername;
        this.imagePath = imagePath;
        this.status = "AVAILABLE";
    }
    
    public int getPetId() { return petId; }
    public void setPetId(int petId) { this.petId = petId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    
    public String getMedicalCondition() { return medicalCondition; }
    public void setMedicalCondition(String medicalCondition) { this.medicalCondition = medicalCondition; }
    
    public boolean isTrained() { return trained; }
    public void setTrained(boolean trained) { this.trained = trained; }
    
    public String getVaccinationStatus() { return vaccinationStatus; }
    public void setVaccinationStatus(String vaccinationStatus) { this.vaccinationStatus = vaccinationStatus; }
    
    public String getDonatorUsername() { return donatorUsername; }
    public void setDonatorUsername(String donatorUsername) { this.donatorUsername = donatorUsername; }
    
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
