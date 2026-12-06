package com.commercecore.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;

import java.util.List;

@Configuration
public class JwtDecoderConfig {

    private static final String EXPECTED_ISSUER = "commercecore-user-service";
    private static final String EXPECTED_AUDIENCE = "commercecore-api";
    private static final String JWKS_ENDPOINT = "http://localhost:8081/.well-known/jwks.json";

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        // Create NimbusReactiveJwtDecoder
        //    using the User Service JWKS URL
        NimbusReactiveJwtDecoder jwtDecoder =
                NimbusReactiveJwtDecoder
                        .withJwkSetUri(JWKS_ENDPOINT)
                        // 2. Configure the decoder to accept RS256
                        .jwsAlgorithm(SignatureAlgorithm.RS256)
                        .build();


        // Attach the validator to the decoder
        jwtDecoder.setJwtValidator(createJwtValidators());
        // Return the configured decoder
        return jwtDecoder;
    }

    OAuth2TokenValidator<Jwt> createJwtValidators() {

        // 1. Create the standard validators,
        // including issuer and timestamp validation
        OAuth2TokenValidator<Jwt> defaultValidator =
                JwtValidators.createDefaultWithIssuer(EXPECTED_ISSUER);

        // 2. Create the audience validator
        OAuth2TokenValidator<Jwt> audienceValidator = jwt ->{
            List<String> audiences = jwt.getAudience();
            if (audiences != null && audiences.contains(EXPECTED_AUDIENCE)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Missing required audience", null)
            );
        };
        return new DelegatingOAuth2TokenValidator<>(defaultValidator, audienceValidator);
    }
}
