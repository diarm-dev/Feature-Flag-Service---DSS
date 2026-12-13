package com.ubt.featureflags.business.flags;

public class ArchivedState implements FlagState {
    
    @Override
    public void activate(FeatureFlag flag) {
        throw new IllegalStateTransitionException(getName(), "activate");
    }

    @Override
    public void disable(FeatureFlag flag) {
        throw new IllegalStateTransitionException(getName(), "disable");
    }

    @Override
    public void archive(FeatureFlag flag) {
        throw new IllegalStateTransitionException(getName(), "archive");
    }

    @Override
    public boolean isEvaluable() {
        return false;
    }

    @Override
    public String getName() {
        return "ARCHIVED";
    }
}