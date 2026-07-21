package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ACLRuleDefinition;
import com.tools.documentum.onboarding.dto.GroupDefinition;
import com.tools.documentum.onboarding.dto.ACLDefinition;
import com.tools.documentum.onboarding.dto.TypeDefinition;
import com.tools.documentum.onboarding.dto.FolderDefinition;
import com.tools.documentum.onboarding.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class AclRuleValidator implements OnboardingValidator {

    private static final Logger log = LoggerFactory.getLogger(AclRuleValidator.class);

    @Override
    public List<String> validate(ApplicationDefinition definition) {
        log.info("Starting ACL Rule validation.");
        List<String> errors = new ArrayList<>();
        if (definition.aclRules == null) {
            log.info("No ACL Rules defined to validate.");
            return errors;
        }

        Set<String> definedGroups = new HashSet<>();
        if (definition.groups != null) {
            for (GroupDefinition g : definition.groups) {
                if (g.name != null) {
                    definedGroups.add(g.name.toUpperCase());
                }
            }
        }

        Set<String> definedAcls = new HashSet<>();
        if (definition.acls != null) {
            for (ACLDefinition a : definition.acls) {
                if (a.name != null) {
                    definedAcls.add(a.name.toUpperCase());
                }
            }
        }

        Set<String> definedTypes = new HashSet<>();
        if (definition.types != null) {
            for (TypeDefinition t : definition.types) {
                if (t.name != null) {
                    definedTypes.add(t.name.toUpperCase());
                }
            }
        }

        Set<String> definedFolders = new HashSet<>();
        if (definition.folders != null) {
            for (FolderDefinition f : definition.folders) {
                if (f.path != null) {
                    definedFolders.add(f.path.trim());
                }
            }
        }

        String cabinetPrefix = "";
        if (definition.cabinet != null && definition.cabinet.name != null) {
            cabinetPrefix = "/" + definition.cabinet.name.trim();
        }
        Set<String> seenRules = new HashSet<>();
        for (ACLRuleDefinition rule : definition.aclRules) {
            if (ValidationUtils.isNullOrEmpty(rule.ruleName)) {
                log.warn("ACL Rule name is null or empty.");
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Rule name"));
                continue;
            }

            if (!seenRules.add(rule.ruleName.toUpperCase())) {
                log.warn("Duplicate ACL Rule name found in input: {}", rule.ruleName);
                errors.add("Duplicate ACL Rule name found in input: " + rule.ruleName);
                continue;
            }

            log.info("Validating ACL Rule: {}", rule.ruleName);

            // Naming standard: alphanumeric and underscores
            if (!ValidationUtils.matchesPattern(rule.ruleName, ValidationUtils.GROUP_ACL_RULE_REGEX)) {
                log.warn("Rule name '{}' does not meet naming standards.", rule.ruleName);
                errors.add(String.format(ValidationUtils.ERROR_NAMING_STANDARDS, "Rule name", rule.ruleName, "alphanumeric and underscores"));
            }

            // Length check: Rule name maximum length limit
            if (!ValidationUtils.isLengthValid(rule.ruleName, ValidationUtils.MAX_ACL_RULE_NAME_LENGTH)) {
                log.warn("Rule name '{}' exceeds maximum allowed length of {}.", rule.ruleName, ValidationUtils.MAX_ACL_RULE_NAME_LENGTH);
                errors.add(String.format(ValidationUtils.ERROR_LENGTH_EXCEEDED, "Rule name", rule.ruleName, ValidationUtils.MAX_ACL_RULE_NAME_LENGTH));
            }

            if (ValidationUtils.isNullOrEmpty(rule.group)) {
                log.warn("Rule '{}' has null or empty group reference.", rule.ruleName);
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Rule '" + rule.ruleName + "' group"));
            } else if (!definedGroups.contains(rule.group.toUpperCase())) {
                log.warn("Rule '{}' references group '{}' which is not defined in the input.", rule.ruleName, rule.group);
                errors.add("Rule '" + rule.ruleName + "' references group '" + rule.group + "' which is not defined in the input.");
            }

            if (ValidationUtils.isNullOrEmpty(rule.acl)) {
                log.warn("Rule '{}' has null or empty ACL reference.", rule.ruleName);
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Rule '" + rule.ruleName + "' ACL"));
            } else if (!definedAcls.contains(rule.acl.toUpperCase())) {
                log.warn("Rule '{}' references ACL '{}' which is not defined in the input.", rule.ruleName, rule.acl);
                errors.add("Rule '" + rule.ruleName + "' references ACL '" + rule.acl + "' which is not defined in the input.");
            }

            if (ValidationUtils.isNullOrEmpty(rule.targetType)) {
                log.warn("Rule '{}' has null or empty targetType reference.", rule.ruleName);
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Rule '" + rule.ruleName + "' targetType"));
            } else if (!definedTypes.contains(rule.targetType.toUpperCase())) {
                if (!rule.targetType.equalsIgnoreCase("dm_document")) {
                    log.warn("Rule '{}' references targetType '{}' which is not defined in the input.", rule.ruleName, rule.targetType);
                    errors.add("Rule '" + rule.ruleName + "' references targetType '" + rule.targetType + "' which is not defined in the input.");
                }
            }

            if (ValidationUtils.isNullOrEmpty(rule.folderPattern)) {
                log.warn("Rule '{}' has null or empty folderPattern reference.", rule.ruleName);
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Rule '" + rule.ruleName + "' folder pattern"));
            } else {
                if (!rule.folderPattern.startsWith("/")) {
                    log.warn("Rule '{}' folder pattern '{}' does not start with '/'.", rule.ruleName, rule.folderPattern);
                    errors.add("Rule '" + rule.ruleName + "' folder pattern '" + rule.folderPattern + "' must start with '/'.");
                } else {
                    String basePath = rule.folderPattern;
                    if (basePath.endsWith("/*")) {
                        basePath = basePath.substring(0, basePath.length() - 2);
                    } else if (basePath.endsWith("*")) {
                        basePath = basePath.substring(0, basePath.length() - 1);
                    }
                    if (basePath.endsWith("/") && basePath.length() > 1) {
                        basePath = basePath.substring(0, basePath.length() - 1);
                    }

                    boolean pathValid = basePath.equals(cabinetPrefix) || definedFolders.contains(basePath);
                    if (!pathValid) {
                        log.warn("Rule '{}' folder pattern '{}' base path '{}' is not defined in cabinet or folders.", rule.ruleName, rule.folderPattern, basePath);
                        errors.add("Rule '" + rule.ruleName + "' folder pattern '" + rule.folderPattern + "' base path '" + basePath + "' is not defined in the input cabinet or folders.");
                    }
                }
            }
        }

        if (errors.isEmpty()) {
            log.info("ACL Rule validation passed successfully.");
        } else {
            log.warn("ACL Rule validation failed with {} errors.", errors.size());
        }
        return errors;
    }
}
