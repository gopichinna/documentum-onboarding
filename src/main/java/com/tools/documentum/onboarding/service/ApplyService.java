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
 
 @Service public class ApplyService{ 
    private final List<ApplyHandler> handlers; 
    
    public ApplyService(List<ApplyHandler> handlers){
        this.handlers=handlers;
    } 
    
    public ApplyResponse apply(ApplicationDefinition applicationDefinition){ 
        handlers.forEach(h->h.apply(applicationDefinition)); 

        ApplyResponse applyResponse=new ApplyResponse(); 
        applyResponse.status="SUCCESS"; 
        return applyResponse; 
    }
    }