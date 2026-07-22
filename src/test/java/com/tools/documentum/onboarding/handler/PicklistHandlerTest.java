package com.tools.documentum.onboarding.handler;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.PicklistDefinition;
import com.tools.documentum.onboarding.dto.PicklistValue;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

public class PicklistHandlerTest {

    private DocumentumClient documentumClient;
    private PicklistHandler picklistHandler;

    @BeforeEach
    public void setUp() {
        documentumClient = mock(DocumentumClient.class);
        picklistHandler = new PicklistHandler(documentumClient);
    }

    @Test
    public void testApplyWithPicklists() {
        ApplicationDefinition definition = new ApplicationDefinition();
        PicklistDefinition pl1 = new PicklistDefinition();
        pl1.name = "tracs_document_category";
        
        PicklistValue val1 = new PicklistValue();
        val1.value = "Public";
        val1.display = "Public";
        List<PicklistValue> list = Arrays.asList(val1);
        pl1.data = list;

        definition.picklists = Arrays.asList(pl1);

        picklistHandler.apply(definition);

        verify(documentumClient, times(1)).createPicklist("tracs_document_category", list);
    }

    @Test
    public void testApplyWithNullPicklists() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.picklists = null;

        picklistHandler.apply(definition);

        verify(documentumClient, never()).createPicklist(anyString(), anyList());
    }
}
