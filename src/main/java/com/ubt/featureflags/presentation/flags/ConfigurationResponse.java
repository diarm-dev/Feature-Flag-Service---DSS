package com.ubt.featureflags.presentation.flags;

import java.time.LocalDateTime;

import com.ubt.featureflags.business.flags.FlagConfiguration;

public record ConfigurationResponse(
        String flagKey,
        String environmentKey,
        boolean enabled,
        String defaultVariationKey,
        int version,
        LocalDateTime updatedAt) {

    public static ConfigurationResponse from(FlagConfiguration c) {
        return new ConfigurationResponse(c.getFlagKey(), c.getEnvironmentKey(), c.isEnabled(),
                c.getDefaultVariationKey(), c.getVersion(), c.getUpdatedAt());
    }
}