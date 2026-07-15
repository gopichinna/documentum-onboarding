package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ApplicationValidator implements OnboardingValidator {

    private static final Logger log = LoggerFactory.getLogger(ApplicationValidator.class);

    @Override
    public List<String> validate(ApplicationDefinition definition) {
        log.info("Starting Application metadata validation.");
        List<String> errors = new ArrayList<>();

        if (ValidationUtils.isNullOrEmpty(definition.version)) {
            log.warn("Validation warning: Application version is null or empty.");
            errors.add("Application version cannot be null or empty.");
        }

        if (definition.application == null) {
            log.warn("Validation warning: Application block is missing.");
            errors.add("Application block must be defined.");
        } else {
            if (ValidationUtils.isNullOrEmpty(definition.application.name)) {
                log.warn("Validation warning: Application name is null or empty.");
                errors.add("Application name cannot be null or empty.");
            }
            if (ValidationUtils.isNullOrEmpty(definition.application.owner)) {
                log.warn("Validation warning: Application owner is null or empty.");
                errors.add("Application owner cannot be null or empty.");
            }
        }

        if (errors.isEmpty()) {
            log.info("Application metadata validation passed.");
        } else {
            log.warn("Application metadata validation failed with {} errors.", errors.size());
        }

        return errors;
    }
}
