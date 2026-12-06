package com.commercecore.user.service;

import com.commercecore.user.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


class JwtTokenServiceTest {

    @Test
    void shouldGenerateValidToken() throws Exception {
//        Arrange
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();

        JwtTokenService jwtTokenService =
                new JwtTokenService(privateKey);

        UUID userId = UUID.randomUUID();

        UserEntity user = new UserEntity(
                "john@test.com",
                "stored-bcrypt-hash",
                "John",
                "Doe"
        );

        user.setId(userId);

        Instant beforeGeneration = Instant.now();

//        Act: Generate the JWT
        String token =
                jwtTokenService.generateAccessToken(user);

        Instant afterGeneration = Instant.now();

//        Verify signature using public key
        Jws<Claims> parsedJwt = Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token);

        Claims claims = parsedJwt.getPayload();

//        Verify: KID is present and correct
        assertThat(parsedJwt.getHeader().getKeyId())
                .isEqualTo("commercecore-key-1");

//        Assert: Signature algorithm
        assertThat(parsedJwt.getHeader().getAlgorithm())
                .isEqualTo("RS256");

//        Assert: User identity and role
        assertThat(claims.getSubject())
                .isEqualTo(userId.toString());

        assertThat(claims.get("role", String.class))
                .isEqualTo("CUSTOMER");

//        Assert: Issuer and audience
        assertThat(claims.getIssuer())
                .isEqualTo("commercecore-user-service");

        assertThat(claims.getAudience())
                .contains("commercecore-api");

//        Assert: Expiration
        Instant issuedAt = claims.getIssuedAt().toInstant();
        Instant expiresAt = claims.getExpiration().toInstant();

        assertThat(issuedAt)
                .isBetween(
                        beforeGeneration.minusSeconds(1),
                        afterGeneration
                );

        assertThat(Duration.between(issuedAt, expiresAt))
                .isEqualTo(Duration.ofMinutes(15));

    }

}
