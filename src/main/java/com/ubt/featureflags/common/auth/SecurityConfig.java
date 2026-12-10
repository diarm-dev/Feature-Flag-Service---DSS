package com.ubt.featureflags.common.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.Set;

/**
 * Autentifikimi dhe kontrolli i rolit per te gjithe sistemin.
 * <ul>
 *     <li>Perdoruesi admin mbahet ne memorie (HTTP Basic).</li>
 *     <li>Kerkesat qe vetem lexojne (GET, HEAD, OPTIONS), p.sh. GET /api/evaluate, jane te hapura.</li>
 *     <li>Çdo kerkese qe ndryshon te dhena (POST, PUT, PATCH, DELETE) kerkon rolin ADMIN.</li>
 *     <li>H2 console eshte e hapur per zhvillim.</li>
 * </ul>
 * CORS-i per aplikacionet klient konfigurohet te common.config; ketu vetem aktivizohet.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Set<String> READ_ONLY_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final String H2_CONSOLE_PATH = "/h2-console";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        RequestMatcher h2Console = request ->
                request.getRequestURI().startsWith(request.getContextPath() + H2_CONSOLE_PATH);
        RequestMatcher readOnly = request -> READ_ONLY_METHODS.contains(request.getMethod());

        http
                // API REST pa sesion dhe pa forma: CSRF nuk nevojitet.
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(h2Console).permitAll()
                        .requestMatchers(readOnly).permitAll()
                        .anyRequest().hasRole(Roles.ADMIN))
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${featureflags.admin.username:admin}") String username,
            @Value("${featureflags.admin.password:admin123}") String password) {
        return new InMemoryUserDetailsManager(User.withUsername(username)
                .password(passwordEncoder.encode(password))
                .roles(Roles.ADMIN)
                .build());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
