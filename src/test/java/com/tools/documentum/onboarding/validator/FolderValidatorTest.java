package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.CabinetInfo;
import com.tools.documentum.onboarding.dto.FolderDefinition;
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
public class FolderValidatorTest {

    @Mock
    private DocumentumClient documentumClient;

    private FolderValidator folderValidator;

    @BeforeEach
    public void setUp() {
        folderValidator = new FolderValidator(documentumClient);
    }

    private ApplicationDefinition createDefinition(String cabinetName, String... folderPaths) {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = new CabinetInfo();
        definition.cabinet.name = cabinetName;

        definition.folders = new ArrayList<>();
        for (String path : folderPaths) {
            FolderDefinition folder = new FolderDefinition();
            folder.path = path;
            definition.folders.add(folder);
        }
        return definition;
    }

    @Test
    public void testFoldersNullOrEmpty() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.folders = null;
        List<String> errors = folderValidator.validate(definition);
        assertTrue(errors.isEmpty());

        definition.folders = new ArrayList<>();
        errors = folderValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testFolderPathNullOrEmpty() {
        ApplicationDefinition definition = createDefinition("TRACS", (String) null);
        List<String> errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Folder path cannot be null or empty"));

        definition = createDefinition("TRACS", "   ");
        errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Folder path cannot be null or empty"));
    }

    @Test
    public void testFolderPathDoesNotStartWithSlash() {
        ApplicationDefinition definition = createDefinition("TRACS", "TRACS/Incoming");
        List<String> errors = folderValidator.validate(definition);
        assertEquals(2, errors.size()); // Starts with / and inside cabinet error
        assertTrue(errors.get(0).contains("must start with '/'"));
    }

    @Test
    public void testFolderPathNotInCabinet() {
        ApplicationDefinition definition = createDefinition("TRACS", "/OTHER/Incoming");
        List<String> errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("must be inside the defined cabinet"));
    }

    @Test
    public void testFolderNamingStandardsValid() {
        ApplicationDefinition definition = createDefinition("TRACS", "/TRACS/Incoming_Docs-1&2");
        when(documentumClient.exists("FOLDER", "/TRACS/Incoming_Docs-1&2")).thenReturn(false);

        List<String> errors = folderValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testFolderNamingStandardsInvalid() {
        // Space in folder name
        ApplicationDefinition definition = createDefinition("TRACS", "/TRACS/Incoming Docs");
        List<String> errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));

        // Special character '@'
        definition = createDefinition("TRACS", "/TRACS/Incoming@Docs");
        errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));
    }

    @Test
    public void testFolderPathEmptyComponents() {
        // Double slash in path
        ApplicationDefinition definition = createDefinition("TRACS", "/TRACS//Incoming");
        List<String> errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("contains empty path components"));
    }

    @Test
    public void testFolderExistsInDocbase() {
        ApplicationDefinition definition = createDefinition("TRACS", "/TRACS/Incoming");
        when(documentumClient.exists("FOLDER", "/TRACS/Incoming")).thenReturn(true);

        List<String> errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("already exists in the Docbase"));
    }

    @Test
    public void testFolderCheckThrowsException() {
        ApplicationDefinition definition = createDefinition("TRACS", "/TRACS/Incoming");
        when(documentumClient.exists("FOLDER", "/TRACS/Incoming")).thenThrow(new RuntimeException("Docbroker error"));

        List<String> errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Error verifying folder existence in Docbase"));
        assertTrue(errors.get(0).contains("Docbroker error"));
    }

    @Test
    public void testFolderComponentLengthExceeded() {
        String longComponent = "a".repeat(256);
        ApplicationDefinition definition = createDefinition("TRACS", "/TRACS/" + longComponent);

        List<String> errors = folderValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("exceeds maximum allowed length of 255 characters"));
    }
}
