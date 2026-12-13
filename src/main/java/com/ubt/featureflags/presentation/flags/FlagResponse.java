package com.ubt.featureflags.presentation.flags;

import java.time.LocalDateTime;
import java.util.List;

import com.ubt.featureflags.business.flags.FeatureFlag;

public record FlagResponse (
    String key,
    String name,
    String description,
    String state,
    LocalDateTime createdAt,
    String createdBy,
    List<VariationItem> variations
) {

    public record VariationItem(String key, String value) {

    }

    public static FlagResponse from(FeatureFlag flag) {
        List<VariationItem> variations = flag.getVariations().stream().map(v -> new VariationItem(v.getKey(), v.getValue())).toList();
    return new FlagResponse(flag.getKey(), flag.getName(), flag.getDescription(), flag.getState().getName(), flag.getCreatedAt(), flag.getCreatedBy(), variations);
    }
}