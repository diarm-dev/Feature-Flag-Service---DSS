package com.ubt.featureflags.business.flags;

public interface FlagChangeListener {
    void onFlagChanged(FlagChangeEvent event);
}