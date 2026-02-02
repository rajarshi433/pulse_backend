package com.pulse.config.security;

import com.pulse.security.filter.JwtAuthFilter;
import com.pulse.security.filter.JwtAuthenticationEntryPoint;
import com.pulse.security.filter.TenantMembershipFilter;
import com.pulse.security.filter.TenantResolutionFilter;
import com.pulse.util.LoggerUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final TenantResolutionFilter tenantResolutionFilter;
    private final TenantMembershipFilter tenantMembershipFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final CorsConfig corsConfig;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, TenantResolutionFilter tenantResolutionFilter, TenantMembershipFilter tenantMembershipFilter, JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint, CorsConfig corsConfig) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.tenantResolutionFilter = tenantResolutionFilter;
        this.tenantMembershipFilter = tenantMembershipFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.corsConfig = corsConfig;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        LoggerUtil.info(SecurityConfig.class, "Entering:: security confing filter chain");

        http
                .cors(cors -> cors.configurationSource(corsConfig.corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth ->
                        auth.requestMatchers(Secrets.PATH_PREFIX + "/auth/**", Secrets.PATH_PREFIX + "/ping").permitAll()
                                .anyRequest().authenticated()
                )
                .addFilterBefore(tenantResolutionFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(jwtAuthFilter, TenantResolutionFilter.class)
                .addFilterAfter(tenantMembershipFilter, JwtAuthFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                );

        LoggerUtil.info(SecurityConfig.class, "Exiting:: security confing filter chain");

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}