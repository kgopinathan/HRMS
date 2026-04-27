package com.hrms.hrms_backend.config;

import com.hrms.hrms_backend.security.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SecurityConfig {
    @Autowired
    private JwtFilter jwtFilter;
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:3000") // frontend URL
                        .allowedMethods("*");
            }
        };
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors->{})
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
                        .requestMatchers("/auth/hr/**").hasRole("HR")
                        .requestMatchers("/auth/employee/**").hasAnyRole("HR", "EMPLOYEE")
                        .requestMatchers(HttpMethod.POST, "/api/v1/meetings/schedule").hasRole("HR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/meetings/all").hasRole("HR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/meetings/**").hasRole("HR")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/meetings/**").hasRole("HR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/meetings/**").hasRole("HR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/meetings/**").hasAnyRole("HR", "EMPLOYEE")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


}