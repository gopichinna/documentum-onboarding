package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ACLDefinition;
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
public class AclValidator implements OnboardingValidator {

    private static final Logger log = LoggerFactory.getLogger(AclValidator.class);
    private final DocumentumClient documentumClient;

    public AclValidator(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    @Override
    public List<String> validate(ApplicationDefinition definition) {
        log.info("Starting ACL validation.");
        List<String> errors = new ArrayList<>();
        if (definition.acls == null) {
            log.info("No ACLs defined to validate.");
            return errors;
        }

        Set<String> seenAcls = new HashSet<>();
        for (ACLDefinition acl : definition.acls) {
            if (ValidationUtils.isNullOrEmpty(acl.name)) {
                log.warn("ACL name is null or empty.");
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "ACL name"));
                continue;
            }

            log.info("Validating ACL: {}", acl.name);
            boolean syntaxOk = true;

            // Check for duplicates in input
            if (!seenAcls.add(acl.name.toUpperCase())) {
                log.warn("Duplicate ACL name found in input: {}", acl.name);
                errors.add("Duplicate ACL name found in input: " + acl.name);
                syntaxOk = false;
            }

            // Naming standard: ACL name should be in any case, allow only alphabets, numbers and _
            if (!ValidationUtils.matchesPattern(acl.name, ValidationUtils.GROUP_ACL_RULE_REGEX)) {
                log.warn("ACL name '{}' does not meet naming standards.", acl.name);
                errors.add(String.format(ValidationUtils.ERROR_NAMING_STANDARDS, "ACL name", acl.name, "alphanumeric and underscores only"));
                syntaxOk = false;
            }

            // Length check: ACL name maximum length limit
            if (!ValidationUtils.isLengthValid(acl.name, ValidationUtils.MAX_ACL_NAME_LENGTH)) {
                log.warn("ACL name '{}' exceeds maximum allowed length of {}.", acl.name, ValidationUtils.MAX_ACL_NAME_LENGTH);
                errors.add(String.format(ValidationUtils.ERROR_LENGTH_EXCEEDED, "ACL name", acl.name, ValidationUtils.MAX_ACL_NAME_LENGTH));
                syntaxOk = false;
            }

            // Post-validation check: ACL should not exist in Docbase
            if (syntaxOk) {
                try {
                    log.debug("Verifying ACL existence in Docbase: {}", acl.name);
                    if (documentumClient.exists(ValidationUtils.TYPE_ACL, acl.name)) {
                        log.info("ACL validation failed: ACL '{}' already exists in the Docbase.", acl.name);
                        errors.add(String.format(ValidationUtils.ERROR_ALREADY_EXISTS, "ACL", acl.name));
                    }
                } catch (Exception e) {
                    log.error("Exception checking ACL existence for ACL '{}': {}", acl.name, e.getMessage(), e);
                    errors.add("Error verifying ACL existence in Docbase for ACL '" + acl.name + "': " + e.getMessage());
                }
            }
        }

        if (errors.isEmpty()) {
            log.info("ACL validation passed successfully.");
        } else {
            log.warn("ACL validation failed with {} errors.", errors.size());
        }
        return errors;
    }
}
