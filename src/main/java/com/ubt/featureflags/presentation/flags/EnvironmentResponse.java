package com.ubt.featureflags.presentation.flags;

import com.ubt.featureflags.business.flags.Environment;

public record EnvironmentResponse(
        String key,
        String name,
        boolean production) {

    public static EnvironmentResponse from(Environment e) {
        return new EnvironmentResponse(e.getKey(), e.getName(), e.isProduction());
    }
}