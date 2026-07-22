 package com.tools.documentum.onboarding.service;
 import org.springframework.stereotype.Service; 
 import java.util.*; 
 import com.tools.documentum.onboarding.dto.*; 
 import com.tools.documentum.onboarding.handler.*; 

 /**
  * 1. Groups
2. ACLs
3. Cabinet
4. Folder Structure
5. Picklists
6. Types
7. Attributes
8. ACL Rules
9. Audit Record
  * ApplyService
  */
 
 import com.tools.documentum.onboarding.documentum.DocumentumClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service public class ApplyService{ 
    
    private static final Logger log = LoggerFactory.getLogger(ApplyService.class);
    private final List<ApplyHandler> handlers; 
    private final ValidationService validationService;
    private final DocumentumClient documentumClient;
    
    public ApplyService(List<ApplyHandler> handlers, ValidationService validationService, DocumentumClient documentumClient){
        this.handlers=handlers;
        this.validationService=validationService;
        this.documentumClient=documentumClient;
    } 
    
    public ApplyResponse apply(ApplicationDefinition applicationDefinition){ 
        ValidateResponse validateResponse = validationService.validate(applicationDefinition);
        if (!validateResponse.valid) {
            ApplyResponse applyResponse = new ApplyResponse();
            applyResponse.status = "FAILED";
            applyResponse.errors = validateResponse.errors;
            return applyResponse;
        }

        try {
            documentumClient.beginTransaction();

            // 1. Execute core metadata handlers (Order < 5) inside transaction
            for (ApplyHandler handler : handlers) {
                org.springframework.core.annotation.Order order = handler.getClass().getAnnotation(org.springframework.core.annotation.Order.class);
                int orderValue = order != null ? order.value() : Integer.MAX_VALUE;
                if (orderValue < 5) {
                    log.info("Executing transactional handler: {} (Order: {})", handler.getClass().getSimpleName(), orderValue);
                    handler.apply(applicationDefinition);
                }
            }

            documentumClient.commitTransaction();

            // 2. Execute structural schema handlers (Order >= 5) outside transaction
            for (ApplyHandler handler : handlers) {
                org.springframework.core.annotation.Order order = handler.getClass().getAnnotation(org.springframework.core.annotation.Order.class);
                int orderValue = order != null ? order.value() : Integer.MAX_VALUE;
                if (orderValue >= 5) {
                    log.info("Executing non-transactional structural handler: {} (Order: {})", handler.getClass().getSimpleName(), orderValue);
                    handler.apply(applicationDefinition);
                }
            }

            ApplyResponse applyResponse=new ApplyResponse(); 
            applyResponse.status="SUCCESS"; 
            return applyResponse;
        } catch (Exception e) {
            log.error("Failed to apply configuration. Rolling back transaction.", e);
            try {
                documentumClient.rollbackTransaction();
            } catch (Exception re) {
                log.error("Failed to rollback transaction.", re);
            }
            ApplyResponse applyResponse=new ApplyResponse(); 
            applyResponse.status="FAILED"; 
            applyResponse.errors = Collections.singletonList("Apply failed: " + e.getMessage());
            return applyResponse;
        }
    }
}