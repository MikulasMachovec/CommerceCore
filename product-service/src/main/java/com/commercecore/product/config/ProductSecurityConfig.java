package com.commercecore.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class ProductSecurityConfig {

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter () {

        // 1. Create JwtGrantedAuthoritiesConverter
        JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter =
                new JwtGrantedAuthoritiesConverter();
        // 2. Configure the converter to read
        //    the JWT claim named "role"
        jwtGrantedAuthoritiesConverter.setAuthoritiesClaimName("role");
        // 3. Configure the authority prefix "ROLE_"
        //    Example: ADMIN becomes ROLE_ADMIN
        jwtGrantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");
        // 4. Create JwtAuthenticationConverter
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        // 5. Attach the authorities converter using
        //    setJwtGrantedAuthoritiesConverter(...)
        converter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter);
        // 6. Return JwtAuthenticationConverter
        return converter;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {
        return http

        // 1. Disable CSRF
        //    This is a stateless Bearer-token API
                .csrf(csfr -> csfr.disable())
        // 2. Disable form login and HTTP Basic
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
        // 3. Configure stateless session management
        //    SessionCreationPolicy.STATELESS
                .sessionManagement( session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        ))
        // 4. Configure authorization rules:
                .authorizeHttpRequests( auth -> auth
        //    GET /products/** -> permitAll()
        //    GET /actuator/health -> permitAll()
                                .requestMatchers(HttpMethod.GET,
                                        "/products/**",
                                        "/actuator/health"
                                ).permitAll()
        //    POST /products -> hasRole("ADMIN")
                                .requestMatchers(HttpMethod.POST,
                                        "/products"
                                ).hasRole("ADMIN")
        //    All other requests -> authenticated()
                                .anyRequest().authenticated()
                )
        // 5. Enable OAuth2 Resource Server JWT authentication

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                        jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)
                                ))

        // 6. Attach jwtAuthenticationConverter to JWT configuration
        //    using .jwtAuthenticationConverter(...)

        // 7. Build and return SecurityFilterChain
                .build();
    }

}
