package com.ubt.featureflags.common.auth;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Jep perdoruesin e kerkeses aktuale. Kontrolluesit e perdorin per aktorin (actor) qe u kalohet
 * sherbimeve dhe per kontrollin e rolit Administrator.
 */
@Component
public class CurrentUser {

    private static final String ADMIN_AUTHORITY = "ROLE_" + Roles.ADMIN;
    private static final String ANONYMOUS = "anonymous";

    /** Emri i perdoruesit te autentifikuar, ose "anonymous". */
    public String getActor() {
        Authentication authentication = authentication();
        return authentication != null ? authentication.getName() : ANONYMOUS;
    }

    /** true nese perdoruesi i autentifikuar ka rolin ADMIN. */
    public boolean isAdministrator() {
        Authentication authentication = authentication();
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (ADMIN_AUTHORITY.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private static Authentication authentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return authentication;
    }
}
