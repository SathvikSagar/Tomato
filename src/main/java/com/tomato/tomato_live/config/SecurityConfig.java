
package com.tomato.tomato_live.config;
import org.springframework.http.HttpMethod;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import jakarta.servlet.DispatcherType;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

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
        	.cors(cors -> {})
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

            	    // Allow Spring Security's async redispatch for SSE
            	    .dispatcherTypeMatchers(DispatcherType.ASYNC).permitAll()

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
            	    .requestMatchers("/api/riders/**").hasRole("RIDER")

            	    // Order creation
            	    .requestMatchers(HttpMethod.POST, "/api/orders")
            	        .hasRole("CUSTOMER")

            	    // Customer live tracking
            	    .requestMatchers(HttpMethod.GET, "/api/orders/*/track")
            	        .hasRole("CUSTOMER")

            	    // Restaurant order actions
            	    .requestMatchers(HttpMethod.POST, "/api/orders/*/accept")
            	        .hasRole("RESTAURANT")

            	    .requestMatchers(HttpMethod.POST, "/api/orders/*/ready")
            	        .hasRole("RESTAURANT")

            	    // Rider actions
            	    .requestMatchers(HttpMethod.POST, "/api/riders/*/location")
            	        .hasRole("RIDER")

            	    .requestMatchers(HttpMethod.GET, "/api/riders/*/offers")
            	        .hasRole("RIDER")

            	    .requestMatchers(HttpMethod.POST, "/api/riders/*/offers/*/accept")
            	        .hasRole("RIDER")

            	    // Restaurant menu
            	    .requestMatchers(HttpMethod.POST, "/api/restaurants/*/menu")
            	        .hasRole("RESTAURANT")
            	        
            	    .requestMatchers("/api/cart/**").hasRole("CUSTOMER")
            	    
            	    .requestMatchers(HttpMethod.POST, "/api/checkout")
            	    .hasRole("CUSTOMER")
            	    .requestMatchers("/api/cart/**").hasRole("CUSTOMER")
            	    .requestMatchers(
            	    	    HttpMethod.POST,
            	    	    "/api/riders/*/orders/*/pickup"
            	    	).hasRole("RIDER")

            	    	.requestMatchers(
            	    	    HttpMethod.POST,
            	    	    "/api/riders/*/orders/*/deliver"
            	    	).hasRole("RIDER")
            	    
            	 // Customer mock payment
            	    .requestMatchers(
            	        HttpMethod.POST,
            	        "/api/payments/*/mock-success"
            	    ).hasRole("CUSTOMER")
            	    
            	    .requestMatchers("/api/restaurant/orders/**")
            	    .hasRole("RESTAURANT")
            	    
            	    .requestMatchers("/api/riders/me").hasRole("RIDER")
            	    .requestMatchers("/api/riders/me/active-deliveries")
            	    .hasRole("RIDER")
            	    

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

@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();

    configuration.setAllowedOrigins(
    	    List.of(
    	        "http://localhost:5173",
    	        "https://tomato-live-frontend-zeta.vercel.app",
    	        "https://tomato-live-frontend-git-main-sathvik-sagars-projects.vercel.app"
    	    )
    	);

    configuration.setAllowedMethods(
        List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
    );

    configuration.setAllowedHeaders(
        List.of(
            "Authorization",
            "Content-Type",
            "Idempotency-Key",
            "X-Payment-Token",
            "X-Signature"
        )
    );

    configuration.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source =
        new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", configuration);

    return source;
}

}
