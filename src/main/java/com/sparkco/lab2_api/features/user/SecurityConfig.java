package com.sparkco.lab2_api.features.user;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Lab 5 security configuration.
 *
 * <p>
 * <b>Branch 1:</b> open filter chain so Lab 4 routes stay reachable.
 * <p>
 * <b>Branch 2:</b> database-backed {@link UserDetailsService}.
 * <p>
 * <b>Branch 3:</b> {@code formLogin} uses the Thymeleaf {@code /login} page.
 * <p>
 * <b>Branch 4:</b> public matchers versus {@code authenticated()} for
 * everything else.
 * Admin-only rules and API/Swagger hardening come in later branches.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

        private final UserRepository userRepository;

        public SecurityConfig(UserRepository userRepository) {
                this.userRepository = userRepository;
        }

        /**
         * Security filter chain for Branch 4.
         *
         * <p>
         * Anonymous users may reach public pages (home, login, register, static assets)
         * and,
         * temporarily, APIs/Swagger (finalized in Branch 12). All other requests
         * require an
         * authenticated session created by form login. {@code /admin/**} is reachable
         * by any
         * authenticated user here; Branch 5 restricts it to {@code ADMIN}.
         *
         * <p>
         * Unauthenticated access to a protected page redirects to {@code /login} (the
         * Thymeleaf
         * page), because that is the configured {@code formLogin().loginPage(...)}.
         */
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(auth -> auth
                                                // Public browser pages and static assets
                                                .requestMatchers(
                                                                "/",
                                                                "/login",
                                                                "/register",
                                                                "/error",
                                                                "/style.css",
                                                                "/index.html")
                                                .permitAll()
                                                // Temporary: API + Swagger stay open until Branch 12 applies the role
                                                // matrix
                                                .requestMatchers(
                                                                "/api/**",
                                                                "/swagger-ui/**",
                                                                "/swagger-ui.html",
                                                                "/v3/api-docs/**",
                                                                "/webjars/**")
                                                .permitAll()
                                                // Admin pages require ADMIN authority.
                                                .requestMatchers("/admin/**").hasAuthority("ADMIN")
                                                // Everything else (including /change-password) needs a login
                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                // GET /login is still rendered by LoginController → login.html
                                                .loginPage("/login")
                                                // POST /login is handled by the UsernamePasswordAuthenticationFilter
                                                .loginProcessingUrl("/login")
                                                .failureUrl("/login?error")
                                                .successHandler(authenticationSuccessHandler())
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/login?logout")
                                                .permitAll())
                                // Lab 4 Thymeleaf forms do not include CSRF tokens yet.
                                .csrf(csrf -> csrf.disable());

                return http.build();
        }

        /**
         * Database-backed {@link UserDetailsService} bean for Spring Security.
         *
         * <p>
         * <b>What this bean does:</b> given a username, it loads the matching Lab 4
         * {@link User} from PostgreSQL through {@link UserRepository} and converts it
         * to
         * Spring Security {@link UserDetails} (username, password, authorities,
         * enabled).
         *
         * <p>
         * <b>How it is wired:</b> this {@code @Bean} is detected by Spring Security and
         * registered with the {@code AuthenticationManager} (via
         * {@code DaoAuthenticationProvider}).
         * On form login, the filter calls {@code loadUserByUsername(...)}, then the
         * {@link PasswordEncoder} compares the submitted password to the stored value.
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
         * <p>
         * {@link NoOpPasswordEncoder} performs no hashing so existing database rows
         * keep
         * working. This is intentionally insecure and is replaced with BCrypt in a
         * later branch.
         * Do not use NoOp in production.
         */
        @Bean
        @SuppressWarnings("deprecation")
        public PasswordEncoder passwordEncoder() {
                return NoOpPasswordEncoder.getInstance();
        }

        @Bean
        public AuthenticationSuccessHandler authenticationSuccessHandler() {
                return new SavedRequestAwareAuthenticationSuccessHandler() {
                        {
                                setDefaultTargetUrl("/");
                                setAlwaysUseDefaultTargetUrl(false);
                        }

                        @Override
                        public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
                                request.getSession(true).setAttribute("loginSuccessMessage", "Successfully signed in.");
                                super.onAuthenticationSuccess(request, response, authentication);
                        }
                };
        }

        /**
         * Maps a Lab 4 {@link User} entity to Spring Security {@link UserDetails}.
         *
         * <p>
         * Authority equals the stored role exactly ({@code USER} or {@code ADMIN}) — no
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
