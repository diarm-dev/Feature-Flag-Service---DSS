package com.ubt.featureflags.presentation.flags;

import jakarta.validation.constraints.NotBlank;

public record EnvironmentRequest (
    @NotBlank String key,
    @NotBlank String name,
    boolean production) {
}