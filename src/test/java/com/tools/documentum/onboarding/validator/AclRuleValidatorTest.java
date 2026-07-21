package com.tools.documentum.onboarding.validator;

import com.tools.documentum.onboarding.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AclRuleValidatorTest {

    private AclRuleValidator aclRuleValidator;

    @BeforeEach
    public void setUp() {
        aclRuleValidator = new AclRuleValidator();
    }

    private ApplicationDefinition createBaseDefinition() {
        ApplicationDefinition definition = new ApplicationDefinition();
        
        definition.cabinet = new CabinetInfo();
        definition.cabinet.name = "TRACS";

        definition.folders = new ArrayList<>();
        FolderDefinition folder = new FolderDefinition();
        folder.path = "/TRACS/Active";
        definition.folders.add(folder);

        definition.groups = new ArrayList<>();
        GroupDefinition group = new GroupDefinition();
        group.name = "TRACS_USER";
        definition.groups.add(group);

        definition.acls = new ArrayList<>();
        ACLDefinition acl = new ACLDefinition();
        acl.name = "TRACS_USER_ACL";
        definition.acls.add(acl);

        definition.types = new ArrayList<>();
        TypeDefinition type = new TypeDefinition();
        type.name = "tracs_document";
        definition.types.add(type);

        definition.aclRules = new ArrayList<>();
        return definition;
    }

    @Test
    public void testAclRulesNullOrEmpty() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.aclRules = null;
        List<String> errors = aclRuleValidator.validate(definition);
        assertTrue(errors.isEmpty());

        definition.aclRules = new ArrayList<>();
        errors = aclRuleValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testAclRuleSuccess() {
        ApplicationDefinition definition = createBaseDefinition();
        
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "USER_RULE";
        rule.group = "TRACS_USER";
        rule.acl = "TRACS_USER_ACL";
        rule.targetType = "tracs_document";
        rule.folderPattern = "/TRACS/Active/*";
        
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testAclRuleSuccessWithCabinetAndStandardType() {
        ApplicationDefinition definition = createBaseDefinition();
        
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "ADMIN_RULE";
        rule.group = "TRACS_USER";
        rule.acl = "TRACS_USER_ACL";
        rule.targetType = "dm_document"; // Standard type
        rule.folderPattern = "/TRACS/*"; // Matches cabinet prefix
        
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void testAclRuleInvalidName() {
        ApplicationDefinition definition = createBaseDefinition();
        
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "USER-RULE"; // contains hyphen
        rule.group = "TRACS_USER";
        rule.acl = "TRACS_USER_ACL";
        rule.targetType = "tracs_document";
        rule.folderPattern = "/TRACS/Active/*";
        
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("does not meet naming standards"));
    }

    @Test
    public void testAclRuleReferencesMissingGroup() {
        ApplicationDefinition definition = createBaseDefinition();
        
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "USER_RULE";
        rule.group = "NON_EXISTENT_GROUP";
        rule.acl = "TRACS_USER_ACL";
        rule.targetType = "tracs_document";
        rule.folderPattern = "/TRACS/Active/*";
        
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("references group 'NON_EXISTENT_GROUP' which is not defined in the input"));
    }

    @Test
    public void testAclRuleReferencesMissingAcl() {
        ApplicationDefinition definition = createBaseDefinition();
        
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "USER_RULE";
        rule.group = "TRACS_USER";
        rule.acl = "NON_EXISTENT_ACL";
        rule.targetType = "tracs_document";
        rule.folderPattern = "/TRACS/Active/*";
        
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("references ACL 'NON_EXISTENT_ACL' which is not defined in the input"));
    }

    @Test
    public void testAclRuleReferencesMissingTargetType() {
        ApplicationDefinition definition = createBaseDefinition();
        
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "USER_RULE";
        rule.group = "TRACS_USER";
        rule.acl = "TRACS_USER_ACL";
        rule.targetType = "non_existent_type";
        rule.folderPattern = "/TRACS/Active/*";
        
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("references targetType 'non_existent_type' which is not defined in the input"));
    }

    @Test
    public void testAclRuleFolderPatternNotStartingWithSlash() {
        ApplicationDefinition definition = createBaseDefinition();
        
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "USER_RULE";
        rule.group = "TRACS_USER";
        rule.acl = "TRACS_USER_ACL";
        rule.targetType = "tracs_document";
        rule.folderPattern = "TRACS/Active/*"; // Missing leading slash
        
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertEquals(1, errors.size()); // starts with slash error
        assertTrue(errors.get(0).contains("must start with '/'"));
    }

    @Test
    public void testAclRuleFolderPatternNotMatched() {
        ApplicationDefinition definition = createBaseDefinition();
        
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "USER_RULE";
        rule.group = "TRACS_USER";
        rule.acl = "TRACS_USER_ACL";
        rule.targetType = "tracs_document";
        rule.folderPattern = "/TRACS/NonExistent/*";
        
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("base path '/TRACS/NonExistent' is not defined in the input cabinet or folders"));
    }

    @Test
    public void testAclRuleNameLengthExceeded() {
        ApplicationDefinition definition = createBaseDefinition();
        ACLRuleDefinition rule = new ACLRuleDefinition();
        rule.ruleName = "THIS_ACL_RULE_NAME_IS_LONGER_THAN_32_CHARACTERS";
        rule.group = "TRACS_USER";
        rule.acl = "TRACS_USER_ACL";
        rule.targetType = "tracs_document";
        rule.folderPattern = "/TRACS/Active/*";
        definition.aclRules.add(rule);

        List<String> errors = aclRuleValidator.validate(definition);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("exceeds maximum allowed length of 32 characters"));
    }
}
