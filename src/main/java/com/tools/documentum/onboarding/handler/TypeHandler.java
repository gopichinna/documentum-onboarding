package com.tools.documentum.onboarding.handler;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;  
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.TypeDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
 
 @Order(6)
 @Component 
 public class TypeHandler implements ApplyHandler{ 
    
    private static final Logger log = LoggerFactory.getLogger(TypeHandler.class);
    private final DocumentumClient documentumClient;

    public TypeHandler(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    public void apply(ApplicationDefinition applicationDefinition){
        if (applicationDefinition.types != null) {
            for (TypeDefinition type : applicationDefinition.types) {
                if (type.name != null && !type.name.trim().isEmpty()) {
                    if (!documentumClient.exists("TYPE", type.name)) {
                        documentumClient.createType(type);
                    } else {
                        log.info("Custom Type '{}' already exists. Skipping creation.", type.name);
                    }
                }
            }
        }
    } 
}