
package com.fitcore;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR).permitAll()

                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        // ADMIN WEBSITE AND REST API
                        .requestMatchers(
                                "/",
                                "/members",
                                "/members/**",
                                "/trainers",
                                "/trainers/**",
                                "/classes",
                                "/classes/**",
                                "/bookings",
                                "/bookings/**",
                                "/api/members",
                                "/api/members/**"
                        ).hasRole("ADMIN")

                        // TRAINER ACCESS
                        .requestMatchers(
                                "/trainer",
                                "/trainer/**"
                        ).hasRole("TRAINER")

                        .anyRequest().denyAll()
                )

                .exceptionHandling(exception ->
                        exception.accessDeniedHandler(
                                (request, response, accessDeniedException) -> {
                                    response.sendError(403);
                                }
                        )
                )

                .formLogin(form -> form

                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")

                        .successHandler(
                                (request, response, authentication) -> {

                                    boolean isAdmin = authentication
                                            .getAuthorities()
                                            .stream()
                                            .anyMatch(authority ->
                                                    authority.getAuthority()
                                                            .equals("ROLE_ADMIN"));

                                    if (isAdmin) {
                                        response.sendRedirect(
                                                request.getContextPath() + "/");
                                    } else {
                                        response.sendRedirect(
                                                request.getContextPath()
                                                        + "/trainer/dashboard");
                                    }
                                }
                        )

                        .failureUrl("/login?error")
                        .permitAll()
                )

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
