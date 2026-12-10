package com.ubt.featureflags.data.audit;

import com.ubt.featureflags.business.audit.AuditEntry;
import com.ubt.featureflags.business.flags.ChangeAction;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementimi i {@link AuditRepository} me databaze relacionale (tabela audit_entry).
 * Kthen AuditEntry ne AuditEntryEntity dhe anasjelltas; ekzekuton vetem INSERT dhe SELECT.
 */
@Repository
public class SqlAuditRepository implements AuditRepository {

    private final AuditEntryRepository auditEntryRepository;

    public SqlAuditRepository(AuditEntryRepository auditEntryRepository) {
        this.auditEntryRepository = auditEntryRepository;
    }

    @Override
    public AuditEntry save(AuditEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("entry must not be null");
        }
        if (entry.getId() != 0) {
            throw new IllegalArgumentException("entry has already been saved");
        }
        return toDomain(auditEntryRepository.save(toEntity(entry)));
    }

    @Override
    public Optional<AuditEntry> findByVersion(String flagKey, String environmentKey, int version) {
        return auditEntryRepository.findByFlagKeyAndEnvironmentKeyAndVersion(flagKey, environmentKey, version)
                .map(SqlAuditRepository::toDomain);
    }

    @Override
    public List<AuditEntry> findByFlagAndEnvironment(String flagKey, String environmentKey) {
        return auditEntryRepository.findByFlagKeyAndEnvironmentKeyOrderByVersionDesc(flagKey, environmentKey)
                .stream()
                .map(SqlAuditRepository::toDomain)
                .toList();
    }

    @Override
    public Optional<AuditEntry> findLatest(String flagKey, String environmentKey) {
        return auditEntryRepository.findFirstByFlagKeyAndEnvironmentKeyOrderByVersionDesc(flagKey, environmentKey)
                .map(SqlAuditRepository::toDomain);
    }

    private static AuditEntryEntity toEntity(AuditEntry entry) {
        return new AuditEntryEntity(entry.getFlagKey(), entry.getEnvironmentKey(), entry.getAction().name(),
                entry.getActor(), entry.getTimestamp(), entry.getVersion(), entry.getOldValue(), entry.getNewValue());
    }

    private static AuditEntry toDomain(AuditEntryEntity entity) {
        return new AuditEntry(entity.getId(), entity.getFlagKey(), entity.getEnvironmentKey(),
                ChangeAction.valueOf(entity.getAction()), entity.getActor(), entity.getTimestamp(),
                entity.getVersion(), entity.getOldValue(), entity.getNewValue());
    }
}
