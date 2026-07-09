package com.documentum.onboarding.Service;
import com.documentum.onboarding.Model.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;


@Service
public class OnboardingValidationService {

    public ValidationPlanResponse generatePlan(OnboardingBlueprint blueprint) {
        List<String> plannedActions = new ArrayList<>();
        ValidationPlanResponse response = new ValidationPlanResponse();

        // Draft Validation Logic: Check for structural issues in the blueprint
        if (blueprint.getCabinetName() == null || !blueprint.getCabinetName().startsWith("/")) {
            response.setValid(false);
            return response; // Exit early if structural issues exist
        }
        
        if (blueprint.getGroups() != null) {
            for (String group : blueprint.getGroups()) {
                plannedActions.add("CREATE_GROUP " + group);
            }
        }

        if (blueprint.getAclName() != null) {
            plannedActions.add("CREATE_ACL " + blueprint.getAclName());
        }

        plannedActions.add("CREATE_CABINET " + blueprint.getCabinetName());

        if (blueprint.getDocumentTypePrefix() != null) {
            plannedActions.add("CREATE_TYPE " + blueprint.getDocumentTypePrefix() + "_document");
        }

        response.setValid(true);
        response.setPlan(plannedActions);
        return response;
    }
}