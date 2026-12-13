package com.ubt.featureflags.data.flags;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FlagConfigurationRepository extends JpaRepository<FlagConfigurationEntity, Long> {
    
    Optional<FlagConfigurationEntity> findByFlagKeyAndEnvironmentKey(String flagKey, String environmentKey);

    List<FlagConfigurationEntity> findByFlagKey(String flagKey);
}