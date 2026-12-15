package com.ubt.featureflags.presentation.evaluation;

import com.ubt.featureflags.business.evaluation.EvaluationContext;
import jakarta.validation.constraints.NotBlank;

import java.util.HashMap;
import java.util.Map;

/**
 * Parametrat e kerkeses GET /api/evaluate. Te dhenat e perdoruesit jane ato te modelit konceptual:
 * identifikuesi, roli dhe shteti. Roli dhe shteti behen atribute te EvaluationContext,
 * qe segmentet i kontrollojne me emrat "role" dhe "country".
 */
public class EvaluationRequest {

    @NotBlank
    private String flagKey;

    @NotBlank
    private String environment;

    @NotBlank
    private String userId;

    private String role;

    private String country;

    public EvaluationContext toContext() {
        Map<String, String> attributes = new HashMap<>();
        if (role != null && !role.isBlank()) {
            attributes.put("role", role);
        }
        if (country != null && !country.isBlank()) {
            attributes.put("country", country);
        }
        return new EvaluationContext(userId, attributes);
    }

    public String getFlagKey() {
        return flagKey;
    }

    public void setFlagKey(String flagKey) {
        this.flagKey = flagKey;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
