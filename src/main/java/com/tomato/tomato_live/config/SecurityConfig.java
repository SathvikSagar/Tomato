
package com.tomato.tomato_live.config;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.tomato.tomato_live.auth.filter.JwtAuthenticationFilter;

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

            .authorizeHttpRequests(auth -> auth

            	    // Public endpoints
            	    .requestMatchers(
            	        "/api/auth/register/**",
            	        "/api/auth/login",
            	        "/docs/**",
            	        "/v3/api-docs/**"
            	    ).permitAll()

            	    // Admin
            	    .requestMatchers("/api/admin/**").hasRole("ADMIN")

            	    // Customer
            	    .requestMatchers("/api/customer/**").hasRole("CUSTOMER")

            	    // Restaurant
            	    .requestMatchers("/api/restaurant/**").hasRole("RESTAURANT")

            	    // Rider
            	    .requestMatchers("/api/rider/**").hasRole("RIDER")

            	    // Order creation
            	    .requestMatchers(HttpMethod.POST, "/api/orders").hasRole("CUSTOMER")
            	    
            	    .requestMatchers(HttpMethod.POST, "/api/orders/*/accept")
            	    .hasRole("RESTAURANT")

            	    .requestMatchers(HttpMethod.POST, "/api/orders/*/ready")
            	    .hasRole("RESTAURANT")
            	    
            	    .requestMatchers(HttpMethod.POST, "/api/riders/*/location")
            	    .hasRole("RIDER")
            	    
            	    .requestMatchers(HttpMethod.GET, "/api/riders/*/offers")
            	    .hasRole("RIDER")
            	    
            	    .requestMatchers(
            	    	    HttpMethod.POST,
            	    	    "/api/riders/*/offers/*/accept"
            	    	).hasRole("RIDER")
            	    .requestMatchers(
            	    	    HttpMethod.POST,
            	    	    "/api/restaurants/*/menu"
            	    	).hasRole("RESTAURANT")

            	    // Everything else
            	    .anyRequest().authenticated()
            	)

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            )
        .exceptionHandling(exception -> exception
        	    .authenticationEntryPoint(
        	        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
        	    )
        	);

        return http.build();
    }
}
