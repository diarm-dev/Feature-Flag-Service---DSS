package com.ubt.featureflags.business.evaluation;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * «value» Te dhenat e perdoruesit qe vijne me kerkesen e vleresimit: userId dhe atributet,
 * p.sh. role ose country (modeli konceptual). Nuk ruhet ne baze; perdoret vetem gjate nje vleresimi.
 */
public final class EvaluationContext {

    private final String userId;
    private final Map<String, String> attributes;

    public EvaluationContext(String userId, Map<String, String> attributes) {
        this.userId = userId;
        this.attributes = attributes == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new HashMap<>(attributes));
    }

    public String getUserId() {
        return userId;
    }

    /** Vlera e atributit me kete emer, ose null nese perdoruesi nuk e ka. */
    public String getAttribute(String name) {
        return attributes.get(name);
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }
}
