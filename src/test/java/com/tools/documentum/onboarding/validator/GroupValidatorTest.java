package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.GroupDefinition;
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
public class GroupValidatorTest {

    @Mock
    private DocumentumClient documentumClient;

    private GroupValidator groupValidator;

    @BeforeEach
    public void setUp() {
        groupValidator = new GroupValidator(documentumClient);
    }

    private ApplicationDefinition createDefinition(String... groupNames) {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.groups = new ArrayList<>();
        for (String name : groupNames) {
            GroupDefinition group = new GroupDefinition();
            group.name = name;
            definition.groups.add(group);
        }
        return definition;
    }

    @Test
    public void testGroupsNullOrEmpty() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.groups = null;
        List<String> errors = groupValidator.validate(definition);
        assertTrue(errors.isEmpty());

        definition.groups = new ArrayList<>();
        errors = groupValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testGroupNameNullOrEmpty() {
        ApplicationDefinition definition = createDefinition((String) null);
        List<String> errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Group name cannot be null or empty"));

        definition = createDefinition("   ");
        errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Group name cannot be null or empty"));
    }

    @Test
    public void testGroupNameDuplicateInInput() {
        ApplicationDefinition definition = createDefinition("TRACS_ADMIN", "tracs_admin");
        List<String> errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Duplicate group name found in input"));
    }

    @Test
    public void testGroupNameNamingStandardsValid() {
        ApplicationDefinition definition = createDefinition("TRACS_ADMIN_123", "tracs_user");
        when(documentumClient.exists("GROUP", "TRACS_ADMIN_123")).thenReturn(false);
        when(documentumClient.exists("GROUP", "tracs_user")).thenReturn(false);

        List<String> errors = groupValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testGroupNameNamingStandardsInvalid() {
        // Hyphen is invalid for groups
        ApplicationDefinition definition = createDefinition("TRACS-ADMIN");
        List<String> errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));

        // Space is invalid
        definition = createDefinition("TRACS ADMIN");
        errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));

        // Special characters like & are invalid for groups
        definition = createDefinition("TRACS_&_ADMIN");
        errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));
    }

    @Test
    public void testGroupExistsInDocbase() {
        ApplicationDefinition definition = createDefinition("TRACS_ADMIN");
        when(documentumClient.exists("GROUP", "TRACS_ADMIN")).thenReturn(true);

        List<String> errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("already exists in the Docbase"));
    }

    @Test
    public void testGroupCheckThrowsException() {
        ApplicationDefinition definition = createDefinition("TRACS_ADMIN");
        when(documentumClient.exists("GROUP", "TRACS_ADMIN")).thenThrow(new RuntimeException("Docbroker connection failed"));

        List<String> errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Error verifying group existence in Docbase"));
        assertTrue(errors.get(0).contains("Docbroker connection failed"));
    }

    @Test
    public void testGroupNameLengthExceeded() {
        // 43 characters long name (> 32)
        ApplicationDefinition definition = createDefinition("THIS_GROUP_NAME_IS_LONGER_THAN_32_CHARACTERS");
        List<String> errors = groupValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("exceeds maximum allowed length of 32 characters"));
    }
}
