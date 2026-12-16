
package com.benyse.scholarshipportal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.benyse.scholarshipportal.service.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CustomUserDetailsService userDetailsService) throws Exception {

        http.userDetailsService(userDetailsService);

        http.authorizeHttpRequests(auth -> auth

            // Public pages
            .requestMatchers(
                "/register",
                "/login",
                "/error",
                "/css/**",
                "/js/**",
                "/images/**"
            ).permitAll()

            // Student pages
            .requestMatchers(
                "/dashboard",
                "/student/**",
                "/apply/**",
                "/my-applications"
            ).hasRole("STUDENT")

            // Scholarship pages
            .requestMatchers(
                "/scholarships",
                "/scholarships/**"
            ).hasAnyRole("STUDENT", "OFFICER")

            // Officer pages
            .requestMatchers(
                "/officer/**",
                "/documents",
                "/documents/**"
            ).hasRole("OFFICER")

            // Other pages
            .anyRequest().authenticated()
        );

        http.formLogin(form -> form
            .loginPage("/login")
            .usernameParameter("username")
            .passwordParameter("password")
            .successHandler((request, response, authentication) -> {

                boolean isOfficer = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_OFFICER"));

                if (isOfficer) {
                    response.sendRedirect("/officer/dashboard");
                } else {
                    response.sendRedirect("/dashboard");
                }
            })
            .permitAll()
        );

        http.logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/login?logout")
            .invalidateHttpSession(true)
            .deleteCookies("JSESSIONID")
            .permitAll()
        );

        return http.build();
    }
}
