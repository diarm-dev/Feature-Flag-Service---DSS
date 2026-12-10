package com.ubt.featureflags.business.audit;

/**
 * Tregon pse nje rollback u refuzua (DDD 3.1.3.3, Transitions).
 * Kur hidhet, as konfigurimi as historiku nuk ndryshojne.
 */
public class RollbackRejectedException extends RuntimeException {

    /** Versioni i kerkuar nuk ekziston ne historik (404). */
    public static final String VERSION_NOT_FOUND = "VERSION_NOT_FOUND";
    /** Flag-u eshte Archived dhe nuk mund te ndryshohet (409). */
    public static final String FLAG_ARCHIVED = "FLAG_ARCHIVED";
    /** Versioni ekziston, por nuk permban nje konfigurim qe mund te rikthehet (409). */
    public static final String NOT_RESTORABLE = "NOT_RESTORABLE";

    private final String reason;

    public RollbackRejectedException(String reason, String message) {
        super(message);
        this.reason = reason;
    }

    public RollbackRejectedException(String reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
