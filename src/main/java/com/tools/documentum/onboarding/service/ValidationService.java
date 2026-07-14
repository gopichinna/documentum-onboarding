package com.tools.documentum.onboarding.service;

import org.springframework.stereotype.Service; 
import java.util.*;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ValidateResponse; 
import com.tools.documentum.onboarding.validator.OnboardingValidator;

/**
 * JSON schema validity
 * Duplicate group names
 * Duplicate ACL names
 * Duplicate type names
 * Duplicate picklist names
 * Referenced ACLs exist
 * Referenced groups exist
 * Referenced picklists exist
 * Referenced supertypes exist
 * Cabinet naming standards
 * Folder hierarchy validity
 * ACL Rule references are valid
 * ValidationService
 */

@Service 
public class ValidationService{ 
    
    private final List<OnboardingValidator> validators;

    public ValidationService(List<OnboardingValidator> validators) {
        this.validators = validators;
    }
    
    public ValidateResponse validate(ApplicationDefinition applicationDefinition){ 
        ValidateResponse validateResponse = new ValidateResponse(); 
        List<String> allErrors = new ArrayList<>();

        for (OnboardingValidator validator : validators) {
            try {
                allErrors.addAll(validator.validate(applicationDefinition));
            } catch (Exception e) {
                allErrors.add("Error running validator " + validator.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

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