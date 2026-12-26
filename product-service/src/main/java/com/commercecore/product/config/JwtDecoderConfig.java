package com.commercecore.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.util.List;

@Configuration
public class JwtDecoderConfig {
    private static final String JWKS_ENDPOINT =
            "http://localhost:8081/.well-known/jwks.json";

    private static final String EXPECTED_ISSUER =
            "commercecore-user-service";

    private static final String EXPECTED_AUDIENCE =
            "commercecore-api";

    @Bean
    public JwtDecoder jwtDecoder() {

        // 1. Create a NimbusJwtDecoder using JWKS_ENDPOINT
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(JWKS_ENDPOINT)
                // 2. Configure the decoder to accept RS256
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                // 3. Build the decoder
                .build();

        // 4. Create default JWT validators
        //    using JwtValidators.createDefaultWithIssuer(...)
        //    This includes expiration validation
        OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(EXPECTED_ISSUER);
        // 5. Create a custom audience validator:
        //    - Read jwt.getAudience()
        //    - Check whether EXPECTED_AUDIENCE is present
        //    - Return OAuth2TokenValidatorResult.success()
        //      when valid
        //    - Otherwise, return failure with OAuth2Error
        OAuth2TokenValidator<Jwt> withAudience = jwt -> {
          List<String> audiences = jwt.getAudience();
          if (audiences != null && audiences.contains(EXPECTED_AUDIENCE)) {
              return OAuth2TokenValidatorResult.success();
          }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Missing required audience",
                            null
                    )
            );
        };
        // 6. Combine both validators using
        //    DelegatingOAuth2TokenValidator<Jwt>
        OAuth2TokenValidator<Jwt> validator =
                new DelegatingOAuth2TokenValidator<>(
                        withIssuer, withAudience);
        // 7. Attach the combined validator
        //    using decoder.setJwtValidator(...)
        decoder.setJwtValidator(validator);
        // 8. Return the configured decoder
        return decoder;
    }

}
