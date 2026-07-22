package com.tools.documentum.onboarding.handler;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component; 

import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.PicklistDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Order(5)
@Component 
public class PicklistHandler implements ApplyHandler{ 
    
    private static final Logger log = LoggerFactory.getLogger(PicklistHandler.class);
    private final DocumentumClient documentumClient;

    public PicklistHandler(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    public void apply(ApplicationDefinition d){
        if (d.picklists != null) {
            for (PicklistDefinition picklist : d.picklists) {
                if (picklist.name != null && !picklist.name.trim().isEmpty()) {
                    if (!documentumClient.exists("PICKLIST", picklist.name)) {
                        documentumClient.createPicklist(picklist.name, picklist.data);
                    } else {
                        log.info("Picklist (Registered Table) '{}' already exists. Skipping creation.", picklist.name);
                    }
                }
            }
        }
    } 
}