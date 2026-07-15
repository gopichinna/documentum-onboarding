package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ApplicationInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ApplicationValidatorTest {

    private ApplicationValidator applicationValidator;

    @BeforeEach
    public void setUp() {
        applicationValidator = new ApplicationValidator();
    }

    @Test
    public void testValidApplication() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.version = "1.0";
        definition.application = new ApplicationInfo();
        definition.application.name = "TRACS";
        definition.application.owner = "Records Team";

        List<String> errors = applicationValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testMissingVersion() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.version = "";
        definition.application = new ApplicationInfo();
        definition.application.name = "TRACS";
        definition.application.owner = "Records Team";

        List<String> errors = applicationValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Application version cannot be null or empty"));
    }

    @Test
    public void testMissingApplicationBlock() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.version = "1.0";
        definition.application = null;

        List<String> errors = applicationValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Application block must be defined"));
    }

    @Test
    public void testMissingAppNameOrOwner() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.version = "1.0";
        definition.application = new ApplicationInfo();
        definition.application.name = null;
        definition.application.owner = "   ";

        List<String> errors = applicationValidator.validate(definition);
        assertEquals(2, errors.size());
        assertTrue(errors.get(0).contains("Application name cannot be null or empty"));
        assertTrue(errors.get(1).contains("Application owner cannot be null or empty"));
    }
}
