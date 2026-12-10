package com.ubt.featureflags.business.audit;

import com.ubt.featureflags.business.flags.ConfigurationSnapshot;
import com.ubt.featureflags.business.flags.FlagService;
import com.ubt.featureflags.business.flags.IllegalStateTransitionException;
import com.ubt.featureflags.data.audit.AuditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * «Facade» – modeli Facade: pika e vetme e hyrjes ne modulin Audit &amp; History (DDD 3.1.3.3, 3.4.7).
 * <p>
 * AuditController dhe modulet e tjera njohin vetem dy operacionet getHistory dhe rollback.
 * Fasada fsheh nensistemin e modulit: AuditRepository (ruajtja), AuditListener (regjistrimi),
 * ConfigurationSnapshot dhe FlagService.restoreConfiguration (zbatimi i rollback-ut) dhe
 * rregullat e refuzimit (RollbackRejectedException).
 * <p>
 * Konfigurimin nuk e ndryshon vete; rollback-un e zbaton FlagService.restoreConfiguration,
 * dhe AuditEntry ROLLED_BACK e krijon AuditListener (DDD 3.4.6).
 */
@Service
public class AuditService {

    private final AuditRepository auditRepository;
    private final FlagService flagService;

    public AuditService(AuditRepository auditRepository, FlagService flagService) {
        this.auditRepository = auditRepository;
        this.flagService = flagService;
    }

    /**
     * Kthen historikun e flag-ut ne ambient, nga versioni me i ri te me i vjetri.
     * Kthen liste bosh (jo null) kur nuk ka regjistrime; punon edhe per flag-et Archived.
     */
    @Transactional(readOnly = true)
    public List<AuditEntry> getHistory(String flagKey, String environmentKey) {
        requireText(flagKey, "flagKey");
        requireText(environmentKey, "environmentKey");
        return auditRepository.findByFlagAndEnvironment(flagKey, environmentKey);
    }

    /**
     * Rikthen konfigurimin e flag-ut ne ambient ne versionin toVersion. Rollback-u regjistrohet si
     * version i ri (v + 1) me veprimin ROLLED_BACK; ky AuditEntry kthehet si rezultat.
     *
     * @throws RollbackRejectedException VERSION_NOT_FOUND, FLAG_ARCHIVED ose NOT_RESTORABLE
     */
    @Transactional
    public AuditEntry rollback(String flagKey, String environmentKey, int toVersion, String actor) {
        requireText(flagKey, "flagKey");
        requireText(environmentKey, "environmentKey");
        requireText(actor, "actor");
        if (toVersion < 1) {
            throw new IllegalArgumentException("toVersion must be >= 1");
        }

        // Kerkuar -> Validuar: versioni duhet te ekzistoje ne historik.
        AuditEntry target = auditRepository.findByVersion(flagKey, environmentKey, toVersion)
                .orElseThrow(() -> new RollbackRejectedException(RollbackRejectedException.VERSION_NOT_FOUND,
                        "Version " + toVersion + " of flag '" + flagKey + "' in '" + environmentKey + "' was not found"));

        ConfigurationSnapshot snapshot = toSnapshot(target);

        // Validuar -> Zbatuar: FlagService zbaton snapshot-in dhe njofton AuditListener.
        try {
            flagService.restoreConfiguration(flagKey, environmentKey, snapshot, actor);
        } catch (IllegalStateTransitionException e) {
            throw flagArchived(flagKey, e);
        } catch (IllegalStateException e) {
            throw flagArchived(flagKey, e);
        }

        return auditRepository.findLatest(flagKey, environmentKey)
                .orElseThrow(() -> new IllegalStateException("Rollback was applied but no audit entry was recorded"));
    }

    private static ConfigurationSnapshot toSnapshot(AuditEntry target) {
        if (target.getNewValue() == null) {
            throw notRestorable(target, null);
        }
        try {
            return ConfigurationSnapshot.parse(target.getNewValue());
        } catch (RuntimeException e) {
            throw notRestorable(target, e);
        }
    }

    private static RollbackRejectedException notRestorable(AuditEntry target, Throwable cause) {
        return new RollbackRejectedException(RollbackRejectedException.NOT_RESTORABLE,
                "Version " + target.getVersion() + " does not contain a configuration that can be restored", cause);
    }

    private static RollbackRejectedException flagArchived(String flagKey, RuntimeException cause) {
        return new RollbackRejectedException(RollbackRejectedException.FLAG_ARCHIVED,
                "Flag '" + flagKey + "' cannot be rolled back: " + cause.getMessage(), cause);
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
    }
}
