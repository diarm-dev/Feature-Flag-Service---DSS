package com.ubt.featureflags.business.audit;

import com.ubt.featureflags.business.flags.ChangeAction;
import com.ubt.featureflags.business.flags.ConfigurationSnapshot;
import com.ubt.featureflags.business.flags.FlagService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuditServiceTest {

    private static final String FLAG = "new-checkout";
    private static final String ENV = "production";

    private InMemoryAuditRepository repository;
    private FlagService flagService;
    private AuditService auditService;
    private MockedStatic<ConfigurationSnapshot> snapshots;
    private ConfigurationSnapshot snapshot;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAuditRepository();
        flagService = mock(FlagService.class);
        auditService = new AuditService(repository, flagService);

        snapshot = mock(ConfigurationSnapshot.class);
        snapshots = mockStatic(ConfigurationSnapshot.class);
        snapshots.when(() -> ConfigurationSnapshot.parse(anyString())).thenReturn(snapshot);

        record(1, ChangeAction.CREATED, null, "{v1}");
        record(2, ChangeAction.UPDATED, "{v1}", "{v2}");
    }

    @AfterEach
    void tearDown() {
        snapshots.close();
    }

    @Test
    void historyIsNewestFirst() {
        List<AuditEntry> history = auditService.getHistory(FLAG, ENV);

        assertEquals(2, history.size());
        assertEquals(2, history.get(0).getVersion());
        assertEquals(1, history.get(1).getVersion());
    }

    @Test
    void historyOfUnknownFlagIsEmpty() {
        assertTrue(auditService.getHistory("unknown", ENV).isEmpty());
    }

    @Test
    void historyRejectsBlankKeys() {
        assertThrows(IllegalArgumentException.class, () -> auditService.getHistory(" ", ENV));
        assertThrows(IllegalArgumentException.class, () -> auditService.getHistory(FLAG, null));
    }

    @Test
    void rollbackRestoresTargetSnapshotAndReturnsRolledBackEntry() {
        // FlagService zbaton snapshot-in dhe njofton AuditListener, i cili shton versionin 3.
        when(flagService.restoreConfiguration(eq(FLAG), eq(ENV), eq(snapshot), eq("admin")))
                .thenAnswer(invocation -> {
                    record(3, ChangeAction.ROLLED_BACK, "{v2}", "{v1}");
                    return null;
                });

        AuditEntry result = auditService.rollback(FLAG, ENV, 1, "admin");

        snapshots.verify(() -> ConfigurationSnapshot.parse("{v1}"));
        assertEquals(ChangeAction.ROLLED_BACK, result.getAction());
        assertEquals(3, result.getVersion());
        assertEquals("{v1}", result.getNewValue());
        assertEquals(3, repository.size());
    }

    @Test
    void rollbackToUnknownVersionIsRejected() {
        RollbackRejectedException e = assertThrows(RollbackRejectedException.class,
                () -> auditService.rollback(FLAG, ENV, 9, "admin"));

        assertEquals(RollbackRejectedException.VERSION_NOT_FOUND, e.getReason());
        verify(flagService, never()).restoreConfiguration(anyString(), anyString(), any(), anyString());
        assertEquals(2, repository.size());
    }

    @Test
    void rollbackOfArchivedFlagIsRejected() {
        when(flagService.restoreConfiguration(anyString(), anyString(), any(), anyString()))
                .thenThrow(new IllegalStateException("flag is archived"));

        RollbackRejectedException e = assertThrows(RollbackRejectedException.class,
                () -> auditService.rollback(FLAG, ENV, 1, "admin"));

        assertEquals(RollbackRejectedException.FLAG_ARCHIVED, e.getReason());
        assertEquals(2, repository.size());
    }

    @Test
    void rollbackRejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> auditService.rollback(FLAG, ENV, 0, "admin"));
        assertThrows(IllegalArgumentException.class, () -> auditService.rollback(FLAG, ENV, 1, ""));
    }

    @Test
    void auditEntryValidatesItsValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new AuditEntry(FLAG, ENV, ChangeAction.UPDATED, "admin", Instant.now(), 0, "a", "b"));
        assertThrows(IllegalArgumentException.class,
                () -> new AuditEntry(FLAG, ENV, null, "admin", Instant.now(), 1, "a", "b"));
    }

    private void record(int version, ChangeAction action, String oldValue, String newValue) {
        repository.save(new AuditEntry(FLAG, ENV, action, "admin", Instant.now(), version, oldValue, newValue));
    }
}
