package com.ubt.featureflags.business.flags;

import java.time.LocalDateTime;

public class FlagConfiguration {
    
    private final String flagKey;
    private final String environmentKey;
    private boolean enabled;
    private String defaultVariationKey;
    private int version;
    private LocalDateTime updatedAt;

    public FlagConfiguration(String flagKey, String environmentKey, boolean enabled, String defaultVariationKey, int version, LocalDateTime updatedAt) {
        this.flagKey = flagKey;
        this.environmentKey = environmentKey;
        this.enabled = enabled;
        this.defaultVariationKey = defaultVariationKey;
        this.version = version;
        this.updatedAt = updatedAt;
    }

    public void update(boolean enabled, String defaultVariationKey) {
        this.enabled = enabled;
        this.defaultVariationKey = defaultVariationKey;
    }

    public void incrementVersion() {
        this.version++;
        this.updatedAt = LocalDateTime.now();
    }

    public ConfigurationSnapshot toSnapshot() {
        return new ConfigurationSnapshot(enabled, defaultVariationKey, version);
    }

    public void restore(ConfigurationSnapshot snapshot) {
        this.enabled = snapshot.isEnabled();
        this.defaultVariationKey = snapshot.getDefaultVariationKey();
    }                              

    public String getFlagKey() {
        return flagKey;
    }

    public String getEnvironmentKey() { 
        return environmentKey; 
    }

    public boolean isEnabled() { 
        return enabled; 
    }

    public String getDefaultVariationKey() { 
        return defaultVariationKey; 
    }

    public int getVersion() { 
        return version; 
    }

    public LocalDateTime getUpdatedAt() { 
        return updatedAt; 
    }
}
