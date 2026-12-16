package com.ubt.featureflags.business.flags;

public interface FlagState {
    
    void activate(FeatureFlag flag);

    void disable(FeatureFlag flag);

    void archive(FeatureFlag flag);

    boolean isEvaluable();

    String getName();
}