
package com.hospital.config;

import com.hospital.auth.security.JwtAuthenticationFilter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpHeaders;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Value("${app.cors.allowed-origin}")
    private String allowedOrigin;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(allowedOrigin));

        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT",
                "PATCH", "DELETE", "OPTIONS"));

        configuration.setAllowedHeaders(List.of(
                HttpHeaders.AUTHORIZATION,
                HttpHeaders.CONTENT_TYPE,
                HttpHeaders.ACCEPT,
                "X-XSRF-TOKEN"));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration);

        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            org.springframework.security.core.userdetails.UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .sessionManagement(session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

                .authenticationProvider(authenticationProvider)

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/health",
                                "/actuator/health",
                                "/auth/register",
                                "/auth/login",
                                "/auth/refresh",
                                "/auth/logout")
                        .permitAll()

                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/departments/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT")

                        .requestMatchers("/doctors/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT")

                        .requestMatchers("/appointments/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT")

                        .requestMatchers("/wards/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")

                        .requestMatchers("/beds/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")

                        .requestMatchers("/admissions/me")
                        .hasRole("PATIENT")

                        .requestMatchers("/admissions/doctor/me")
                        .hasRole("DOCTOR")

                        .requestMatchers("/admissions/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")

                        .requestMatchers("/billing/invoices/me")
                        .hasRole("PATIENT")

                        .requestMatchers("/billing/invoices/**")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers("/billing/**")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers("/encounters/me")
                        .hasRole("PATIENT")

                        .requestMatchers("/encounters/doctor/**")
                        .hasRole("DOCTOR")

                        .requestMatchers("/encounters/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")

                        .requestMatchers("/diagnoses/me")
                        .hasRole("PATIENT")

                        .requestMatchers("/observations/me")
                        .hasRole("PATIENT")

                        .requestMatchers(
                                "/encounters/*/diagnoses",
                                "/encounters/*/observations")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")

                        .requestMatchers("/receptionist/**")
                        .hasAnyRole("RECEPTIONIST", "ADMIN")

                        .requestMatchers("/api/v1/patients/me")
                        .hasRole("PATIENT")

                        .requestMatchers("/api/v1/patients/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")


                        // Versioned clinical endpoints
                        .requestMatchers("/api/v1/allergies/me").hasRole("PATIENT")
                        .requestMatchers("/api/v1/prescriptions/me").hasRole("PATIENT")
                        .requestMatchers("/api/v1/encounters/*/allergies",
                                         "/api/v1/encounters/*/prescriptions")
                        .hasRole("DOCTOR")
                        .requestMatchers("/api/v1/allergies/*/verify",
                                         "/api/v1/prescriptions/*/cancel")
                        .hasRole("DOCTOR")
                        .requestMatchers("/api/v1/patients/*/allergies")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers("/api/v1/lab-orders/me")
                        .hasRole("PATIENT")
                        .requestMatchers("/api/v1/encounters/*/lab-orders")
                        .hasRole("DOCTOR")
                        .requestMatchers("/api/v1/lab-orders/*/review")
                        .hasRole("DOCTOR")
                        .requestMatchers("/api/v1/lab-orders/*/sample-collected",
                                         "/api/v1/lab-orders/*/tests/*/result")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers("/api/v1/medical-files/me")
                        .hasRole("PATIENT")
                        .requestMatchers("/api/v1/medical-files/encounters/**")
                        .hasRole("DOCTOR")
                        .requestMatchers("/api/v1/medical-files/*/download")
                        .hasAnyRole("PATIENT", "DOCTOR")

                        .requestMatchers("/api/v1/audit-logs/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/v1/data-quality/**")
                        .hasRole("ADMIN")

                        // Readmission risk predictions are restricted to clinical and admin roles.
                        .requestMatchers("/api/v1/ml/**")
                        .hasAnyRole("ADMIN", "DOCTOR")

                        .anyRequest().authenticated())

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
