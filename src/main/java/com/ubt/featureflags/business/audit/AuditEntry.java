package com.ubt.featureflags.business.audit;

import com.ubt.featureflags.business.flags.ChangeAction;

import java.time.Instant;

/**
 * Nje regjistrim i pandryshueshem i nje ndryshimi te Feature Flag-ut (klasa AuditEntry e modelit konceptual).
 * Te gjitha atributet jane final dhe klasa nuk ka metoda set (DDD 3.1.3.3, States).
 */
public final class AuditEntry {

    /** Ambienti qe perdoret per ndryshimet e flag-ut qe nuk i perkasin nje ambienti te vetem (p.sh. ACTIVATED). */
    public static final String ALL_ENVIRONMENTS = "*";

    private final long id;
    private final String flagKey;
    private final String environmentKey;
    private final ChangeAction action;
    private final String actor;
    private final Instant timestamp;
    private final int version;
    private final String oldValue;
    private final String newValue;

    /** Konstruktori i DDD-se (3.2.3.3): id mbetet 0 deri sa ta caktoje databaza. */
    public AuditEntry(String flagKey, String environmentKey, ChangeAction action, String actor,
                      Instant timestamp, int version, String oldValue, String newValue) {
        this(0L, flagKey, environmentKey, action, actor, timestamp, version, oldValue, newValue);
    }

    /** Perdoret nga shtresa e te dhenave per te rindertuar nje AuditEntry te ruajtur. */
    public AuditEntry(long id, String flagKey, String environmentKey, ChangeAction action, String actor,
                      Instant timestamp, int version, String oldValue, String newValue) {
        this.id = id;
        this.flagKey = requireText(flagKey, "flagKey");
        this.environmentKey = requireText(environmentKey, "environmentKey");
        this.action = requireNonNull(action, "action");
        this.actor = requireText(actor, "actor");
        this.timestamp = requireNonNull(timestamp, "timestamp");
        if (version < 1) {
            throw new IllegalArgumentException("version must be >= 1");
        }
        this.version = version;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        return value;
    }

    private static <T> T requireNonNull(T value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
        return value;
    }

    public long getId() {
        return id;
    }

    public String getFlagKey() {
        return flagKey;
    }

    public String getEnvironmentKey() {
        return environmentKey;
    }

    public ChangeAction getAction() {
        return action;
    }

    public String getActor() {
        return actor;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public int getVersion() {
        return version;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    @Override
    public String toString() {
        return "AuditEntry{" + flagKey + "/" + environmentKey + " v" + version + " " + action + " by " + actor + "}";
    }
}
