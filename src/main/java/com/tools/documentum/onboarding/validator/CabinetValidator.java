package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CabinetValidator implements OnboardingValidator {

    private static final Logger log = LoggerFactory.getLogger(CabinetValidator.class);
    private final DocumentumClient documentumClient;

    public CabinetValidator(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    @Override
    public List<String> validate(ApplicationDefinition definition) {
        log.info("Starting Cabinet validation.");
        List<String> errors = new ArrayList<>();
        if (definition.cabinet == null) {
            log.warn("Cabinet definition is missing in input.");
            errors.add("Cabinet definition is missing.");
            return errors;
        }

        String cabinetName = definition.cabinet.name;
        if (ValidationUtils.isNullOrEmpty(cabinetName)) {
            log.warn("Cabinet name is null or empty.");
            errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Cabinet name"));
        } else {
            boolean syntaxOk = true;
            // Naming standard: cabinet name should be in caps and allow only alphabets
            if (!ValidationUtils.matchesPattern(cabinetName, ValidationUtils.CABINET_REGEX)) {
                log.warn("Cabinet name '{}' does not meet naming standards.", cabinetName);
                errors.add(String.format(ValidationUtils.ERROR_NAMING_STANDARDS, "Cabinet name", cabinetName, "uppercase alphabets only"));
                syntaxOk = false;
            }

            // Length check: Cabinet name maximum length limit
            if (!ValidationUtils.isLengthValid(cabinetName, ValidationUtils.MAX_CABINET_NAME_LENGTH)) {
                log.warn("Cabinet name '{}' exceeds maximum allowed length of {}.", cabinetName, ValidationUtils.MAX_CABINET_NAME_LENGTH);
                errors.add(String.format(ValidationUtils.ERROR_LENGTH_EXCEEDED, "Cabinet name", cabinetName, ValidationUtils.MAX_CABINET_NAME_LENGTH));
                syntaxOk = false;
            }

            if (syntaxOk) {
                // Post validation check: cabinet should not exist in Docbase
                try {
                    log.debug("Verifying cabinet existence in Docbase for '/{}'", cabinetName);
                    if (documentumClient.exists(ValidationUtils.TYPE_CABINET, "/" + cabinetName)) {
                        log.info("Cabinet validation failed: Cabinet '{}' already exists in the Docbase.", cabinetName);
                        errors.add(String.format(ValidationUtils.ERROR_ALREADY_EXISTS, "Cabinet", cabinetName));
                    }
                } catch (Exception e) {
                    log.error("Exception checking Cabinet existence for '/{}': {}", cabinetName, e.getMessage(), e);
                    errors.add("Error verifying cabinet existence in Docbase: " + e.getMessage());
                }
            }
        }

        if (errors.isEmpty()) {
            log.info("Cabinet validation passed successfully.");
        } else {
            log.warn("Cabinet validation failed with {} errors.", errors.size());
        }
        return errors;
    }
}
