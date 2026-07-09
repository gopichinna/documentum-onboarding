package com.documentum.onboarding.Model;

import java.util.List;

public class ValidationPlanResponse {
    private boolean valid;
    private List<String> plan;

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public List<String> getPlan() { return plan; }
    public void setPlan(List<String> plan) { this.plan = plan; }
}