package com.tools.documentum.onboarding.handler;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component; 
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.GroupDefinition;
import com.tools.documentum.onboarding.documentum.DocumentumClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Order(1)
@Component 
public class GroupHandler implements ApplyHandler{ 
    
    private static final Logger log = LoggerFactory.getLogger(GroupHandler.class);
    private final DocumentumClient documentumClient;

    public GroupHandler(DocumentumClient documentumClient) {
        this.documentumClient = documentumClient;
    }

    public void apply(ApplicationDefinition applicationDefinition){
        if (applicationDefinition.groups != null) {
            for (GroupDefinition group : applicationDefinition.groups) {
                if (group.name != null && !group.name.trim().isEmpty()) {
                    if (!documentumClient.exists("GROUP", group.name)) {
                        documentumClient.createGroup(group.name, group.description);
                    } else {
                        log.info("Group '{}' already exists. Skipping creation.", group.name);
                    }
                }
            }
        }
    } 
}