package com.ubt.featureflags.business.audit;

import com.ubt.featureflags.data.audit.AuditRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Implementim ne memorie i AuditRepository per testet e njesise (DDD 3.4.8). */
class InMemoryAuditRepository implements AuditRepository {

    private final List<AuditEntry> entries = new ArrayList<>();

    @Override
    public AuditEntry save(AuditEntry entry) {
        boolean duplicate = findByVersion(entry.getFlagKey(), entry.getEnvironmentKey(), entry.getVersion()).isPresent();
        if (duplicate) {
            throw new IllegalStateException("duplicate version " + entry.getVersion());
        }
        AuditEntry saved = new AuditEntry(entries.size() + 1L, entry.getFlagKey(), entry.getEnvironmentKey(),
                entry.getAction(), entry.getActor(), entry.getTimestamp(), entry.getVersion(),
                entry.getOldValue(), entry.getNewValue());
        entries.add(saved);
        return saved;
    }

    @Override
    public Optional<AuditEntry> findByVersion(String flagKey, String environmentKey, int version) {
        return entries.stream()
                .filter(e -> e.getFlagKey().equals(flagKey) && e.getEnvironmentKey().equals(environmentKey)
                        && e.getVersion() == version)
                .findFirst();
    }

    @Override
    public List<AuditEntry> findByFlagAndEnvironment(String flagKey, String environmentKey) {
        return entries.stream()
                .filter(e -> e.getFlagKey().equals(flagKey) && e.getEnvironmentKey().equals(environmentKey))
                .sorted(Comparator.comparingInt(AuditEntry::getVersion).reversed())
                .toList();
    }

    @Override
    public Optional<AuditEntry> findLatest(String flagKey, String environmentKey) {
        return findByFlagAndEnvironment(flagKey, environmentKey).stream().findFirst();
    }

    int size() {
        return entries.size();
    }
}
