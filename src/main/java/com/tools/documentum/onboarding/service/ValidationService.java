
package com.tools.documentum.onboarding.service;

import org.springframework.stereotype.Service; 
import java.util.*;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ValidateResponse; 

/**
 * JSON schema validity
Duplicate group names
Duplicate ACL names
Duplicate type names
Duplicate picklist names
Referenced ACLs exist
Referenced groups exist
Referenced picklists exist
Referenced supertypes exist
Cabinet naming standards
Folder hierarchy validity
ACL Rule references are valid
 * ValidationService
 */

@Service 
public class ValidationService{ 
    
    public ValidateResponse validate(ApplicationDefinition applicationDefinition){ 
        ValidateResponse validateResponse=new ValidateResponse(); 

        /**
         * Business Logic
         * validator java package
         * Group Validator
         * ACL Validator
         */

        validateResponse.isValid=true; 
        validateResponse.applyPlan=List.of("GROUPS","ACLS","CABINET","PICKLISTS","TYPES"); 
        return validateResponse; 
    }
}