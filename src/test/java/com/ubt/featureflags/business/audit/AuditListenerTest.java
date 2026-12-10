package com.ubt.featureflags.business.audit;

import com.ubt.featureflags.business.flags.ChangeAction;
import com.ubt.featureflags.business.flags.FlagChangeEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuditListenerTest {

    private InMemoryAuditRepository repository;
    private AuditListener listener;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAuditRepository();
        listener = new AuditListener(repository);
    }

    @Test
    void recordsOneEntryPerEventWithIncreasingVersions() {
        listener.onFlagChanged(event("new-checkout", "production", ChangeAction.CREATED, null, "{v1}"));
        listener.onFlagChanged(event("new-checkout", "production", ChangeAction.UPDATED, "{v1}", "{v2}"));

        List<AuditEntry> history = repository.findByFlagAndEnvironment("new-checkout", "production");
        assertEquals(2, history.size());

        AuditEntry latest = history.get(0);
        assertEquals(2, latest.getVersion());
        assertEquals(ChangeAction.UPDATED, latest.getAction());
        assertEquals("admin", latest.getActor());
        assertEquals("{v1}", latest.getOldValue());
        assertEquals("{v2}", latest.getNewValue());
        assertEquals(1, history.get(1).getVersion());
    }

    @Test
    void versionsAreCountedPerEnvironment() {
        listener.onFlagChanged(event("new-checkout", "production", ChangeAction.UPDATED, "a", "b"));
        listener.onFlagChanged(event("new-checkout", "staging", ChangeAction.UPDATED, "a", "b"));

        assertEquals(1, repository.findLatest("new-checkout", "staging").orElseThrow().getVersion());
    }

    @Test
    void flagLevelEventIsRecordedForAllEnvironments() {
        listener.onFlagChanged(event("new-checkout", null, ChangeAction.ACTIVATED, "Draft", "Active"));

        AuditEntry entry = repository.findLatest("new-checkout", AuditEntry.ALL_ENVIRONMENTS).orElseThrow();
        assertEquals(ChangeAction.ACTIVATED, entry.getAction());
        assertNull(repository.findLatest("new-checkout", "production").orElse(null));
    }

    @Test
    void saveFailureIsNotSwallowed() {
        AuditListener failing = new AuditListener(new InMemoryAuditRepository() {
            @Override
            public AuditEntry save(AuditEntry entry) {
                throw new IllegalStateException("database down");
            }
        });

        assertThrows(IllegalStateException.class,
                () -> failing.onFlagChanged(event("f", "production", ChangeAction.UPDATED, "a", "b")));
    }

    @Test
    void nullEventIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> listener.onFlagChanged(null));
        assertEquals(0, repository.size());
    }

    static FlagChangeEvent event(String flagKey, String environmentKey, ChangeAction action,
                                 String oldValue, String newValue) {
        FlagChangeEvent event = mock(FlagChangeEvent.class);
        when(event.getFlagKey()).thenReturn(flagKey);
        when(event.getEnvironmentKey()).thenReturn(environmentKey);
        when(event.getAction()).thenReturn(action);
        when(event.getActor()).thenReturn("admin");
        when(event.getOldValue()).thenReturn(oldValue);
        when(event.getNewValue()).thenReturn(newValue);
        when(event.getTimestamp()).thenReturn(LocalDateTime.now());
        return event;
    }
}
