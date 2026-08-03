package com.sparkco.lab2_api.features.user;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Lab 5 security configuration.
 *
 * <p><b>Branch 1:</b> open {@link SecurityFilterChain} so Lab 4 routes stay reachable.
 * <p><b>Branch 2:</b> database-backed {@link UserDetailsService}.
 * <p><b>Branch 3:</b> {@code formLogin} uses the Thymeleaf {@code /login} page; Spring Security
 * owns authentication. Authorization tightening and BCrypt come in later branches.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Security filter chain for Branch 3.
     *
     * <p>Routes remain {@code permitAll} so Lab 4 pages and APIs stay reachable while we
     * prove form login. {@code formLogin} points at the custom Thymeleaf page (not Spring's
     * default login UI). POST {@code /login} is processed by Spring Security's filter, which
     * calls {@link UserDetailsService#loadUserByUsername(String)} and the {@link PasswordEncoder}.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Still open: Branch 4 will require authentication for non-public routes.
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // Wire the existing Thymeleaf login page into Spring Security.
                .formLogin(form -> form
                        // GET /login is still rendered by LoginController → login.html
                        .loginPage("/login")
                        // POST /login is handled by the UsernamePasswordAuthenticationFilter
                        .loginProcessingUrl("/login")
                        .failureUrl("/login?error")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                // Lab 4 Thymeleaf forms do not include CSRF tokens yet.
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    /**
     * Database-backed {@link UserDetailsService} bean for Spring Security.
     *
     * <p><b>What this bean does:</b> given a username, it loads the matching Lab 4
     * {@link User} from PostgreSQL through {@link UserRepository} and converts it to
     * Spring Security {@link UserDetails} (username, password, authorities, enabled).
     *
     * <p><b>How it is wired:</b> this {@code @Bean} is detected by Spring Security and
     * registered with the {@code AuthenticationManager} (via {@code DaoAuthenticationProvider}).
     * On form login, the filter calls {@code loadUserByUsername(...)}, then the
     * {@link PasswordEncoder} compares the submitted password to the stored value.
     *
     * <p><b>Branch 3:</b> browser login POST now goes through this path (no more manual
     * password {@code equals} in {@code LoginController}).
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByUsername(username)
                .map(this::toUserDetails)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    /**
     * Temporary password encoder for Lab 4 plain-text passwords.
     *
     * <p>{@link NoOpPasswordEncoder} performs no hashing so existing database rows keep
     * working. This is intentionally insecure and is replaced with BCrypt in a later branch.
     * Do not use NoOp in production.
     */
    @Bean
    @SuppressWarnings("deprecation")
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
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
