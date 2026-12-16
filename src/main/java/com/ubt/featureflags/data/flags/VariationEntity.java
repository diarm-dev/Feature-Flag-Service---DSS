package com.ubt.featureflags.data.flags;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "variations")
public class VariationEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "variation_key", nullable = false)
    private String key;

    @Column(name = "variation_value", nullable = false)
    private String value;

    protected VariationEntity() {
    }

    public VariationEntity(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public Long getId() { 
        return id; 
    }

    public String getKey() {
        return key; 
    }

    public String getValue() {
        return value;
    }
}