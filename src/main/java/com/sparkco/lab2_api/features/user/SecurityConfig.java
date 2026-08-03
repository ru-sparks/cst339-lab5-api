package com.sparkco.lab2_api.features.user;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Lab 5 security configuration.
 *
 * <p><b>Branch 1:</b> open {@link SecurityFilterChain} so Lab 4 behavior is preserved.
 * <p><b>Branch 2:</b> database-backed {@link UserDetailsService}. Form login is still Lab 4's
 * hand-rolled controller; Spring Security does not own {@code /login} POST yet.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Open filter chain: every request is permitted.
     *
     * <p>No {@code formLogin} in Branch 2. Lab 4's {@code LoginController} still performs the
     * manual credential check in the browser flow.
     */
    //  Using @Bean, the method is the factory, and the return value is the bean.
    // Only classes that Spring treats as configuration sources can define @Bean methods.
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

    /**
     * Database-backed {@link UserDetailsService} bean for Spring Security.
     *
     * <p><b>What this bean does:</b> given a username, it loads the matching Lab 4
     * {@link User} from PostgreSQL through {@link UserRepository} and converts it to
     * Spring Security {@link UserDetails} (username, password, authorities, enabled).
     * There is no in-memory user list.
     *
     * <p><b>How it is wired:</b> declaring this method as a {@code @Bean} puts a
     * {@link UserDetailsService} into the Spring context. With {@code @EnableWebSecurity},
     * Spring Boot / Spring Security detect that bean and register it with the global
     * {@code AuthenticationManager} (typically via a {@code DaoAuthenticationProvider}).
     * You do not call {@code userDetailsService()} from controllers yourself. When
     * authentication runs later (Branch 3 {@code formLogin}), the filter invokes
     * {@code loadUserByUsername(...)} on this bean, then compares the submitted password
     * using the configured {@code PasswordEncoder}.
     *
     * <p><b>Branch 2 scope:</b> the bean is registered and ready, but the Lab 4
     * {@code LoginController} still performs its own credential check for the browser
     * login page. Missing usernames throw {@link UsernameNotFoundException}.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByUsername(username)
                .map(this::toUserDetails)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    /**
     * Maps a Lab 4 {@link User} entity to Spring Security {@link UserDetails}.
     *
     * <p>Authority equals the stored role exactly ({@code USER} or {@code ADMIN}) — no
     * {@code ROLE_} prefix. Later authorization uses {@code hasAuthority("ADMIN")}.
     * The entity {@code enabled} flag becomes Spring's account-disabled status.
     */
    UserDetails toUserDetails(User user) {
        String authority = user.getRole();

        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(authority)
                .disabled(!user.isEnabled())
                .build();
    }
}
