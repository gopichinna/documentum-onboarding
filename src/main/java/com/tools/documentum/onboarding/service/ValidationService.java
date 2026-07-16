package com.tools.documentum.onboarding.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service; 
import java.util.*;
import com.tools.documentum.onboarding.dto.*; 
import com.tools.documentum.onboarding.validator.OnboardingValidator;
import com.tools.documentum.onboarding.documentum.DocumentumClient;

@Service 
public class ValidationService { 

    private static final Logger log = LoggerFactory.getLogger(ValidationService.class);
    private final List<OnboardingValidator> validators;
    private final DocumentumClient documentumClient;

    public ValidationService(List<OnboardingValidator> validators, DocumentumClient documentumClient) {
        this.validators = validators;
        this.documentumClient = documentumClient;
    }
    
    public ValidateResponse validate(ApplicationDefinition applicationDefinition){ 
        log.info("Starting execution of {} validators", validators.size());
        long startTime = System.currentTimeMillis();
        
        ValidateResponse validateResponse = new ValidateResponse(); 
        List<String> allErrors = new ArrayList<>();

        for (OnboardingValidator validator : validators) {
            String validatorName = validator.getClass().getSimpleName();
            try {
                log.debug("Running validator: {}", validatorName);
                List<String> errors = validator.validate(applicationDefinition);
                if (!errors.isEmpty()) {
                    log.warn("Validator '{}' generated {} errors", validatorName, errors.size());
                    allErrors.addAll(errors);
                }
            } catch (Exception e) {
                log.error("Fatal error running validator '{}': {}", validatorName, e.getMessage(), e);
                allErrors.add("Error running validator " + validatorName + ": " + e.getMessage());
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("Finished running validators in {} ms. Total errors found: {}", duration, allErrors.size());

        if (allErrors.isEmpty()) {
            validateResponse.valid = true;
            
            ApplicationDefinition plan = new ApplicationDefinition();
            plan.version = applicationDefinition.version;
            plan.application = applicationDefinition.application;

            if (applicationDefinition.groups != null) {
                plan.groups = new ArrayList<>();
                for (GroupDefinition group : applicationDefinition.groups) {
                    if (group.name != null && !documentumClient.exists("GROUP", group.name)) {
                        plan.groups.add(group);
                    }
                }
            }

            if (applicationDefinition.acls != null) {
                plan.acls = new ArrayList<>();
                for (ACLDefinition acl : applicationDefinition.acls) {
                    if (acl.name != null && !documentumClient.exists("ACL", acl.name)) {
                        plan.acls.add(acl);
                    }
                }
            }

            if (applicationDefinition.cabinet != null && applicationDefinition.cabinet.name != null && !applicationDefinition.cabinet.name.trim().isEmpty()) {
                String cabName = applicationDefinition.cabinet.name.trim();
                String cabPath = cabName.startsWith("/") ? cabName : "/" + cabName;
                if (!documentumClient.exists("CABINET", cabPath)) {
                    plan.cabinet = applicationDefinition.cabinet;
                }
            }

            if (applicationDefinition.folders != null) {
                plan.folders = new ArrayList<>();
                for (FolderDefinition folder : applicationDefinition.folders) {
                    if (folder.path != null && !documentumClient.exists("FOLDER", folder.path)) {
                        plan.folders.add(folder);
                    }
                }
            }

            if (applicationDefinition.picklists != null) {
                plan.picklists = new ArrayList<>();
                for (PicklistDefinition picklist : applicationDefinition.picklists) {
                    if (picklist.name != null && !documentumClient.exists("PICKLIST", picklist.name)) {
                        plan.picklists.add(picklist);
                    }
                }
            }

            if (applicationDefinition.types != null) {
                plan.types = new ArrayList<>();
                for (TypeDefinition type : applicationDefinition.types) {
                    if (type.name != null && !documentumClient.exists("TYPE", type.name)) {
                        plan.types.add(type);
                    }
                }
            }

            if (applicationDefinition.aclRules != null) {
                plan.aclRules = new ArrayList<>(applicationDefinition.aclRules);
            }

            validateResponse.plan = plan;
            validateResponse.errors = Collections.emptyList();
        } else {
            validateResponse.valid = false;
            validateResponse.plan = null;
            validateResponse.errors = allErrors;
        }

        return validateResponse; 
    }
}