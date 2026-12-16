package com.ubt.featureflags.business.flags;

public class ActiveState implements FlagState {
    
    @Override
    public void activate(FeatureFlag flag) {
        throw new IllegalStateTransitionException(getName(), "activate");
    }

    @Override
    public void disable(FeatureFlag flag) {
        flag.changeState(new DisabledState());
    }

    @Override
    public void archive(FeatureFlag flag) {
        flag.changeState(new ArchivedState());
    }

    @Override
    public boolean isEvaluable() {
        return true;
    }
    
    @Override
    public String getName() {
        return "ACTIVE";
    }
}