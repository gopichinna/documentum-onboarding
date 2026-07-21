package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ACLDefinition;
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
public class AclValidatorTest {

    @Mock
    private DocumentumClient documentumClient;

    private AclValidator aclValidator;

    @BeforeEach
    public void setUp() {
        aclValidator = new AclValidator(documentumClient);
    }

    private ApplicationDefinition createDefinition(String... aclNames) {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.acls = new ArrayList<>();
        for (String name : aclNames) {
            ACLDefinition acl = new ACLDefinition();
            acl.name = name;
            definition.acls.add(acl);
        }
        return definition;
    }

    @Test
    public void testAclsNullOrEmpty() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.acls = null;
        List<String> errors = aclValidator.validate(definition);
        assertTrue(errors.isEmpty());

        definition.acls = new ArrayList<>();
        errors = aclValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testAclNameNullOrEmpty() {
        ApplicationDefinition definition = createDefinition((String) null);
        List<String> errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("ACL name cannot be null or empty"));

        definition = createDefinition("   ");
        errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("ACL name cannot be null or empty"));
    }

    @Test
    public void testAclNameDuplicateInInput() {
        ApplicationDefinition definition = createDefinition("TRACS_ACL", "tracs_acl");
        List<String> errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Duplicate ACL name found in input"));
    }

    @Test
    public void testAclNameNamingStandardsValid() {
        ApplicationDefinition definition = createDefinition("TRACS_ACL_123", "tracs_acl");
        when(documentumClient.exists("ACL", "TRACS_ACL_123")).thenReturn(false);
        when(documentumClient.exists("ACL", "tracs_acl")).thenReturn(false);

        List<String> errors = aclValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testAclNameNamingStandardsInvalid() {
        // Hyphen is invalid for ACLs
        ApplicationDefinition definition = createDefinition("TRACS-ACL");
        List<String> errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));

        // Space is invalid
        definition = createDefinition("TRACS ACL");
        errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));

        // Special characters like & are invalid for ACLs
        definition = createDefinition("TRACS_&_ACL");
        errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));
    }

    @Test
    public void testAclExistsInDocbase() {
        ApplicationDefinition definition = createDefinition("TRACS_ACL");
        when(documentumClient.exists("ACL", "TRACS_ACL")).thenReturn(true);

        List<String> errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("already exists in the Docbase"));
    }

    @Test
    public void testAclCheckThrowsException() {
        ApplicationDefinition definition = createDefinition("TRACS_ACL");
        when(documentumClient.exists("ACL", "TRACS_ACL")).thenThrow(new RuntimeException("Docbroker connection failed"));

        List<String> errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Error verifying ACL existence in Docbase"));
        assertTrue(errors.get(0).contains("Docbroker connection failed"));
    }

    @Test
    public void testAclNameLengthExceeded() {
        // 41 characters long name (> 32)
        ApplicationDefinition definition = createDefinition("THIS_ACL_NAME_IS_LONGER_THAN_32_CHARACTERS");
        List<String> errors = aclValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("exceeds maximum allowed length of 32 characters"));
    }
}
