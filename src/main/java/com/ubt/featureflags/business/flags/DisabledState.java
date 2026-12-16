package com.ubt.featureflags.business.flags;

public class DisabledState implements FlagState {
    
    @Override
    public void activate(FeatureFlag flag) {
        if (flag.getVariations().size() < 2) {
            throw new IllegalStateTransitionException(getName(), "activate (duhet te pakten 2 variacione)");
        } 
        flag.changeState(new ActiveState());
    }

    @Override
    public void disable(FeatureFlag flag) {
        throw new IllegalStateTransitionException(getName(), "disable");
    }

    @Override
    public void archive(FeatureFlag flag) {
        flag.changeState(new ArchivedState());
    }

    @Override
    public boolean isEvaluable() {
        return false;
    }

    @Override
    public String getName() {
        return "DISABLED";
    }
}