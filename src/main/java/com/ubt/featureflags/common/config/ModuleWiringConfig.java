package com.ubt.featureflags.common.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;

import com.ubt.featureflags.business.flags.FlagChangeListener;
import com.ubt.featureflags.business.flags.FlagService;

import jakarta.annotation.PostConstruct;

@Configuration
public class ModuleWiringConfig {

    private final FlagService flagService;
    private final List<FlagChangeListener> listeners;

    public ModuleWiringConfig(FlagService flagService, List<FlagChangeListener> listeners) {
        this.flagService = flagService;
        this.listeners = listeners;
    }

    @PostConstruct
    public void registerListeners() {
        listeners.forEach(flagService::addListener);
    }
}