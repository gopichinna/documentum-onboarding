package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import java.util.List;

public interface OnboardingValidator {
    /**
     * Validates the application definition and returns a list of error messages.
     * 
     * @param definition the application onboarding definition
     * @return a list of validation error messages, or an empty list if valid
     */
    List<String> validate(ApplicationDefinition definition);
}
