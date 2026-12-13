package com.ubt.featureflags.business.flags;

public class Variation {
    
    private final String key;
    private final String value;

    public Variation(String key, String value) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Key i varaiacionit nuk mund te jete bosh");
        }
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }
}