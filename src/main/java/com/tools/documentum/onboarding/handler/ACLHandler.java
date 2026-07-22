package com.tools.documentum.onboarding.handler;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component; 
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ACLDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Order(2)
@Component 
public class ACLHandler implements ApplyHandler{ 
    
    private static final Logger log = LoggerFactory.getLogger(ACLHandler.class);
    private final DocumentumClient documentumClient;

    public ACLHandler(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    public void apply(ApplicationDefinition applicationDefinition){
        if (applicationDefinition.acls != null) {
            for (ACLDefinition acl : applicationDefinition.acls) {
                if (acl.name != null && !acl.name.trim().isEmpty()) {
                    if (!documentumClient.exists("ACL", acl.name)) {
                        documentumClient.createAcl(acl.name, acl.description);
                    } else {
                        log.info("ACL '{}' already exists. Skipping creation.", acl.name);
                    }
                }
            }
        }
    } 
}