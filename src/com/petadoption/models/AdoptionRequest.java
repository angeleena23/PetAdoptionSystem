package com.petadoption.models;

import java.sql.Timestamp;

public class AdoptionRequest {
    private int requestId;
    private String adopterUsername;
    private int petId;
    private String donatorUsername;
    private String status;
    private Timestamp requestDate;
    
    private String petName;
    private String petType;
    private String petBreed;
    private String adopterName;
    
    public AdoptionRequest() {}
    
    public AdoptionRequest(String adopterUsername, int petId, String donatorUsername) {
        this.adopterUsername = adopterUsername;
        this.petId = petId;
        this.donatorUsername = donatorUsername;
        this.status = "PENDING";
    }
    
    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }
    
    public String getAdopterUsername() { return adopterUsername; }
    public void setAdopterUsername(String adopterUsername) { this.adopterUsername = adopterUsername; }
    
    public int getPetId() { return petId; }
    public void setPetId(int petId) { this.petId = petId; }
    
    public String getDonatorUsername() { return donatorUsername; }
    public void setDonatorUsername(String donatorUsername) { this.donatorUsername = donatorUsername; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Timestamp getRequestDate() { return requestDate; }
    public void setRequestDate(Timestamp requestDate) { this.requestDate = requestDate; }
    
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    
    public String getPetType() { return petType; }
    public void setPetType(String petType) { this.petType = petType; }
    
    public String getPetBreed() { return petBreed; }
    public void setPetBreed(String petBreed) { this.petBreed = petBreed; }
    
    public String getAdopterName() { return adopterName; }
    public void setAdopterName(String adopterName) { this.adopterName = adopterName; }
}
