package com.example.Backend.UserIdentity.config;

import com.example.Backend.UserIdentity.utils.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                     
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/product/**", "/product/**", "/api/product")
                        .hasRole("Admin")
                        .requestMatchers(HttpMethod.PUT, "/api/product/**", "/product/**")
                        .hasRole("Admin")
                        .requestMatchers(HttpMethod.PATCH, "/api/product/**", "/product/**")
                        .hasRole("Admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/product/**", "/product/**")
                        .hasRole("Admin")

                        .requestMatchers(HttpMethod.POST, "/promotions/**", "/api/promotions/**")
                        .hasAnyRole("Marketing", "Admin")
                        .requestMatchers(HttpMethod.PUT, "/promotions/**", "/api/promotions/**")
                        .hasAnyRole("Marketing", "Admin")
                        .requestMatchers(HttpMethod.PATCH, "/promotions/**", "/api/promotions/**")
                        .hasAnyRole("Marketing", "Admin")
                        .requestMatchers(HttpMethod.DELETE, "/promotions/**", "/api/promotions/**")
                        .hasAnyRole("Marketing", "Admin")

                        
                        .requestMatchers(HttpMethod.POST, "/orders/**", "/api/orders/**")
                        .hasAnyRole("Customer", "Admin")
                        .requestMatchers(HttpMethod.PATCH, "/orders/**", "/api/orders/**")
                        .hasAnyRole("Ops", "StoreManager", "Admin")
                        .requestMatchers(HttpMethod.PUT, "/orders/**", "/api/orders/**")
                        .hasAnyRole("Ops", "Admin")

                       
                        .requestMatchers("/inventory/**", "/api/inventory/**")
                        .hasAnyRole("InventoryAnalyst", "StoreManager", "Admin", "Ops")

                        .requestMatchers("/api/users/**", "/users/**")
                        .hasRole("Admin")

                   
                        .anyRequest().authenticated()
                )

              
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
