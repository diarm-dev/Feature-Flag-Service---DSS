package com.ubt.featureflags.business.flags;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class ConfigurationSnapshot {
    
    private final boolean enabled;
    private final String defaultVariationKey;
    private final int version;

    public ConfigurationSnapshot(boolean enabled, String defaultVariationKey, int version) {
        this.enabled = enabled;
        this.defaultVariationKey = defaultVariationKey;
        this.version = version;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getDefaultVariationKey() { 
        return defaultVariationKey; 
    }

    public int getVersion() {
        return version;
    }

    @Override
    public String toString() {
        return "enabled=" + enabled
                + ";defaultVariationKey=" + (defaultVariationKey == null ? "" : defaultVariationKey) 
                + ";version=" + version;
    }

    public static ConfigurationSnapshot parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Snapshot-i eshte bosh");
        }
        Map<String, String> values = new HashMap<>();
        for (String part : text.split(";")) {
            String[] keyValue = part.split("=", 2);
            if (keyValue.length == 2) {
                values.put(keyValue[0].trim(), keyValue[1].trim());
            }
        }
        if (!values.containsKey("enabled") || !values.containsKey("version")) {
            throw new IllegalArgumentException("Snapshot i pavlefshem: " + text);
        }
        String defaultKey = values.getOrDefault("Default Variation Key", "");
        try {
            return new ConfigurationSnapshot(
                Boolean.parseBoolean(values.get("enabled")),
                defaultKey.isEmpty() ? null : defaultKey,
                Integer.parseInt(values.get("version"))
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Snapshoti i pavlefshem: " + text, e);
        }
    }

    @Override 
    public boolean equals(Object o) {
        if (this == o) return true;

        if (!(o instanceof ConfigurationSnapshot other)) return false;
        return enabled == other.enabled
                        && version == other.version
                        && Objects.equals(defaultVariationKey, other.defaultVariationKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enabled, defaultVariationKey, version);
    }
}