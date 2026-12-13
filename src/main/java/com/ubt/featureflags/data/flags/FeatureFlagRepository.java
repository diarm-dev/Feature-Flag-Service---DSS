package com.ubt.featureflags.data.flags;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureFlagRepository extends JpaRepository<FeatureFlagEntity, Long> {

    Optional<FeatureFlagEntity> findByKey(String key);

    boolean existsByKey(String key);
}