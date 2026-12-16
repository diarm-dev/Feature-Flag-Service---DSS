package com.ubt.featureflags.data.evaluation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Rreshti i tabeles segment. Kushti i segmentit ruhet si atributi, operatori dhe vlerat;
 * vlerat ruhen ne nje kolone, te ndara me presje (p.sh. "XK,AL").
 * Kolonat jane segment_key dhe segment_values sepse KEY dhe VALUES jane fjale te rezervuara ne SQL.
 */
@Entity
@Table(name = "segment")
public class SegmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "segment_key", nullable = false, unique = true)
    private String key;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "attribute", nullable = false)
    private String attribute;

    @Column(name = "operator", nullable = false)
    private String operator;

    @Column(name = "segment_values", nullable = false, length = 1000)
    private String values;

    protected SegmentEntity() {
        // per JPA
    }

    public SegmentEntity(Long id, String key, String name, String attribute, String operator, String values) {
        this.id = id;
        this.key = key;
        this.name = name;
        this.attribute = attribute;
        this.operator = operator;
        this.values = values;
    }

    public Long getId() {
        return id;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public String getAttribute() {
        return attribute;
    }

    public String getOperator() {
        return operator;
    }

    public String getValues() {
        return values;
    }
}
