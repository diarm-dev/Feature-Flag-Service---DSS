package com.ubt.featureflags.business.flags;

public class Environment {
    
    private final String key;
    private final String name;
    private final boolean production;

    public Environment(String key, String name, boolean production) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Key i ambientit nuk mund te jete bosh");
        }

        this.key = key;
        this.name = name;
        this.production = production;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public boolean isProduction() {
        return production;
    }
}