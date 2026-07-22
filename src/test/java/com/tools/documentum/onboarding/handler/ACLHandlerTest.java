package com.tools.documentum.onboarding.handler;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ACLDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.mockito.Mockito.*;

public class ACLHandlerTest {

    private DocumentumClient documentumClient;
    private ACLHandler aclHandler;

    @BeforeEach
    public void setUp() {
        documentumClient = mock(DocumentumClient.class);
        aclHandler = new ACLHandler(documentumClient);
    }

    @Test
    public void testApplyWithAcls() {
        ApplicationDefinition definition = new ApplicationDefinition();
        ACLDefinition a1 = new ACLDefinition();
        a1.name = "TRACS_ADMIN_ACL";
        a1.description = "Admin Access Control List";
        ACLDefinition a2 = new ACLDefinition();
        a2.name = "TRACS_USER_ACL";
        a2.description = "User Access Control List";
        definition.acls = Arrays.asList(a1, a2);

        aclHandler.apply(definition);

        verify(documentumClient, times(1)).createAcl("TRACS_ADMIN_ACL", "Admin Access Control List");
        verify(documentumClient, times(1)).createAcl("TRACS_USER_ACL", "User Access Control List");
    }

    @Test
    public void testApplyWithNullAcls() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.acls = null;

        aclHandler.apply(definition);

        verify(documentumClient, never()).createAcl(anyString(), anyString());
    }
}
