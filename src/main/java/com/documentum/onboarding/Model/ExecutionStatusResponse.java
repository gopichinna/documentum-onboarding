package com.documentum.onboarding.Model;

public class ExecutionStatusResponse {
    private String status;
    private int objectsCreated;

    // Getters and Setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getObjectsCreated() { return objectsCreated; }
    public void setObjectsCreated(int objectsCreated) { this.objectsCreated = objectsCreated; }
}
