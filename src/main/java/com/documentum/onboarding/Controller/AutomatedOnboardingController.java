package com.documentum.onboarding.Controller;
import com.documentum.onboarding.Model.*;
import com.documentum.onboarding.Service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AutomatedOnboardingController {

    private final OnboardingValidationService validationService;
    private final OnboardingExecutionService executionService;

    public AutomatedOnboardingController(OnboardingValidationService validationService, OnboardingExecutionService executionService) {
        this.validationService = validationService;
        this.executionService = executionService;
    }

    // --- Endpoint 1 (Matching Image 1) ---
    @PostMapping("/api/onboard/validate")
    public ResponseEntity<ValidationPlanResponse> validateAndPlan(@RequestBody OnboardingBlueprint blueprint) {
        
        ValidationPlanResponse planResponse = validationService.generatePlan(blueprint);
        
        if (!planResponse.isValid()) {
            return ResponseEntity.badRequest().body(planResponse);
        }
        
        return ResponseEntity.ok(planResponse);
    }

    // --- Endpoint 2 (Matching Image 2) ---
    @PostMapping("/api/onboard/apply")
    public ResponseEntity<ExecutionStatusResponse> applyPlan(@RequestBody ValidationPlanResponse planRequest) {
        
        ExecutionStatusResponse executionResult = executionService.executePlan(planRequest);
        
        if (executionResult.getStatus().startsWith("FAILURE")) {
            return ResponseEntity.badRequest().body(executionResult);
        }
        
        return ResponseEntity.ok(executionResult);
    }
}
