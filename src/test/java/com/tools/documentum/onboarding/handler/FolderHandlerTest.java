package com.tools.documentum.onboarding.handler;

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.FolderDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.mockito.Mockito.*;

public class FolderHandlerTest {

    private DocumentumClient documentumClient;
    private FolderHandler folderHandler;

    @BeforeEach
    public void setUp() {
        documentumClient = mock(DocumentumClient.class);
        folderHandler = new FolderHandler(documentumClient);
    }

    @Test
    public void testApplyWithFolders() {
        ApplicationDefinition definition = new ApplicationDefinition();
        FolderDefinition f1 = new FolderDefinition();
        f1.path = "/TRACS/Incoming";
        FolderDefinition f2 = new FolderDefinition();
        f2.path = "/TRACS/Active";
        definition.folders = Arrays.asList(f1, f2);

        folderHandler.apply(definition);

        verify(documentumClient, times(1)).createFolder("/TRACS/Incoming");
        verify(documentumClient, times(1)).createFolder("/TRACS/Active");
    }

    @Test
    public void testApplyWithNullFolders() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.folders = null;

        folderHandler.apply(definition);

        verify(documentumClient, never()).createFolder(anyString());
    }

    @Test
    public void testApplyWithEmptyFolderPath() {
        ApplicationDefinition definition = new ApplicationDefinition();
        FolderDefinition f1 = new FolderDefinition();
        f1.path = "";
        definition.folders = Arrays.asList(f1);

        folderHandler.apply(definition);

        verify(documentumClient, never()).createFolder(anyString());
    }

    @Test
    public void testApplyWhenFolderAlreadyExists() {
        ApplicationDefinition definition = new ApplicationDefinition();
        FolderDefinition f1 = new FolderDefinition();
        f1.path = "/TRACS/Incoming";
        definition.folders = Arrays.asList(f1);

        when(documentumClient.exists("FOLDER", "/TRACS/Incoming")).thenReturn(true);

        folderHandler.apply(definition);

        verify(documentumClient, never()).createFolder(anyString());
    }
}
