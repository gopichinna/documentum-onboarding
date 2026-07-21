package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.GroupDefinition;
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
public class GroupValidator implements OnboardingValidator {

    private static final Logger log = LoggerFactory.getLogger(GroupValidator.class);
    private final DocumentumClient documentumClient;

    public GroupValidator(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    @Override
    public List<String> validate(ApplicationDefinition definition) {
        log.info("Starting Group validation.");
        List<String> errors = new ArrayList<>();
        if (definition.groups == null) {
            log.info("No groups defined to validate.");
            return errors;
        }

        Set<String> seenGroups = new HashSet<>();
        for (GroupDefinition group : definition.groups) {
            if (ValidationUtils.isNullOrEmpty(group.name)) {
                log.warn("Group name is null or empty.");
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Group name"));
                continue;
            }

            log.info("Validating group: {}", group.name);
            boolean syntaxOk = true;

            // Check for duplicate group names in the input itself
            if (!seenGroups.add(group.name.toUpperCase())) {
                log.warn("Duplicate group name found in input: {}", group.name);
                errors.add("Duplicate group name found in input: " + group.name);
                syntaxOk = false;
            }

            // Naming standard: Group name should be in any case, allow only alphabets, numbers and _
            if (!ValidationUtils.matchesPattern(group.name, ValidationUtils.GROUP_ACL_RULE_REGEX)) {
                log.warn("Group name '{}' does not meet naming standards.", group.name);
                errors.add(String.format(ValidationUtils.ERROR_NAMING_STANDARDS, "Group name", group.name, "alphanumeric and underscores only"));
                syntaxOk = false;
            }

            // Length check: Group name maximum length limit
            if (!ValidationUtils.isLengthValid(group.name, ValidationUtils.MAX_GROUP_NAME_LENGTH)) {
                log.warn("Group name '{}' exceeds maximum allowed length of {}.", group.name, ValidationUtils.MAX_GROUP_NAME_LENGTH);
                errors.add(String.format(ValidationUtils.ERROR_LENGTH_EXCEEDED, "Group name", group.name, ValidationUtils.MAX_GROUP_NAME_LENGTH));
                syntaxOk = false;
            }

            // Post-validation check: group should not exist in Docbase
            if (syntaxOk) {
                try {
                    log.debug("Verifying group existence in Docbase: {}", group.name);
                    if (documentumClient.exists(ValidationUtils.TYPE_GROUP, group.name)) {
                        log.info("Group validation failed: Group '{}' already exists in the Docbase.", group.name);
                        errors.add(String.format(ValidationUtils.ERROR_ALREADY_EXISTS, "Group", group.name));
                    }
                } catch (Exception e) {
                    log.error("Exception checking Group existence for group '{}': {}", group.name, e.getMessage(), e);
                    errors.add("Error verifying group existence in Docbase for group '" + group.name + "': " + e.getMessage());
                }
            }
        }

        if (errors.isEmpty()) {
            log.info("Group validation passed successfully.");
        } else {
            log.warn("Group validation failed with {} errors.", errors.size());
        }
        return errors;
    }
}
