package com.hcl.smarthospitalmanagment.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.Set;

/**
 * Spring Security configuration enforcing strict role-based access:
 * - PATIENT: register, login, view available doctors, book & view own appointments
 * - DOCTOR: login only (created by Admin), view own appointments, toggle own availability
 * - ADMIN: single seeded account; view queue, manage all patients, doctors, and appointments
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return (request, response, authentication) -> {
            Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
            if (roles.contains("ROLE_DOCTOR")) {
                response.sendRedirect("/doctor");
            } else if (roles.contains("ROLE_PATIENT")) {
                response.sendRedirect("/appointments");
            } else {
                response.sendRedirect("/");
            }
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        RequestMatcher apiMatcher = request -> request.getRequestURI().startsWith("/api/");
        RequestMatcher webMatcher = request -> !request.getRequestURI().startsWith("/api/");

        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/style.css", "/css/**", "/js/**", "/images/**", "/error").permitAll()
                        .requestMatchers("/login", "/register", "/access-denied", "/api/auth/register").permitAll()

                        // Admin-only management: queue dashboard, patient management, doctor registration, appointment status
                        .requestMatchers("/").hasRole("ADMIN")
                        .requestMatchers("/patients/**", "/api/patients/**", "/patient/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/doctors", "/api/doctors").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/doctors/*/availability").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/appointments/*/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/appointments/*/status").hasRole("ADMIN")

                        // Doctor-only workspace: view own appointments and toggle own availability
                        .requestMatchers("/doctor/**").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.PUT, "/api/doctors/*/availability").hasAnyRole("ADMIN", "DOCTOR")

                        // Shared authenticated pages (filtered per role in controllers)
                        .requestMatchers(HttpMethod.GET, "/doctors", "/api/doctors").hasAnyRole("ADMIN", "PATIENT")
                        .requestMatchers("/appointments/**", "/api/appointments/**").hasAnyRole("ADMIN", "PATIENT")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(roleBasedSuccessHandler())
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .httpBasic(Customizer.withDefaults())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), apiMatcher)
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"), webMatcher)
                        .defaultAccessDeniedHandlerFor(
                                (req, res, accessDeniedException) -> res.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden"),
                                apiMatcher)
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }
}
