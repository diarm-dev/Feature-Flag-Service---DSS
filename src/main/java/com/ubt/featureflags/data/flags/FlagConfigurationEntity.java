package com.ubt.featureflags.data.flags;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "flag_configurations", uniqueConstraints = @UniqueConstraint(columnNames = {"flag_key", "environment_key"}))
public class FlagConfigurationEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     @Column(name = "flag_key", nullable = false)
    private String flagKey;

    @Column(name = "environment_key", nullable = false)
    private String environmentKey;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "default_variation_key")
    private String defaultVariationKey;

    @Column(nullable = false)
    private int version;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected FlagConfigurationEntity() {
    }

    public FlagConfigurationEntity(String flagKey, String environmentKey, boolean enabled,
                                   String defaultVariationKey, int version, LocalDateTime updatedAt) {
        this.flagKey = flagKey;
        this.environmentKey = environmentKey;
        this.enabled = enabled;
        this.defaultVariationKey = defaultVariationKey;
        this.version = version;
        this.updatedAt = updatedAt;
    }

    public Long getId() { 
        return id; 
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

    public void setEnabled(boolean enabled) { 
        this.enabled = enabled; 
    }

    public void setDefaultVariationKey(String defaultVariationKey) { 
        this.defaultVariationKey = defaultVariationKey; 
    }

    public void setVersion(int version) { 
        this.version = version; 
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) { 
        this.updatedAt = updatedAt; 
    }
}