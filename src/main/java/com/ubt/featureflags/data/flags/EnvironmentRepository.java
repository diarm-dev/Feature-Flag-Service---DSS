package com.ubt.featureflags.data.flags;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EnvironmentRepository extends JpaRepository<EnvironmentEntity, Long> {
    
    Optional<EnvironmentEntity> findByKey(String key);

    boolean existsByKey(String key);
}