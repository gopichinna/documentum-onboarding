package com.documentum.onboarding.Model;

import java.util.List;

public class OnboardingBlueprint {
    private String cabinetName;
    private List<String> groups;
    private String aclName;
    private String documentTypePrefix;

    // Getters and Setters
    public String getCabinetName() { return cabinetName; }
    public void setCabinetName(String cabinetName) { this.cabinetName = cabinetName; }

    public List<String> getGroups() { return groups; }
    public void setGroups(List<String> groups) { this.groups = groups; }

    public String getAclName() { return aclName; }
    public void setAclName(String aclName) { this.aclName = aclName; }

    public String getDocumentTypePrefix() { return documentTypePrefix; }
    public void setDocumentTypePrefix(String documentTypePrefix) { this.documentTypePrefix = documentTypePrefix; }
}