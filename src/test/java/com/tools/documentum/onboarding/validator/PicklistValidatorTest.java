package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.PicklistDefinition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PicklistValidatorTest {

    @Mock
    private DocumentumClient documentumClient;

    private PicklistValidator picklistValidator;

    @BeforeEach
    public void setUp() {
        picklistValidator = new PicklistValidator(documentumClient);
    }

    private ApplicationDefinition createDefinition(String... picklistNames) {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.picklists = new ArrayList<>();
        for (String name : picklistNames) {
            PicklistDefinition pl = new PicklistDefinition();
            pl.name = name;
            definition.picklists.add(pl);
        }
        return definition;
    }

    @Test
    public void testPicklistsNullOrEmpty() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.picklists = null;
        List<String> errors = picklistValidator.validate(definition);
        assertTrue(errors.isEmpty());

        definition.picklists = new ArrayList<>();
        errors = picklistValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testPicklistNameNullOrEmpty() {
        ApplicationDefinition definition = createDefinition((String) null);
        List<String> errors = picklistValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Picklist name cannot be null or empty"));

        definition = createDefinition("   ");
        errors = picklistValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Picklist name cannot be null or empty"));
    }

    @Test
    public void testPicklistNameDuplicateInInput() {
        ApplicationDefinition definition = createDefinition("tracs_status", "TRACS_STATUS");
        List<String> errors = picklistValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Duplicate picklist name found in input"));
    }

    @Test
    public void testPicklistDoesNotExistInDocbase() {
        ApplicationDefinition definition = createDefinition("tracs_status");
        when(documentumClient.exists("PICKLIST", "tracs_status")).thenReturn(false);

        List<String> errors = picklistValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testPicklistAlreadyExistsInDocbase() {
        ApplicationDefinition definition = createDefinition("tracs_status");
        when(documentumClient.exists("PICKLIST", "tracs_status")).thenReturn(true);

        List<String> errors = picklistValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("already exists in the Docbase"));
    }

    @Test
    public void testPicklistCheckExceptionHandling() {
        ApplicationDefinition definition = createDefinition("tracs_status");
        when(documentumClient.exists("PICKLIST", "tracs_status")).thenThrow(new RuntimeException("Docbroker error"));

        List<String> errors = picklistValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Error verifying picklist existence in Docbase"));
    }

    @Test
    public void testPicklistNameLengthExceeded() {
        // 46 characters long (> 32)
        ApplicationDefinition definition = createDefinition("this_picklist_name_is_longer_than_32_characters");
        List<String> errors = picklistValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("exceeds maximum allowed length of 32 characters"));
    }
}
