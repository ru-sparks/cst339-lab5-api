package com.sparkco.lab2_api.features.user;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Lab 5 Branch 1: introduce Spring Security without changing Lab 4 behavior.
 *
 * <p>Adding {@code spring-boot-starter-security} alone activates Spring Boot's default
 * security: a generated password is printed to the console, and requests are redirected
 * to Spring's default login page. This configuration replaces that default with an open
 * filter chain so existing Thymeleaf pages, manual login, and REST endpoints keep working.
 *
 * <p>Later branches will add {@code UserDetailsService}, form login wired to the Lab 4
 * Thymeleaf page, route protection, and authorization. Do not add those here.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Open filter chain: every request is permitted.
     *
     * <p>No {@code formLogin}, {@code UserDetailsService}, or password encoding is
     * configured in Branch 1. Lab 4's {@code LoginController} still performs the
     * manual credential check.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Permit all routes so Lab 4 registration, login, admin, and /api/** remain reachable.
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // Lab 4 Thymeleaf forms do not include CSRF tokens yet. Disabling CSRF here
                // keeps POST workflows working; a later stretch branch can re-enable CSRF.
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
