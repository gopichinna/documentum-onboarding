package com.tools.documentum.onboarding.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tools.documentum.onboarding.dto.ValidateResponse;
import com.tools.documentum.onboarding.service.ValidationService;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import java.util.Collections;
import java.util.List;

@RestController 
@RequestMapping("/api/v1/validate") 
public class ValidateController { 

    private static final Logger log = LoggerFactory.getLogger(ValidateController.class);

    private final ValidationService validationService; 
    private final ObjectMapper objectMapper;
    
    public ValidateController(ValidationService validationService, ObjectMapper objectMapper) {
        this.validationService = validationService;
        this.objectMapper = objectMapper;
    } 
    
    @PostMapping 
    public ValidateResponse validate(@RequestBody String jsonInput) { 
        log.info("Received onboarding validation request");
        try {
            ApplicationDefinition applicationDefinition = objectMapper.readValue(jsonInput, ApplicationDefinition.class);
            ValidateResponse response = validationService.validate(applicationDefinition);
            log.info("Validation complete. IsValid: {}", response.isValid);
            return response;
        } catch (Exception e) {
            log.error("Failed to parse onboarding JSON payload: {}", e.getMessage());
            ValidateResponse response = new ValidateResponse();
            response.isValid = false;
            response.applyPlan = Collections.emptyList();
            response.errors = List.of("Invalid JSON format: " + e.getMessage());
            return response;
        }
    } 
}