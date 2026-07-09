package com.documentum.onboarding.Service;

import com.documentum.onboarding.Model.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OnboardingExecutionService {

    public ExecutionStatusResponse executePlan(ValidationPlanResponse planRequest) {
        ExecutionStatusResponse finalStatus = new ExecutionStatusResponse();
        
        if (!planRequest.isValid() || planRequest.getPlan() == null) {
            finalStatus.setStatus("FAILURE: Plan is invalid or empty.");
            finalStatus.setObjectsCreated(0);
            return finalStatus;
        }

        List<String> actions = planRequest.getPlan();
        int count = 0;

        // Iterating through the plan and parse/execute each command
        for (String actionLine : actions) {
            
            String[] tokens = actionLine.split(" ");
            String command = tokens[0];
            String target = (tokens.length > 1) ? tokens[1] : "";

            switch (command) {
                case "CREATE_GROUP":
                    // We will place real DFC group creation logic here
                    System.out.println("[EXECUTING DFC] Creating group: " + target);
                    count++;
                    break;
                case "CREATE_ACL":
                    // We will place real DFC ACL creation logic here
                    System.out.println("[EXECUTING DQL] Creating ACL: " + target);
                    count++;
                    break;
                case "CREATE_CABINET":
                    // We will place real DFC Cabinet creation logic here
                    System.out.println("[EXECUTING DQL] Creating Cabinet: " + target);
                    count++;
                    break;
                case "CREATE_TYPE":
                    // We will place real DQL Type creation logic here
                    System.out.println("[EXECUTING DQL] Creating Custom Type: " + target);
                    count++;
                    break;
                default:
                    System.out.println("[ERROR] Unknown planned action: " + actionLine);
            }
        }

        finalStatus.setStatus("SUCCESS");
        finalStatus.setObjectsCreated(count);
        return finalStatus;
    }
}