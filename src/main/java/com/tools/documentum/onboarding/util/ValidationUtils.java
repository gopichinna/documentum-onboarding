package com.tools.documentum.onboarding.util;

public final class ValidationUtils {

    // Documentum Type Constants
    public static final String TYPE_CABINET = "CABINET";
    public static final String TYPE_FOLDER = "FOLDER";
    public static final String TYPE_GROUP = "GROUP";
    public static final String TYPE_ACL = "ACL";
    public static final String TYPE_TYPE = "TYPE";
    public static final String TYPE_PICKLIST = "PICKLIST";

    // Regex Constants for naming standards
    public static final String CABINET_REGEX = "^[A-Z]+$";
    public static final String FOLDER_COMPONENT_REGEX = "^[a-zA-Z0-9_\\-&]+$";
    public static final String GROUP_ACL_RULE_REGEX = "^[a-zA-Z0-9_]+$";
    public static final String TYPE_ATTRIBUTE_REGEX = "^[a-z_]+$";

    // Enterprise validation error templates
    public static final String ERROR_ALREADY_EXISTS = "%s '%s' already exists in the Docbase.";
    public static final String ERROR_NULL_OR_EMPTY = "%s cannot be null or empty.";
    public static final String ERROR_NAMING_STANDARDS = "%s '%s' does not meet naming standards (%s).";
    public static final String ERROR_LENGTH_EXCEEDED = "%s '%s' exceeds maximum allowed length of %d characters.";

    // Documentum 24.4 Maximum Length Constants
    public static final int MAX_GROUP_NAME_LENGTH = 32;
    public static final int MAX_ACL_NAME_LENGTH = 32;
    public static final int MAX_ACL_RULE_NAME_LENGTH = 32;
    public static final int MAX_TYPE_NAME_LENGTH = 32;
    public static final int MAX_ATTRIBUTE_NAME_LENGTH = 32;
    public static final int MAX_PICKLIST_NAME_LENGTH = 32;
    public static final int MAX_CABINET_NAME_LENGTH = 255;
    public static final int MAX_FOLDER_COMPONENT_LENGTH = 255;

    private ValidationUtils() {
        // Private constructor to prevent instantiation of utility class
    }

    /**
     * Checks if a string is null, empty, or only contains whitespace.
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Checks if a string matches a given regex pattern.
     */
    public static boolean matchesPattern(String str, String regex) {
        return str != null && str.matches(regex);
    }

    /**
     * Checks if a string does not exceed a maximum length limit.
     */
    public static boolean isLengthValid(String str, int maxLength) {
        return str != null && str.length() <= maxLength;
    }
}
