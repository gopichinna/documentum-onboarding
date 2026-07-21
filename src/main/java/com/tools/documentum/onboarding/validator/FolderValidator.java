package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.FolderDefinition;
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
public class FolderValidator implements OnboardingValidator {

    private static final Logger log = LoggerFactory.getLogger(FolderValidator.class);
    private final DocumentumClient documentumClient;

    public FolderValidator(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    @Override
    public List<String> validate(ApplicationDefinition definition) {
        log.info("Starting Folder validation.");
        List<String> errors = new ArrayList<>();
        if (definition.folders == null || definition.folders.isEmpty()) {
            log.info("No folders defined to validate.");
            return errors;
        }

        String cabinetPrefix = "";
        if (definition.cabinet != null && definition.cabinet.name != null) {
            cabinetPrefix = "/" + definition.cabinet.name;
        }
        log.debug("Using Cabinet prefix: {}", cabinetPrefix);

        Set<String> seenPaths = new HashSet<>();
        for (FolderDefinition folder : definition.folders) {
            if (ValidationUtils.isNullOrEmpty(folder.path)) {
                log.warn("Folder path is null or empty.");
                errors.add(String.format(ValidationUtils.ERROR_NULL_OR_EMPTY, "Folder path"));
                continue;
            }

            log.info("Validating folder: {}", folder.path);
            boolean syntaxOk = true;

            if (!seenPaths.add(folder.path.toLowerCase())) {
                log.warn("Duplicate folder path found in input: {}", folder.path);
                errors.add("Duplicate folder path found in input: " + folder.path);
                syntaxOk = false;
            }

            // Path must start with forward slash
            if (!folder.path.startsWith("/")) {
                log.warn("Folder path '{}' does not start with '/'.", folder.path);
                errors.add("Folder path '" + folder.path + "' must start with '/'.");
                syntaxOk = false;
            }

            // Path must belong to the cabinet
            if (!cabinetPrefix.isEmpty() && !folder.path.startsWith(cabinetPrefix + "/") && !folder.path.equals(cabinetPrefix)) {
                log.warn("Folder path '{}' is outside cabinet '{}'.", folder.path, cabinetPrefix);
                errors.add("Folder path '" + folder.path + "' must be inside the defined cabinet '" + cabinetPrefix + "'.");
                syntaxOk = false;
            }

            // Naming standards: components after the cabinet prefix can have alphabets, numbers, and _, -, &
            if (syntaxOk && !folder.path.equals(cabinetPrefix)) {
                String[] parts = folder.path.split("/");
                // parts[0] is empty because path starts with /
                // parts[1] is the cabinet name
                for (int i = 2; i < parts.length; i++) {
                    String component = parts[i];
                    if (component.isEmpty()) {
                        log.warn("Folder path '{}' contains empty path components.", folder.path);
                        errors.add("Folder path '" + folder.path + "' contains empty path components.");
                        syntaxOk = false;
                        break;
                    }
                    if (!ValidationUtils.matchesPattern(component, ValidationUtils.FOLDER_COMPONENT_REGEX)) {
                        log.warn("Folder component '{}' in path '{}' does not meet naming standards.", component, folder.path);
                        errors.add(String.format(ValidationUtils.ERROR_NAMING_STANDARDS, "Folder component", component + "' in path '" + folder.path, "alphanumeric, underscores, hyphens, and ampersands only"));
                        syntaxOk = false;
                    }
                    if (!ValidationUtils.isLengthValid(component, ValidationUtils.MAX_FOLDER_COMPONENT_LENGTH)) {
                        log.warn("Folder component '{}' in path '{}' exceeds maximum allowed length of {}.", component, folder.path, ValidationUtils.MAX_FOLDER_COMPONENT_LENGTH);
                        errors.add(String.format(ValidationUtils.ERROR_LENGTH_EXCEEDED, "Folder component", component + "' in path '" + folder.path, ValidationUtils.MAX_FOLDER_COMPONENT_LENGTH));
                        syntaxOk = false;
                    }
                }
            }

            // Post-validation check: folder should not exist in Docbase
            if (syntaxOk) {
                try {
                    log.debug("Verifying folder existence in Docbase: {}", folder.path);
                    if (documentumClient.exists(ValidationUtils.TYPE_FOLDER, folder.path)) {
                        log.info("Folder validation failed: Folder '{}' already exists in the Docbase.", folder.path);
                        errors.add(String.format(ValidationUtils.ERROR_ALREADY_EXISTS, "Folder", folder.path));
                    }
                } catch (Exception e) {
                    log.error("Exception checking Folder existence for path '{}': {}", folder.path, e.getMessage(), e);
                    errors.add("Error verifying folder existence in Docbase for path '" + folder.path + "': " + e.getMessage());
                }
            }
        }

        if (errors.isEmpty()) {
            log.info("Folder validation passed successfully.");
        } else {
            log.warn("Folder validation failed with {} errors.", errors.size());
        }
        return errors;
    }
}

