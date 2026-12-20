package com.ubt.featureflags.data.evaluation;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository i Spring Data per tabelen segment (DDD 3.1.2, data.evaluation).
 */
public interface SegmentRepository extends Repository<SegmentEntity, Long> {

    Optional<SegmentEntity> findByKey(String key);

    boolean existsByKey(String key);

    List<SegmentEntity> findAllByOrderByKey();

    SegmentEntity save(SegmentEntity entity);
}
