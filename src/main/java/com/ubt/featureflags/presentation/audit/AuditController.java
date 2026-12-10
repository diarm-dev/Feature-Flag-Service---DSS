package com.ubt.featureflags.presentation.audit;

import com.ubt.featureflags.business.audit.AuditEntry;
import com.ubt.featureflags.business.audit.AuditService;
import com.ubt.featureflags.business.audit.RollbackRejectedException;
import com.ubt.featureflags.common.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoint-et REST per historikun dhe rollback-un (DDD 3.1.3.3, Interfaces).
 * Perdor vetem AuditService (shtresa business), kurre repository direkt.
 */
@RestController
@RequestMapping("/flags/{key}")
public class AuditController {

    private final AuditService auditService;
    private final CurrentUser currentUser;

    public AuditController(AuditService auditService, CurrentUser currentUser) {
        this.auditService = auditService;
        this.currentUser = currentUser;
    }

    /** GET /flags/{key}/history?environment={env} → 200 me historikun (me i riu i pari). */
    @GetMapping("/history")
    public List<AuditEntryResponse> getHistory(@PathVariable("key") String key,
                                               @RequestParam("environment") String environment) {
        return auditService.getHistory(key, environment).stream()
                .map(AuditEntryResponse::from)
                .toList();
    }

    /** POST /flags/{key}/rollback {environment, toVersion} → 200 me AuditEntry e rollback-ut, ose 400/403/404/409. */
    @PostMapping("/rollback")
    public ResponseEntity<?> rollback(@PathVariable("key") String key,
                                      @Valid @RequestBody RollbackRequest request) {
        if (!currentUser.isAdministrator()) {
            return error(HttpStatus.FORBIDDEN, "FORBIDDEN", "Only an administrator can roll back a flag");
        }
        AuditEntry entry = auditService.rollback(key, request.getEnvironment(), request.getToVersion(),
                currentUser.getActor());
        return ResponseEntity.ok(AuditEntryResponse.from(entry));
    }

    @ExceptionHandler(RollbackRejectedException.class)
    public ResponseEntity<Map<String, String>> handleRollbackRejected(RollbackRejectedException e) {
        HttpStatus status = RollbackRejectedException.VERSION_NOT_FOUND.equals(e.getReason())
                ? HttpStatus.NOT_FOUND
                : HttpStatus.CONFLICT;
        return error(status, e.getReason(), e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return error(HttpStatus.BAD_REQUEST, "BAD_REQUEST", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleInvalidBody(MethodArgumentNotValidException e) {
        return error(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "environment must not be empty and toVersion must be >= 1");
    }

    private static ResponseEntity<Map<String, String>> error(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status).body(Map.of("error", error, "message", String.valueOf(message)));
    }
}
