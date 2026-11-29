
package com.fooddelivery.config;

import com.fooddelivery.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Disable CSRF because this is a REST API
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                // =========================
                // PUBLIC USER APIs
                // =========================
                .requestMatchers(
                    "/api/users/register",
                    "/api/users/login"
                ).permitAll()

                // =========================
                // CUSTOMER APIs
                // =========================
                .requestMatchers("/cart/**")
                    .hasAuthority("ROLE_CUSTOMER")

                .requestMatchers("/api/orders/place")
                    .hasAuthority("ROLE_CUSTOMER")

                .requestMatchers("/api/orders/my-orders/**")
                    .hasAuthority("ROLE_CUSTOMER")

                .requestMatchers("/api/payments/**")
                    .hasAuthority("ROLE_CUSTOMER")

                // =========================
                // ADMIN APIs
                // =========================
                .requestMatchers("/api/admin/**")
                    .hasAuthority("ROLE_ADMIN")

                // =========================
                // RESTAURANT OWNER APIs
                // =========================
                .requestMatchers("/api/owner/**")
                    .hasAuthority("ROLE_RESTAURANT_OWNER")

                // =========================
                // DELIVERY PARTNER APIs
                // =========================
                .requestMatchers("/api/delivery/**")
                    .hasAuthority("ROLE_DELIVERY_PARTNER")

                // =========================
                // PUBLIC FOOD APIs
                // =========================
                .requestMatchers("/api/foods/**")
                    .permitAll()

                // =========================
                // ADMIN ORDER APIs
                // =========================
                .requestMatchers("/api/orders/**")
                    .hasAuthority("ROLE_ADMIN")

                // =========================
                // EVERYTHING ELSE
                // =========================
                .anyRequest()
                    .authenticated()
            )

            // =========================
            // JWT FILTER
            // =========================
            .addFilterBefore(
                jwtAuthenticationFilter,
                org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}