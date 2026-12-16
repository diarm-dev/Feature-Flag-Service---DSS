package com.ubt.featureflags.business.flags;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FeatureFlag {
    private final String key;
    private final String name;
    private final String description;
    private FlagState state;
    private final LocalDateTime createdAt;
    private final String createdBy;
    private final List<Variation> variations = new ArrayList<>();

    public FeatureFlag(String key, String name, String description, String createdBy) {
        this(key, name, description, new DraftState(), LocalDateTime.now(), createdBy, List.of());
    }

    public FeatureFlag(String key, String name, String description, FlagState state,
                       LocalDateTime createdAt, String createdBy, List<Variation> variations) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Key i flag-ut nuk mund te jete bosh");
        }
        this.key = key;
        this.name = name;
        this.description = description;
        this.state = state;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.variations.addAll(variations);
    }

    public void activate() {
        state.activate(this);
    }

    public void disable() { 
        state.disable(this); 
    }

    public void archive() { 
        state.archive(this); 
    }

    void changeState(FlagState newState) {
        this.state = newState;
    }

      public void addVariation(Variation variation) {
        if (state instanceof ArchivedState) {
            throw new IllegalStateTransitionException(state.getName(), "addVariation");
        }
        if (getVariation(variation.getKey()) != null) {
            throw new IllegalArgumentException("Variacioni '" + variation.getKey() + "' ekziston tashme");
        }
        variations.add(variation);
    }

    public Variation getVariation(String variationKey) {
        return variations.stream()
                .filter(v -> v.getKey().equals(variationKey))
                .findFirst()
                .orElse(null);
    }

    public boolean isEvaluable() { return state.isEvaluable(); }

    public String getKey() { 
        return key; 
    }
    public String getName() { 
        return name; 
    }

    public String getDescription() { 
        return description; 
    }

    public FlagState getState() { 
        return state; 
    }

    public LocalDateTime getCreatedAt() { 
        return createdAt; 
    }

    public String getCreatedBy() { 
        return createdBy; 
    }

    public List<Variation> getVariations() { 
        return Collections.unmodifiableList(variations); 
    }
}