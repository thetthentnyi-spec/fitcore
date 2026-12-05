package com.fitcore;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // ROLE-BASED ACCESS CONTROL
                .authorizeHttpRequests(auth -> auth

                        // ALLOW INTERNAL ERROR DISPATCH
                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // PUBLIC RESOURCES
                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        // ADMIN-ONLY PAGES
                        .requestMatchers(
                                "/",
                                "/members",
                                "/members/**",
                                "/trainers",
                                "/trainers/**",
                                "/classes",
                                "/classes/**",
                                "/bookings",
                                "/bookings/**"
                        ).hasRole("ADMIN")

                        // TRAINER-ONLY PAGES
                        .requestMatchers(
                                "/trainer",
                                "/trainer/**"
                        ).hasRole("TRAINER")

                        // DENY UNDEFINED ROUTES
                        .anyRequest().denyAll()
                )

                // CUSTOM ERROR HANDLING
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(
                                (request, response, accessDeniedException) -> {
                                    response.sendError(403);
                                }
                        )
                )

                // CUSTOM LOGIN PAGE
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {

                            boolean isAdmin = authentication
                                    .getAuthorities()
                                    .stream()
                                    .anyMatch(authority ->
                                            authority.getAuthority()
                                                    .equals("ROLE_ADMIN"));

                            if (isAdmin) {
                                response.sendRedirect(
                                        request.getContextPath() + "/"
                                );
                            } else {
                                response.sendRedirect(
                                        request.getContextPath()
                                                + "/trainer/dashboard"
                                );
                            }
                        })
                        .failureUrl("/login?error")
                        .permitAll()
                )

                // SECURE LOGOUT
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}