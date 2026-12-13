package com.ubt.featureflags.presentation.flags;

import jakarta.validation.constraints.NotBlank;

public record CreateFlagRequest(
    @NotBlank String key,
    @NotBlank String name,
    String description) {
}