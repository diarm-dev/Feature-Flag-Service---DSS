package com.ubt.featureflags.presentation.audit;

import com.ubt.featureflags.business.audit.AuditEntry;

import java.time.Instant;

/** Paraqitja e nje AuditEntry ne pergjigjen JSON. */
public class AuditEntryResponse {

    private final long id;
    private final String flagKey;
    private final String environment;
    private final String action;
    private final String actor;
    private final Instant timestamp;
    private final int version;
    private final String oldValue;
    private final String newValue;

    private AuditEntryResponse(AuditEntry entry) {
        this.id = entry.getId();
        this.flagKey = entry.getFlagKey();
        this.environment = entry.getEnvironmentKey();
        this.action = entry.getAction().name();
        this.actor = entry.getActor();
        this.timestamp = entry.getTimestamp();
        this.version = entry.getVersion();
        this.oldValue = entry.getOldValue();
        this.newValue = entry.getNewValue();
    }

    public static AuditEntryResponse from(AuditEntry entry) {
        return new AuditEntryResponse(entry);
    }

    public long getId() {
        return id;
    }

    public String getFlagKey() {
        return flagKey;
    }

    public String getEnvironment() {
        return environment;
    }

    public String getAction() {
        return action;
    }

    public String getActor() {
        return actor;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public int getVersion() {
        return version;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }
}
