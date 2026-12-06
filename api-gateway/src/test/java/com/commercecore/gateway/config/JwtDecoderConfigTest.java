package com.commercecore.gateway.config;

import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;


import java.time.Instant;
import java.util.List;
import java.util.UUID;

class JwtDecoderConfigTest {

    @Test
    void shouldRejectIncorrectIssuer() {

        // Arrange

        // 1. Create an instance of JwtDecoderConfig
        JwtDecoderConfig config = new JwtDecoderConfig();
        // 2. Obtain the validator through createJwtValidator()
        OAuth2TokenValidator<Jwt> validator = config.createJwtValidators();

        Instant now = Instant.now();

        // 3. Create a test JWT with Jwt.withTokenValue(...)
        Jwt jwt = Jwt.withTokenValue("test-token")
        //    - Set algorithm to RS256 in the header
                .header("alg", "RS256")
        //    - Set a valid issued-at timestamp
                .issuedAt(now)
        //    - Set an expiration in the future
                .expiresAt(now.plusSeconds(900))
        //    - Set issuer to "unknown-service"
                .issuer("unknown-service")
        //    - Set audience to "commercecore-api"
                .audience(List.of("commercecore-api"))
        //    - Set a valid subject
                .subject(UUID.randomUUID().toString())
                .build();
        // Act

        // 4. Call validator.validate(jwt)
        OAuth2TokenValidatorResult result = validator.validate(jwt);
        // Assert

        // 5. Verify the result contains validation errors
        assertThat(result.hasErrors()).isTrue();
        // 6. Verify the error relates to the issuer
        assertThat(result.getErrors()).anySatisfy(error -> {
            assertThat(error.getDescription())
                    .containsIgnoringCase("iss");
        });
    }

    @Test
    void shouldRejectIncorrectAudience() {

        // Arrange

        // 1. Create an instance of JwtDecoderConfig
        JwtDecoderConfig config = new JwtDecoderConfig();
        // 2. Obtain the validator through createJwtValidator()
        OAuth2TokenValidator<Jwt> validator = config.createJwtValidators();

        Instant now = Instant.now();

        // 3. Create a test JWT with Jwt.withTokenValue(...)
        Jwt jwt = Jwt.withTokenValue("test-token")
                //    - Set algorithm to RS256 in the header
                .header("alg", "RS256")
                //    - Set a valid issued-at timestamp
                .issuedAt(now)
                //    - Set an expiration in the future
                .expiresAt(now.plusSeconds(900))
                //    - Set issuer to commercecore-user-service
                .issuer("unknown-service")
                //    - Set audience to "unknown-api"
                .audience(List.of("unknown-api"))
                //    - Set a valid subject
                .subject(UUID.randomUUID().toString())
                .build();
        // Act

        // 4. Call validator.validate(jwt)
        OAuth2TokenValidatorResult result = validator.validate(jwt);
        // Assert

        // 5. Verify the result contains validation errors
        assertThat(result.hasErrors()).isTrue();
        // 6. Verify the error relates to the issuer
        assertThat(result.getErrors()).anySatisfy(error -> {
            assertThat(error.getDescription())
                    .containsIgnoringCase("aud");
        });
    }
}
