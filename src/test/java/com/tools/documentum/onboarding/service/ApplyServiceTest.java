package com.tools.documentum.onboarding.service;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ApplyResponse;
import com.tools.documentum.onboarding.dto.ValidateResponse;
import com.tools.documentum.onboarding.handler.ApplyHandler;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ApplyServiceTest {

    @org.springframework.core.annotation.Order(2)
    static class TransactionalHandlerStub implements ApplyHandler {
        @Override
        public void apply(ApplicationDefinition d) {}
    }

    @org.springframework.core.annotation.Order(6)
    static class StructuralHandlerStub implements ApplyHandler {
        @Override
        public void apply(ApplicationDefinition d) {}
    }

    private ValidationService validationService;
    private DocumentumClient documentumClient;
    private ApplyHandler handler1;
    private ApplyHandler handler2;
    private ApplyService applyService;

    @BeforeEach
    public void setUp() {
        validationService = mock(ValidationService.class);
        documentumClient = mock(DocumentumClient.class);
        handler1 = spy(new TransactionalHandlerStub());
        handler2 = spy(new StructuralHandlerStub());
        
        // Simulating ordered handlers list
        List<ApplyHandler> handlers = Arrays.asList(handler1, handler2);
        applyService = new ApplyService(handlers, validationService, documentumClient);
    }

    @Test
    public void testApplyWhenValidationPasses() {
        ApplicationDefinition definition = new ApplicationDefinition();
        
        ValidateResponse validateResponse = new ValidateResponse();
        validateResponse.valid = true;
        
        when(validationService.validate(definition)).thenReturn(validateResponse);

        ApplyResponse response = applyService.apply(definition);

        assertNotNull(response);
        assertEquals("SUCCESS", response.status);
        assertNull(response.errors);

        // Verify transaction boundaries and execution order:
        // begin -> handler1 (order 2) -> commit -> handler2 (order 6)
        InOrder inOrder = inOrder(documentumClient, handler1, handler2);
        inOrder.verify(documentumClient).beginTransaction();
        inOrder.verify(handler1).apply(definition);
        inOrder.verify(documentumClient).commitTransaction();
        inOrder.verify(handler2).apply(definition);
        
        verify(documentumClient, never()).rollbackTransaction();
    }

    @Test
    public void testApplyWhenValidationFails() {
        ApplicationDefinition definition = new ApplicationDefinition();
        
        ValidateResponse validateResponse = new ValidateResponse();
        validateResponse.valid = false;
        validateResponse.errors = List.of("Invalid element X", "Duplicate element Y");
        
        when(validationService.validate(definition)).thenReturn(validateResponse);

        ApplyResponse response = applyService.apply(definition);

        assertNotNull(response);
        assertEquals("FAILED", response.status);
        assertEquals(2, response.errors.size());
        assertTrue(response.errors.contains("Invalid element X"));
        assertTrue(response.errors.contains("Duplicate element Y"));

        // Verify transaction and handlers were NOT called
        verify(documentumClient, never()).beginTransaction();
        verifyNoInteractions(handler1, handler2);
    }

    @Test
    public void testApplyWhenHandlerThrowsException() {
        ApplicationDefinition definition = new ApplicationDefinition();
        
        ValidateResponse validateResponse = new ValidateResponse();
        validateResponse.valid = true;
        
        when(validationService.validate(definition)).thenReturn(validateResponse);
        doThrow(new RuntimeException("Database error")).when(handler1).apply(definition);

        ApplyResponse response = applyService.apply(definition);

        assertNotNull(response);
        assertEquals("FAILED", response.status);
        assertNotNull(response.errors);
        assertTrue(response.errors.get(0).contains("Apply failed: Database error"));

        // Verify transaction was started and rolled back
        verify(documentumClient, times(1)).beginTransaction();
        verify(documentumClient, never()).commitTransaction();
        verify(documentumClient, times(1)).rollbackTransaction();
    }
}
