package com.tools.documentum.onboarding.api;
import org.springframework.web.bind.annotation.*; 
import com.tools.documentum.onboarding.service.ApplyService; 
import com.tools.documentum.onboarding.dto.*; 

@RestController 
@RequestMapping("/api/v1/apply") 
public class ApplyController{ 
    
    private final ApplyService applyService; 

    public ApplyController(ApplyService applyService){
        this.applyService=applyService;
    }

    @PostMapping 
    public ApplyResponse apply(@RequestBody ApplicationDefinition applicationDefinition){ 
        return applyService.apply(applicationDefinition);
    } 
}