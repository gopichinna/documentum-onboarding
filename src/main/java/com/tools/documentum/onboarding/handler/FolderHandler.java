package com.tools.documentum.onboarding.handler;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.FolderDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Order(4)
@Component
public class FolderHandler implements ApplyHandler {
    
    private static final Logger log = LoggerFactory.getLogger(FolderHandler.class);
    private final DocumentumClient documentumClient;

    public FolderHandler(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    @Override
    public void apply(ApplicationDefinition applicationDefinition) {
        if (applicationDefinition.folders != null) {
            for (FolderDefinition folder : applicationDefinition.folders) {
                if (folder.path != null && !folder.path.trim().isEmpty()) {
                    if (!documentumClient.exists("FOLDER", folder.path)) {
                        documentumClient.createFolder(folder.path);
                    } else {
                        log.info("Folder '{}' already exists. Skipping creation.", folder.path);
                    }
                }
            }
        }
    }
}
