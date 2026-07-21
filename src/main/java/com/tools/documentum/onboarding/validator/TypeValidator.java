package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.TypeDefinition;
import com.tools.documentum.onboarding.dto.AttributeDefinition;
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
public class TypeValidator implements OnboardingValidator {

    private static final Logger log = LoggerFactory.getLogger(TypeValidator.class);
    private final DocumentumClient documentumClient;

    public TypeValidator(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    @Override
    public List<String> validate(ApplicationDefinition definition) {
        log.info("Starting Custom Types validation.");
        List<String> errors = new ArrayList<>();
        if (definition.types == null) {
            log.info("No types defined to validate.");
            return errors;
        }

        Set<String> seenTypes = new HashSet<>();

        for (TypeDefinition type : definition.types) {
            if (ValidationUtils.isNullOrEmpty(type.name)) {
                log.warn("Type name is null or empty.");
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Type name"));
                continue;
            }

            log.info("Validating custom type: {}", type.name);
            boolean syntaxOk = true;

            // Naming standard: type name should be lowercase and underscores only
            if (!ValidationUtils.matchesPattern(type.name, ValidationUtils.TYPE_ATTRIBUTE_REGEX)) {
                log.warn("Type name '{}' does not meet naming standards.", type.name);
                errors.add(String.format(ValidationUtils.ERROR_NAMING_STANDARDS, "Type name", type.name, "lowercase and underscores only"));
                syntaxOk = false;
            }

            // Length check: Type name maximum length limit
            if (!ValidationUtils.isLengthValid(type.name, ValidationUtils.MAX_TYPE_NAME_LENGTH)) {
                log.warn("Type name '{}' exceeds maximum allowed length of {}.", type.name, ValidationUtils.MAX_TYPE_NAME_LENGTH);
                errors.add(String.format(ValidationUtils.ERROR_LENGTH_EXCEEDED, "Type name", type.name, ValidationUtils.MAX_TYPE_NAME_LENGTH));
                syntaxOk = false;
            }

            if (!seenTypes.add(type.name.toUpperCase())) {
                log.warn("Duplicate type name found in input: {}", type.name);
                errors.add("Duplicate type name found in input: " + type.name);
                syntaxOk = false;
            }

            // Check supertype
            if (ValidationUtils.isNullOrEmpty(type.supertype)) {
                log.warn("Supertype for type '{}' is null or empty.", type.name);
                errors.add("Supertype for type '" + type.name + "' cannot be null or empty.");
                syntaxOk = false;
            } else {
                try {
                    log.debug("Verifying supertype '{}' existence in Docbase for type '{}'", type.supertype, type.name);
                    if (!documentumClient.exists(ValidationUtils.TYPE_TYPE, type.supertype)) {
                        log.warn("Supertype '{}' does not exist in the Docbase for type '{}'", type.supertype, type.name);
                        errors.add("Supertype '" + type.supertype + "' for type '" + type.name + "' does not exist in the Docbase.");
                        syntaxOk = false;
                    }
                } catch (Exception e) {
                    log.error("Exception checking supertype '{}' existence: {}", type.supertype, e.getMessage(), e);
                    errors.add("Error verifying supertype existence in Docbase for type '" + type.name + "': " + e.getMessage());
                    syntaxOk = false;
                }
            }

            // Check if the type already exists in the Docbase
            if (syntaxOk) {
                try {
                    log.debug("Verifying type existence in Docbase: {}", type.name);
                    if (documentumClient.exists(ValidationUtils.TYPE_TYPE, type.name)) {
                        log.info("Type validation failed: Type '{}' already exists in the Docbase.", type.name);
                        errors.add(String.format(ValidationUtils.ERROR_ALREADY_EXISTS, "Type", type.name));
                    }
                } catch (Exception e) {
                    log.error("Exception checking type '{}' existence: {}", type.name, e.getMessage(), e);
                    errors.add("Error verifying type existence in Docbase for type '" + type.name + "': " + e.getMessage());
                }
            }

            // Check attributes
            if (type.attributes != null) {
                Set<String> seenAttributes = new HashSet<>();
                for (AttributeDefinition attr : type.attributes) {
                    if (ValidationUtils.isNullOrEmpty(attr.name)) {
                        log.warn("Attribute name in type '{}' is null or empty.", type.name);
                        errors.add("Attribute name in type '" + type.name + "' cannot be null or empty.");
                        continue;
                    }

                    if (!seenAttributes.add(attr.name.toUpperCase())) {
                        log.warn("Duplicate attribute name '{}' found in custom type '{}'.", attr.name, type.name);
                        errors.add("Duplicate attribute name '" + attr.name + "' found in custom type '" + type.name + "'.");
                    }

                    // Naming standard: name of the attributes should be lowercase and accept _
                    if (!ValidationUtils.matchesPattern(attr.name, ValidationUtils.TYPE_ATTRIBUTE_REGEX)) {
                        log.warn("Attribute name '{}' in type '{}' does not meet naming standards.", attr.name, type.name);
                        errors.add(String.format(ValidationUtils.ERROR_NAMING_STANDARDS, "Attribute name", attr.name + "' in type '" + type.name, "lowercase and underscores only"));
                    }

                    // Length check: Attribute name maximum length limit
                    if (!ValidationUtils.isLengthValid(attr.name, ValidationUtils.MAX_ATTRIBUTE_NAME_LENGTH)) {
                        log.warn("Attribute name '{}' in type '{}' exceeds maximum allowed length of {}.", attr.name, type.name, ValidationUtils.MAX_ATTRIBUTE_NAME_LENGTH);
                        errors.add(String.format(ValidationUtils.ERROR_LENGTH_EXCEEDED, "Attribute name", attr.name + "' in type '" + type.name, ValidationUtils.MAX_ATTRIBUTE_NAME_LENGTH));
                    }

                    // Validate that mandatory is specified as a true or false value
                    if (attr.mandatory == null) {
                        log.warn("Attribute '{}' in type '{}' is missing the mandatory flag.", attr.name, type.name);
                        errors.add("Attribute '" + attr.name + "' in type '" + type.name + "' must have a mandatory flag specified (true or false).");
                    }

                }
            }
        }

        if (errors.isEmpty()) {
            log.info("Custom Types validation passed successfully.");
        } else {
            log.warn("Custom Types validation failed with {} errors.", errors.size());
        }
        return errors;
    }
}
