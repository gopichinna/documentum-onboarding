package com.tools.documentum.onboarding.handler;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component; 
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Order(3)
@Component 
public class CabinetHandler implements ApplyHandler{ 
    
    private static final Logger log = LoggerFactory.getLogger(CabinetHandler.class);
    private final DocumentumClient documentumClient;

    public CabinetHandler(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    public void apply(ApplicationDefinition applicationDefinition){
        if (applicationDefinition.cabinet != null && applicationDefinition.cabinet.name != null) {
            if (!documentumClient.exists("CABINET", applicationDefinition.cabinet.name)) {
                documentumClient.createCabinet(applicationDefinition.cabinet.name);
            } else {
                log.info("Cabinet '{}' already exists. Skipping creation.", applicationDefinition.cabinet.name);
            }
        }
    } 
}