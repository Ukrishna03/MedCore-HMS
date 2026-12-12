package com.medcore.hms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.medcore.hms.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login"
                ).permitAll()

                .requestMatchers("/api/super-admin/**")
                .hasRole("SUPER_ADMIN")

                .requestMatchers("/api/hospital-admin/**")
                .hasRole("HOSPITAL_ADMIN")

                .requestMatchers("/api/hospitals", "/api/hospitals/**")
                .hasRole("SUPER_ADMIN")

                .requestMatchers("/api/patients/**")
                .hasAnyRole(
                    "SUPER_ADMIN", "HOSPITAL_ADMIN",
                    "DOCTOR", "NURSE", "RECEPTIONIST"
                )

                .requestMatchers("/api/doctors/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN", "DOCTOR")

                .requestMatchers("/api/staff/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN")

                .requestMatchers("/api/departments/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN")

                .requestMatchers("/api/appointments/**")
                .hasAnyRole(
                    "SUPER_ADMIN", "HOSPITAL_ADMIN",
                    "DOCTOR", "NURSE", "RECEPTIONIST"
                )

                .requestMatchers("/api/medical-records/**")
                .hasAnyRole(
                    "SUPER_ADMIN", "HOSPITAL_ADMIN", "DOCTOR", "NURSE"
                )

                .requestMatchers("/api/prescriptions/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN", "DOCTOR")

                .requestMatchers("/api/billing/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN", "ACCOUNTANT")

                .requestMatchers("/api/lab/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN", "LAB_TECHNICIAN")

                .requestMatchers("/api/pharmacy/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN", "PHARMACIST")

                .requestMatchers("/api/reception/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN", "RECEPTIONIST")

                .requestMatchers("/api/nurses/**")
                .hasAnyRole("SUPER_ADMIN", "HOSPITAL_ADMIN", "NURSE")

                // Deny all API endpoints without explicit access rules.
                .requestMatchers("/api/**").denyAll()

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
