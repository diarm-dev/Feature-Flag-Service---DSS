package com.ubt.featureflags.presentation.flags;

public record ConfigurationRequest (
    boolean enabled,
    String defaultVariationKey 
) {}