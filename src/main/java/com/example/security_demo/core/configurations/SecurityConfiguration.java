package com.example.security_demo.core.configurations;

import com.example.security_demo.core.filters.JWTFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final UserDetailsService userDetailsService;

    private final JWTFilter jwtFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider authProvider =
                new DaoAuthenticationProvider(userDetailsService);
        
        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
        return configuration.getAuthenticationManager();
    }

//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http)
//            throws Exception {
//
//        return http
//                .csrf(csrf -> csrf.disable())
//
//                .authorizeHttpRequests(auth -> auth
//
//                        // Public endpoints
//                        .requestMatchers(
//                                "/auths/**",
//                                "/swagger-ui/**",
//                                "/swagger-ui.html",
//                                "/v3/api-docs/**"
//                        ).permitAll()
//
//                        // ADMIN only
//                        .requestMatchers(
//                                HttpMethod.POST,
//                                "/api/students/**",
//                                "/api/teachers/**",
//                                "/api/course-definitions/**",
//                                "/api/courses/**",
//                                "/api/enrollments/**",
//                                "/api/teacher-assignments/**"
//                        ).hasAuthority("ADMIN")
//
//                        .requestMatchers(
//                                HttpMethod.PUT,
//                                "/api/students/**",
//                                "/api/teachers/**",
//                                "/api/course-definitions/**",
//                                "/api/courses/**",
//                                "/api/enrollments/**",
//                                "/api/teacher-assignments/**"
//                        ).hasAuthority("ADMIN")
//
//                        .requestMatchers(
//                                HttpMethod.DELETE,
//                                "/api/students/**",
//                                "/api/teachers/**",
//                                "/api/course-definitions/**",
//                                "/api/courses/**",
//                                "/api/enrollments/**",
//                                "/api/teacher-assignments/**"
//                        ).hasAuthority("ADMIN")
//
//                        // Student, Teacher and Admin can read these resources.
//                        // Ownership checks will be performed in the service layer.
//                        .requestMatchers(
//                                HttpMethod.GET,
//                                "/api/students/**",
//                                "/api/teachers/**",
//                                "/api/course-definitions/**",
//                                "/api/courses/**",
//                                "/api/enrollments/**",
//                                "/api/teacher-assignments/**",
//                                "/api/lesson-sessions/**",
//                                "/api/lesson-session-students/**",
//                                "/api/assignments/**",
//                                "/api/course-resources/**",
//                                "/api/assignment-submission/**"
//                        ).hasAnyAuthority("ADMIN", "TEACHER", "STUDENT")
//
//                        // Lesson sessions: Admin and Teacher can manage.
//                        .requestMatchers(
//                                "/api/lesson-sessions/**",
//                                "/api/lesson-session-students/**"
//                        ).hasAnyAuthority("ADMIN", "TEACHER")
//
//                        // Assignments and course resources: Admin and Teacher can manage.
//                        .requestMatchers(
//                                HttpMethod.POST,
//                                "/api/assignments/**",
//                                "/api/course-resources/**"
//                        ).hasAnyAuthority("ADMIN", "TEACHER")
//
//                        .requestMatchers(
//                                HttpMethod.PUT,
//                                "/api/assignments/**",
//                                "/api/course-resources/**"
//                        ).hasAnyAuthority("ADMIN", "TEACHER")
//
//                        .requestMatchers(
//                                HttpMethod.DELETE,
//                                "/api/assignments/**",
//                                "/api/course-resources/**"
//                        ).hasAnyAuthority("ADMIN", "TEACHER")
//
//                        // Assignment submission: students submit/update,
//                        // teachers/admins review.
//                        .requestMatchers(
//                                HttpMethod.POST,
//                                "/api/assignment-submission"
//                        ).hasAuthority("STUDENT")
//
//                        .requestMatchers(
//                                HttpMethod.PUT,
//                                "/api/assignment-submission/**"
//                        ).hasAuthority("STUDENT")
//
//                        .requestMatchers(
//                                HttpMethod.PATCH,
//                                "/api/assignment-submission/*/review"
//                        ).hasAnyAuthority("ADMIN", "TEACHER")
//
//                        .requestMatchers(
//                                HttpMethod.DELETE,
//                                "/api/assignment-submission/**"
//                        ).hasAuthority("ADMIN")
//
//                        // Existing manager endpoints
//                        .requestMatchers("/manager/**")
//                        .hasAuthority("ADMIN")
//
//                        // Any other authenticated endpoint
//                        .anyRequest().authenticated()
//                )
//
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(
//                                SessionCreationPolicy.STATELESS
//                        )
//                )
//
//                .authenticationProvider(authenticationProvider())
//
//                .addFilterBefore(
//                        jwtFilter,
//                        UsernamePasswordAuthenticationFilter.class
//                )
//
//                .build();
//    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/auths/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .requestMatchers("/manager/**",
                                "/api/teachers/**")
                        .hasAuthority("ADMIN")

                        .anyRequest().authenticated()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authenticationProvider(authenticationProvider())

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }
}
