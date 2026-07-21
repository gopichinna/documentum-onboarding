package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.CabinetInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CabinetValidatorTest {

    @Mock
    private DocumentumClient documentumClient;

    private CabinetValidator cabinetValidator;

    @BeforeEach
    public void setUp() {
        cabinetValidator = new CabinetValidator(documentumClient);
    }

    @Test
    public void testCabinetDefinitionMissing() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = null;

        List<String> errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Cabinet definition is missing"));
    }

    @Test
    public void testCabinetNameNullOrEmpty() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = new CabinetInfo();
        definition.cabinet.name = null;

        List<String> errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Cabinet name cannot be null or empty"));

        definition.cabinet.name = "   ";
        errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Cabinet name cannot be null or empty"));
    }

    @Test
    public void testCabinetNameInvalidCharacters() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = new CabinetInfo();

        // Lowercase letters
        definition.cabinet.name = "Tracs";
        List<String> errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));

        // Alphanumeric with numbers
        definition.cabinet.name = "TRACS123";
        errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));

        // Special characters
        definition.cabinet.name = "TRACS-CAB";
        errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));
    }

    @Test
    public void testCabinetNameExistsInDocbase() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = new CabinetInfo();
        definition.cabinet.name = "TRACS";

        when(documentumClient.exists("CABINET", "/TRACS")).thenReturn(true);

        List<String> errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("already exists in the Docbase"));
        verify(documentumClient, times(1)).exists("CABINET", "/TRACS");
    }

    @Test
    public void testCabinetNameValidAndDoesNotExist() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = new CabinetInfo();
        definition.cabinet.name = "TRACS";

        when(documentumClient.exists("CABINET", "/TRACS")).thenReturn(false);

        List<String> errors = cabinetValidator.validate(definition);
        assertTrue(errors.isEmpty());
        verify(documentumClient, times(1)).exists("CABINET", "/TRACS");
    }

    @Test
    public void testCabinetNameVerificationThrowsException() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = new CabinetInfo();
        definition.cabinet.name = "TRACS";

        when(documentumClient.exists("CABINET", "/TRACS")).thenThrow(new RuntimeException("Docbroker connection failed"));

        List<String> errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Error verifying cabinet existence in Docbase"));
        assertTrue(errors.get(0).contains("Docbroker connection failed"));
        verify(documentumClient, times(1)).exists("CABINET", "/TRACS");
    }

    @Test
    public void testCabinetNameLengthExceeded() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = new CabinetInfo();
        definition.cabinet.name = "A".repeat(256);

        List<String> errors = cabinetValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("exceeds maximum allowed length of 255 characters"));
    }
}

