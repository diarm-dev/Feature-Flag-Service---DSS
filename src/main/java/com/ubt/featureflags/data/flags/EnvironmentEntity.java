package com.ubt.featureflags.data.flags;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "environments")
public class EnvironmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "env_key", nullable = false, unique = true)
    private String key;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean production;

    protected EnvironmentEntity() {

    }

    public EnvironmentEntity(String key, String name, boolean production) {
        this.key = key;
        this.name = name;
        this.production = production;
    }

    public Long getId() { return id; }
    public String getKey() { return key; }
    public String getName() { return name; }
    public boolean isProduction() { return production; }
}