package com.tools.documentum.onboarding.handler;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.GroupDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.mockito.Mockito.*;

public class GroupHandlerTest {

    private DocumentumClient documentumClient;
    private GroupHandler groupHandler;

    @BeforeEach
    public void setUp() {
        documentumClient = mock(DocumentumClient.class);
        groupHandler = new GroupHandler(documentumClient);
    }

    @Test
    public void testApplyWithGroups() {
        ApplicationDefinition definition = new ApplicationDefinition();
        GroupDefinition g1 = new GroupDefinition();
        g1.name = "TRACS_ADMIN";
        g1.description = "Admin Group";
        GroupDefinition g2 = new GroupDefinition();
        g2.name = "TRACS_USER";
        g2.description = "User Group";
        definition.groups = Arrays.asList(g1, g2);

        groupHandler.apply(definition);

        verify(documentumClient, times(1)).createGroup("TRACS_ADMIN", "Admin Group");
        verify(documentumClient, times(1)).createGroup("TRACS_USER", "User Group");
    }

    @Test
    public void testApplyWithNullGroups() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.groups = null;

        groupHandler.apply(definition);

        verify(documentumClient, never()).createGroup(anyString(), anyString());
    }
}
