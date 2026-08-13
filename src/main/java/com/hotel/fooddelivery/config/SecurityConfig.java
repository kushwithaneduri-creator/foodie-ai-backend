package com.hotel.fooddelivery.config;

import com.hotel.fooddelivery.security.JwtFilter;
import com.hotel.fooddelivery.security.DebugFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    // Comma-separated list, e.g. "http://localhost:5173,https://your-frontend.onrender.com"
    // Defaults to localhost:5173 for local dev if cors.allowed-origins isn't set.
    @Value("${cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/error").permitAll()
            	    .requestMatchers("/api/auth/**").permitAll()
            	    .anyRequest().access((authentication, context) -> {
            	        var authObj = authentication.get();
            	        boolean isAnonymous = authObj instanceof org.springframework.security.authentication.AnonymousAuthenticationToken;
            	        boolean granted = authObj != null && authObj.isAuthenticated() && !isAnonymous;
            	        System.out.println("CUSTOM AUTHZ CHECK SEES: " + authObj + " | GRANTED: " + granted);
            	        return new AuthorizationDecision(granted);
            	    })
            	)
            .exceptionHandling(ex -> ex
                .accessDeniedHandler((req, res, e) -> {
                    System.out.println("ACCESS DENIED: " + e.getMessage());
                    res.setStatus(403);
                })
                .authenticationEntryPoint((req, res, e) -> {
                    System.out.println("AUTH ENTRY POINT TRIGGERED: " + e.getMessage());
                    res.setStatus(401);
                })
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new DebugFilter(), AuthorizationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public FilterRegistrationBean<JwtFilter> disableAutoRegistration(JwtFilter filter) {
        FilterRegistrationBean<JwtFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}