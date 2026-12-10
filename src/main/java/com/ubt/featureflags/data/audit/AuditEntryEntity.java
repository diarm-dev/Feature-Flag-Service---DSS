package com.ubt.featureflags.data.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * Rreshti i tabeles audit_entry (DDD 3.2.3.2). Entiteti eshte @Immutable dhe nuk ka metoda set,
 * prandaj Hibernate ekzekuton vetem INSERT dhe SELECT mbi kete tabele.
 */
@Entity
@Immutable
@Table(name = "audit_entry",
        uniqueConstraints = @UniqueConstraint(name = "uk_audit_flag_env_version",
                columnNames = {"flag_key", "environment_key", "version"}),
        indexes = @Index(name = "idx_audit_flag_env", columnList = "flag_key, environment_key"))
public class AuditEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "flag_key", length = 100, nullable = false, updatable = false)
    private String flagKey;

    @Column(name = "environment_key", length = 50, nullable = false, updatable = false)
    private String environmentKey;

    @Column(name = "action", length = 20, nullable = false, updatable = false)
    private String action;

    @Column(name = "actor", length = 100, nullable = false, updatable = false)
    private String actor;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant timestamp;

    @Column(name = "version", nullable = false, updatable = false)
    private int version;

    @Column(name = "old_value", length = 4000, updatable = false)
    private String oldValue;

    @Column(name = "new_value", length = 4000, updatable = false)
    private String newValue;

    /** Kerkohet nga JPA. */
    protected AuditEntryEntity() {
    }

    public AuditEntryEntity(String flagKey, String environmentKey, String action, String actor,
                            Instant timestamp, int version, String oldValue, String newValue) {
        this.flagKey = flagKey;
        this.environmentKey = environmentKey;
        this.action = action;
        this.actor = actor;
        this.timestamp = timestamp;
        this.version = version;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    public Long getId() {
        return id;
    }

    public String getFlagKey() {
        return flagKey;
    }

    public String getEnvironmentKey() {
        return environmentKey;
    }

    public String getAction() {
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
}
