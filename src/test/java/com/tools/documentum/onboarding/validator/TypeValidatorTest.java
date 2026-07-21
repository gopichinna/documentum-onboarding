package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.TypeDefinition;
import com.tools.documentum.onboarding.dto.AttributeDefinition;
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
public class TypeValidatorTest {

    @Mock
    private DocumentumClient documentumClient;

    private TypeValidator typeValidator;

    @BeforeEach
    public void setUp() {
        typeValidator = new TypeValidator(documentumClient);
    }

    private ApplicationDefinition createDefinition(String typeName, String supertype, String... attributeNames) {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.types = new ArrayList<>();

        TypeDefinition type = new TypeDefinition();
        type.name = typeName;
        type.supertype = supertype;
        type.attributes = new ArrayList<>();

        for (String attrName : attributeNames) {
            AttributeDefinition attr = new AttributeDefinition();
            attr.name = attrName;
            attr.mandatory = false;
            type.attributes.add(attr);
        }

        definition.types.add(type);
        return definition;
    }

    @Test
    public void testTypesNullOrEmpty() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.types = null;
        List<String> errors = typeValidator.validate(definition);
        assertTrue(errors.isEmpty());

        definition.types = new ArrayList<>();
        errors = typeValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testTypeNameNullOrEmpty() {
        ApplicationDefinition definition = createDefinition(null, "dm_document");
        List<String> errors = typeValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Type name cannot be null or empty"));
    }

    @Test
    public void testTypeNameNamingStandards() {
        lenient().when(documentumClient.exists("TYPE", "dm_document")).thenReturn(true);

        // Uppercase not allowed
        ApplicationDefinition definition = createDefinition("Tracs_Document", "dm_document");
        List<String> errors = typeValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));

        // Spaces/Hyphens not allowed
        definition = createDefinition("tracs-document", "dm_document");
        errors = typeValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));
    }

    @Test
    public void testSupertypeNullOrEmpty() {
        ApplicationDefinition definition = createDefinition("tracs_document", null);
        List<String> errors = typeValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Supertype for type 'tracs_document' cannot be null or empty"));
    }

    @Test
    public void testSupertypeDoesNotExistInDocbase() {
        ApplicationDefinition definition = createDefinition("tracs_document", "invalid_supertype");
        when(documentumClient.exists("TYPE", "invalid_supertype")).thenReturn(false);

        List<String> errors = typeValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not exist in the Docbase"));
    }

    @Test
    public void testTypeAlreadyExistsInDocbase() {
        ApplicationDefinition definition = createDefinition("tracs_document", "dm_document");
        when(documentumClient.exists("TYPE", "dm_document")).thenReturn(true);
        when(documentumClient.exists("TYPE", "tracs_document")).thenReturn(true);

        List<String> errors = typeValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("already exists in the Docbase"));
    }

    @Test
    public void testAttributeNamingStandards() {
        ApplicationDefinition definition = createDefinition("tracs_document", "dm_document", "Attr_Name", "attr-name");
        when(documentumClient.exists("TYPE", "dm_document")).thenReturn(true);
        when(documentumClient.exists("TYPE", "tracs_document")).thenReturn(false);

        List<String> errors = typeValidator.validate(definition);
        assertEquals(2, errors.size());
        assertTrue(errors.get(0).contains("Attribute name 'Attr_Name' in type 'tracs_document' does not meet naming standards"));
        assertTrue(errors.get(1).contains("Attribute name 'attr-name' in type 'tracs_document' does not meet naming standards"));
    }

    @Test
    public void testAttributeMandatoryValidation() {
        ApplicationDefinition definition = createDefinition("tracs_document", "dm_document", "attr_name");
        AttributeDefinition attr = definition.types.get(0).attributes.get(0);
        attr.mandatory = null;

        when(documentumClient.exists("TYPE", "dm_document")).thenReturn(true);
        when(documentumClient.exists("TYPE", "tracs_document")).thenReturn(false);

        List<String> errors = typeValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("must have a mandatory flag specified"));
    }

    @Test
    public void testSupertypeCheckExceptionHandling() {
        ApplicationDefinition definition = createDefinition("tracs_document", "dm_document");
        when(documentumClient.exists("TYPE", "dm_document")).thenThrow(new RuntimeException("Docbroker failure"));

        List<String> errors = typeValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Error verifying supertype existence in Docbase"));
    }

    @Test
    public void testTypeNameLengthExceeded() {
        // 43 characters long name (> 32)
        ApplicationDefinition definition = createDefinition("this_type_name_is_longer_than_32_characters", "dm_document");
        List<String> errors = typeValidator.validate(definition);
        assertTrue(errors.stream().anyMatch(e -> e.contains("exceeds maximum allowed length of 32 characters")));
    }

    @Test
    public void testAttributeNameLengthExceeded() {
        ApplicationDefinition definition = createDefinition("tracs_doc", "dm_document");
        when(documentumClient.exists("TYPE", "dm_document")).thenReturn(true);
        when(documentumClient.exists("TYPE", "tracs_doc")).thenReturn(false);

        AttributeDefinition attr = new AttributeDefinition();
        attr.name = "this_attribute_name_is_longer_than_32_characters";
        attr.mandatory = true;
        definition.types.get(0).attributes = List.of(attr);

        List<String> errors = typeValidator.validate(definition);
        assertTrue(errors.stream().anyMatch(e -> e.contains("exceeds maximum allowed length of 32 characters")));
    }
}
