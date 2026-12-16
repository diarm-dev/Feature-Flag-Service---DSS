package com.ubt.featureflags.presentation.flags;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** JSON per shtimin e nje variacioni: {"key": "on", "value": "true"} */
public record VariationRequest(
        @NotBlank String key,
        @NotNull String value) {
}