package com.tools.documentum.onboarding.handler;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.CabinetInfo;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

public class CabinetHandlerTest {

    private DocumentumClient documentumClient;
    private CabinetHandler cabinetHandler;

    @BeforeEach
    public void setUp() {
        documentumClient = mock(DocumentumClient.class);
        cabinetHandler = new CabinetHandler(documentumClient);
    }

    @Test
    public void testApplyWithCabinetName() {
        ApplicationDefinition definition = new ApplicationDefinition();
        CabinetInfo cabinetInfo = new CabinetInfo();
        cabinetInfo.name = "MY_CABINET";
        definition.cabinet = cabinetInfo;

        cabinetHandler.apply(definition);

        verify(documentumClient, times(1)).createCabinet("MY_CABINET");
    }

    @Test
    public void testApplyWithNullCabinet() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.cabinet = null;

        cabinetHandler.apply(definition);

        verify(documentumClient, never()).createCabinet(anyString());
    }

    @Test
    public void testApplyWithNullCabinetName() {
        ApplicationDefinition definition = new ApplicationDefinition();
        CabinetInfo cabinetInfo = new CabinetInfo();
        cabinetInfo.name = null;
        definition.cabinet = cabinetInfo;

        cabinetHandler.apply(definition);

        verify(documentumClient, never()).createCabinet(anyString());
    }

    @Test
    public void testApplyWhenCabinetAlreadyExists() {
        ApplicationDefinition definition = new ApplicationDefinition();
        CabinetInfo cabinetInfo = new CabinetInfo();
        cabinetInfo.name = "MY_CABINET";
        definition.cabinet = cabinetInfo;

        when(documentumClient.exists("CABINET", "MY_CABINET")).thenReturn(true);

        cabinetHandler.apply(definition);

        verify(documentumClient, never()).createCabinet(anyString());
    }
}
