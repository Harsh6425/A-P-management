package com.example.attendance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration class to override Spring Security's default behavior.
 * WARNING: This configuration PERMITS ALL requests and effectively disables security.
 * It should only be used for development purposes to bypass the login screen.
 * A proper security configuration must be implemented before production.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorizeRequests ->
                // This line allows all incoming HTTP requests without authentication.
                authorizeRequests.anyRequest().permitAll()
            )
            .csrf(csrf -> csrf.disable()); // Disabling CSRF is common for simple setups

        return http.build();
    }
}