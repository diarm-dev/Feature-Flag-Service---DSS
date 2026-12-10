package com.ubt.featureflags.data.audit;

import com.ubt.featureflags.business.audit.AuditEntry;

import java.util.List;
import java.util.Optional;

/**
 * Nderfaqja e ruajtjes se historikut (DDD 3.1.3.3). Vetem shtim dhe lexim: nuk ka update ose delete.
 * Shtresa e biznesit njeh vetem kete nderfaqe; implementimi eshte {@link SqlAuditRepository}.
 */
public interface AuditRepository {

    /** Shton nje AuditEntry te ri dhe e kthen me id te caktuar nga databaza. */
    AuditEntry save(AuditEntry entry);

    /** Kthen AuditEntry me kete version, ose Optional.empty(). */
    Optional<AuditEntry> findByVersion(String flagKey, String environmentKey, int version);

    /** Kthen historikun e flag-ut ne ambient, nga versioni me i ri te me i vjetri. */
    List<AuditEntry> findByFlagAndEnvironment(String flagKey, String environmentKey);

    /** Kthen regjistrimin me versionin me te larte, ose Optional.empty() nese historiku eshte bosh. */
    Optional<AuditEntry> findLatest(String flagKey, String environmentKey);
}
