package com.ubt.featureflags.data.audit;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository i Spring Data per tabelen audit_entry. Zgjeron {@link Repository} (jo JpaRepository),
 * keshtu ofron vetem shtim dhe lexim: nuk ka metoda delete ose update (append-only).
 */
public interface AuditEntryRepository extends Repository<AuditEntryEntity, Long> {

    AuditEntryEntity save(AuditEntryEntity entity);

    Optional<AuditEntryEntity> findByFlagKeyAndEnvironmentKeyAndVersion(String flagKey, String environmentKey, int version);

    List<AuditEntryEntity> findByFlagKeyAndEnvironmentKeyOrderByVersionDesc(String flagKey, String environmentKey);

    Optional<AuditEntryEntity> findFirstByFlagKeyAndEnvironmentKeyOrderByVersionDesc(String flagKey, String environmentKey);
}
