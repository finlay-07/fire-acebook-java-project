package com.makersacademy.acebook.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/*
 * Signing in through Zitadel in a test would be slow and need the internet,
 * so when the "test" profile is active this replaces SecurityConfiguration.
 * Every request is treated as coming from a signed-in test user, who looks
 * to the rest of the app exactly like someone who signed in through Zitadel.
 */
@Configuration
@Profile("test")
public class TestSecurityConfiguration {

    public static final String TEST_USER_EMAIL = "test-user@example.com";

    @Bean
    SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .addFilterBefore(signInTestUserFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private OncePerRequestFilter signInTestUserFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                    throws ServletException, IOException {
                Authentication current = SecurityContextHolder.getContext().getAuthentication();
                if (current == null || !current.isAuthenticated()) {
                    SecurityContextHolder.getContext().setAuthentication(testUserAuthentication());
                }
                filterChain.doFilter(request, response);
            }
        };
    }

    private OAuth2AuthenticationToken testUserAuthentication() {
        OidcIdToken idToken = new OidcIdToken(
                "test-token",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("sub", "test-user", "email", TEST_USER_EMAIL)
        );
        OidcUser principal = new DefaultOidcUser(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                idToken,
                "sub"
        );
        return new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "zitadel");
    }
}
