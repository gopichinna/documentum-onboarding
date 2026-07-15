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
}
