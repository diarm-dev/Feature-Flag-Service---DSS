package com.ubt.featureflags.business.audit;

import com.ubt.featureflags.business.flags.FlagChangeEvent;
import com.ubt.featureflags.business.flags.FlagChangeListener;
import com.ubt.featureflags.data.audit.AuditRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * «Observer» – modeli Observer: vezhguesi konkret. Subjekti eshte FlagService (Flag Lifecycle),
 * nderfaqja e vezhguesit eshte FlagChangeListener. AuditListener e implementon dhe e kthen çdo
 * njoftim ne nje AuditEntry. Regjistrohet te FlagService me addListener (common.config).
 * <p>
 * Thirret sinkronisht brenda transaksionit te FlagService dhe nuk i kap gabimet e ruajtjes:
 * nese ruajtja deshton, anulohet edhe ndryshimi i flag-ut (DDD 3.4.4).
 * Kjo eshte e vetmja klase qe krijon AuditEntry, perfshire ate te rollback-ut (DDD 3.4.6).
 */
@Component
public class AuditListener implements FlagChangeListener {

    private final AuditRepository auditRepository;

    public AuditListener(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Override
    public void onFlagChanged(FlagChangeEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("event must not be null");
        }
        String environmentKey = event.getEnvironmentKey() != null
                ? event.getEnvironmentKey()
                : AuditEntry.ALL_ENVIRONMENTS;
        int version = nextVersion(event.getFlagKey(), environmentKey);

        AuditEntry entry = new AuditEntry(
                event.getFlagKey(),
                environmentKey,
                event.getAction(),
                event.getActor(),
                toInstant(event.getTimestamp()),
                version,
                event.getOldValue(),
                event.getNewValue());

        auditRepository.save(entry);
    }

    private int nextVersion(String flagKey, String environmentKey) {
        return auditRepository.findLatest(flagKey, environmentKey)
                .map(AuditEntry::getVersion)
                .orElse(0) + 1;
    }

    private static Instant toInstant(LocalDateTime timestamp) {
        return timestamp != null
                ? timestamp.atZone(ZoneId.systemDefault()).toInstant()
                : Instant.now();
    }
}
