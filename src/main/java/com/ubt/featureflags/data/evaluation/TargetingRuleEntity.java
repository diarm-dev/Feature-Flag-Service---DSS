package com.ubt.featureflags.data.evaluation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * Rreshti i tabeles targeting_rule. Te dy llojet e rregullave (PercentageRule dhe SegmentRule)
 * ruhen ne kete tabele; kolona type tregon llojin (DDD 3.3.1).
 * Per PERCENTAGE plotesohet percentage, per SEGMENT plotesohet segmentKey.
 * Entiteti nuk del jashte business.evaluation: RuleFactory e kthen ne TargetingRule.
 */
@Entity
@Table(name = "targeting_rule",
        indexes = @Index(name = "idx_rule_flag_env", columnList = "flag_key, environment_key"))
public class TargetingRuleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "flag_key", nullable = false)
    private String flagKey;

    @Column(name = "environment_key", nullable = false)
    private String environmentKey;

    @Column(name = "rule_type", nullable = false)
    private String type;

    @Column(name = "priority", nullable = false)
    private int priority;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "variation_key", nullable = false)
    private String variationKey;

    @Column(name = "percentage")
    private Integer percentage;

    @Column(name = "segment_key")
    private String segmentKey;

    protected TargetingRuleEntity() {
        // per JPA
    }

    public TargetingRuleEntity(Long id, String flagKey, String environmentKey, String type, int priority,
                               boolean active, String variationKey, Integer percentage, String segmentKey) {
        this.id = id;
        this.flagKey = flagKey;
        this.environmentKey = environmentKey;
        this.type = type;
        this.priority = priority;
        this.active = active;
        this.variationKey = variationKey;
        this.percentage = percentage;
        this.segmentKey = segmentKey;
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

    public String getType() {
        return type;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isActive() {
        return active;
    }

    public String getVariationKey() {
        return variationKey;
    }

    public Integer getPercentage() {
        return percentage;
    }

    public String getSegmentKey() {
        return segmentKey;
    }
}
