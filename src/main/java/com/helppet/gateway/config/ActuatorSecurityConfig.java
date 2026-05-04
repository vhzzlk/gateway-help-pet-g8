package com.helppet.gateway.config;

import org.springframework.context.annotation.*;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ActuatorSecurityConfig {

    /*
     * @Order(1): garante que essa SecurityFilterChain seja avaliada ANTES
     * da sua chain principal de JWT. Sem isso, o
     *  Spring aplicaria o filtro
     * JWT nos endpoints do Actuator e eles retornariam 401/403.
     *
     * EndpointRequest.toAnyEndpoint(): seletor do Spring Boot Actuator que
     * mapeia todos os endpoints registrados (health, info, metrics, etc.),
     * mais seguro do que usar antMatchers("/actuator/**") manualmente.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain actuatorSecurityChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(EndpointRequest.toAnyEndpoint())
                .authorizeHttpRequests(auth -> auth
                        // Em produção, troque por: .hasRole("ADMIN") ou .hasIpAddress("10.0.0.0/8")
                        .anyRequest().permitAll()
                )
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
