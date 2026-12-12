package com.ubt.featureflags.data.evaluation;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository i Spring Data per tabelen targeting_rule (DDD 3.1.2, data.evaluation).
 * Rregullat e nje flag-u ne nje ambient lexohen me nje pyetje te vetme, te renditura sipas
 * prioritetit (vetia e performances te DeSCRIPTR).
 */
public interface TargetingRuleRepository extends Repository<TargetingRuleEntity, Long> {

    List<TargetingRuleEntity> findByFlagKeyAndEnvironmentKeyOrderByPriority(String flagKey, String environmentKey);

    Optional<TargetingRuleEntity> findById(Long id);

    TargetingRuleEntity save(TargetingRuleEntity entity);
}
