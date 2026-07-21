package com.tools.documentum.onboarding.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ValidationUtilsTest {

    @Test
    public void testIsNullOrEmpty() {
        assertTrue(ValidationUtils.isNullOrEmpty(null));
        assertTrue(ValidationUtils.isNullOrEmpty(""));
        assertTrue(ValidationUtils.isNullOrEmpty("   "));
        assertFalse(ValidationUtils.isNullOrEmpty("TRACS"));
    }

    @Test
    public void testMatchesPattern() {
        assertTrue(ValidationUtils.matchesPattern("TRACS_ADMIN", ValidationUtils.GROUP_ACL_RULE_REGEX));
        assertFalse(ValidationUtils.matchesPattern("TRACS-ADMIN", ValidationUtils.GROUP_ACL_RULE_REGEX));
        assertFalse(ValidationUtils.matchesPattern(null, ValidationUtils.GROUP_ACL_RULE_REGEX));
    }

    @Test
    public void testIsLengthValid() {
        assertTrue(ValidationUtils.isLengthValid("TRACS_ADMIN", 32));
        assertTrue(ValidationUtils.isLengthValid("A".repeat(32), 32));
        assertFalse(ValidationUtils.isLengthValid("A".repeat(33), 32));
        assertFalse(ValidationUtils.isLengthValid(null, 32));
    }

    @Test
    public void testConstants() {
        assertEquals(32, ValidationUtils.MAX_GROUP_NAME_LENGTH);
        assertEquals(32, ValidationUtils.MAX_ACL_NAME_LENGTH);
        assertEquals(32, ValidationUtils.MAX_ACL_RULE_NAME_LENGTH);
        assertEquals(32, ValidationUtils.MAX_TYPE_NAME_LENGTH);
        assertEquals(32, ValidationUtils.MAX_ATTRIBUTE_NAME_LENGTH);
        assertEquals(32, ValidationUtils.MAX_PICKLIST_NAME_LENGTH);
        assertEquals(255, ValidationUtils.MAX_CABINET_NAME_LENGTH);
        assertEquals(255, ValidationUtils.MAX_FOLDER_COMPONENT_LENGTH);
    }
}
