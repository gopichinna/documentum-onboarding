package com.tools.documentum.onboarding.api;

import org.springframework.web.bind.annotation.*;

import com.tools.documentum.onboarding.dto.ValidateResponse;
import com.tools.documentum.onboarding.service.ValidationService;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;


@RestController 
@RequestMapping("/api/v1/validate") 

public class ValidateController{ 
    private final ValidationService validationService; 
    
    public ValidateController(ValidationService validationService){
        this.validationService=validationService;
    } 
    
    @PostMapping public ValidateResponse validate(
        @RequestBody ApplicationDefinition applicationDefinition){ 
            return validationService.validate(applicationDefinition);
        } 
    }