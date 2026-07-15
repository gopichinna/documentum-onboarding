package com.tools.documentum.onboarding.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service; 
import java.util.*;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ValidateResponse; 
import com.tools.documentum.onboarding.validator.OnboardingValidator;

@Service 
public class ValidationService { 

    private static final Logger log = LoggerFactory.getLogger(ValidationService.class);
    private final List<OnboardingValidator> validators;

    public ValidationService(List<OnboardingValidator> validators) {
        this.validators = validators;
    }
    
    public ValidateResponse validate(ApplicationDefinition applicationDefinition){ 
        log.info("Starting execution of {} validators", validators.size());
        long startTime = System.currentTimeMillis();
        
        ValidateResponse validateResponse = new ValidateResponse(); 
        List<String> allErrors = new ArrayList<>();

        for (OnboardingValidator validator : validators) {
            String validatorName = validator.getClass().getSimpleName();
            try {
                log.debug("Running validator: {}", validatorName);
                List<String> errors = validator.validate(applicationDefinition);
                if (!errors.isEmpty()) {
                    log.warn("Validator '{}' generated {} errors", validatorName, errors.size());
                    allErrors.addAll(errors);
                }
            } catch (Exception e) {
                log.error("Fatal error running validator '{}': {}", validatorName, e.getMessage(), e);
                allErrors.add("Error running validator " + validatorName + ": " + e.getMessage());
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("Finished running validators in {} ms. Total errors found: {}", duration, allErrors.size());

        if (allErrors.isEmpty()) {
            validateResponse.isValid = true; 
            validateResponse.applyPlan = List.of("GROUPS", "ACLS", "CABINET", "FOLDERS", "PICKLISTS", "TYPES", "ACL_RULES"); 
            validateResponse.errors = Collections.emptyList();
        } else {
            validateResponse.isValid = false;
            validateResponse.applyPlan = Collections.emptyList();
            validateResponse.errors = allErrors;
        }

        return validateResponse; 
    }
}