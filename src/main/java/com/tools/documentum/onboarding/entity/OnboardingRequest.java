package com.tools.documentum.onboarding.entity;

import jakarta.persistence.*; 

@Entity 
public class OnboardingRequest{
     
    @Id 
    @GeneratedValue private Long id; 
     private String applicationName; 
     @Lob private String requestJson; 
    }