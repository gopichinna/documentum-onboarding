package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.PicklistDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PicklistValidator implements OnboardingValidator {

    private static final Logger log = LoggerFactory.getLogger(PicklistValidator.class);
    private final DocumentumClient documentumClient;

    public PicklistValidator(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    @Override
    public List<String> validate(ApplicationDefinition definition) {
        log.info("Starting Picklist validation.");
        List<String> errors = new ArrayList<>();
        if (definition.picklists == null) {
            log.info("No picklists defined to validate.");
            return errors;
        }

        Set<String> seenPicklists = new HashSet<>();
        for (PicklistDefinition picklist : definition.picklists) {
            if (ValidationUtils.isNullOrEmpty(picklist.name)) {
                log.warn("Picklist name is null or empty.");
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Picklist name"));
                continue;
            }

            log.info("Validating picklist: {}", picklist.name);
            boolean syntaxOk = true;

            if (!seenPicklists.add(picklist.name.toUpperCase())) {
                log.warn("Duplicate picklist name found in input: {}", picklist.name);
                errors.add("Duplicate picklist name found in input: " + picklist.name);
                syntaxOk = false;
            }

            // Length check: Picklist name maximum length limit
            if (!ValidationUtils.isLengthValid(picklist.name, ValidationUtils.MAX_PICKLIST_NAME_LENGTH)) {
                log.warn("Picklist name '{}' exceeds maximum allowed length of {}.", picklist.name, ValidationUtils.MAX_PICKLIST_NAME_LENGTH);
                errors.add(String.format(ValidationUtils.ERROR_LENGTH_EXCEEDED, "Picklist name", picklist.name, ValidationUtils.MAX_PICKLIST_NAME_LENGTH));
                syntaxOk = false;
            }

            if (syntaxOk) {
                try {
                    log.debug("Verifying picklist existence in Docbase: {}", picklist.name);
                    if (documentumClient.exists(ValidationUtils.TYPE_PICKLIST, picklist.name)) {
                        log.info("Picklist validation failed: Picklist '{}' already exists in the Docbase.", picklist.name);
                        errors.add(String.format(ValidationUtils.ERROR_ALREADY_EXISTS, "Picklist", picklist.name));
                    }
                } catch (Exception e) {
                    log.error("Exception checking picklist '{}' existence: {}", picklist.name, e.getMessage(), e);
                    errors.add("Error verifying picklist existence in Docbase for picklist '" + picklist.name + "': " + e.getMessage());
                }
            }
        }

        if (errors.isEmpty()) {
            log.info("Picklist validation passed successfully.");
        } else {
            log.warn("Picklist validation failed with {} errors.", errors.size());
        }
        return errors;
    }
}
