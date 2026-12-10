package com.ubt.featureflags.presentation.audit;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Trupi i kerkeses POST /flags/{key}/rollback: {"environment": "production", "toVersion": 3}. */
public class RollbackRequest {

    @NotBlank
    private String environment;

    @Min(1)
    private int toVersion;

    public RollbackRequest() {
    }

    public RollbackRequest(String environment, int toVersion) {
        this.environment = environment;
        this.toVersion = toVersion;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public int getToVersion() {
        return toVersion;
    }

    public void setToVersion(int toVersion) {
        this.toVersion = toVersion;
    }
}
