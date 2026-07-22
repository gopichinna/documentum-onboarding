package com.tools.documentum.onboarding.handler;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.TypeDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.mockito.Mockito.*;

public class TypeHandlerTest {

    private DocumentumClient documentumClient;
    private TypeHandler typeHandler;

    @BeforeEach
    public void setUp() {
        documentumClient = mock(DocumentumClient.class);
        typeHandler = new TypeHandler(documentumClient);
    }

    @Test
    public void testApplyWithTypes() {
        ApplicationDefinition definition = new ApplicationDefinition();
        TypeDefinition type = new TypeDefinition();
        type.name = "tracs_document";
        definition.types = Arrays.asList(type);

        typeHandler.apply(definition);

        verify(documentumClient, times(1)).createType(type);
    }

    @Test
    public void testApplyWithNullTypes() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.types = null;

        typeHandler.apply(definition);

        verify(documentumClient, never()).createType(any());
    }
}
