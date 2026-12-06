package com.commercecore.user.service;

import com.commercecore.user.entity.UserEntity;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPrivateKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtTokenService {

    private static final String ISSUER = "commercecore-user-service";
    private static final String AUDIENCE = "commercecore-api";
    private static final String KID = "commercecore-key-1";

    public static final long ACCESS_TOKEN_EXPIRATION_SECONDS = 900;

    private final RSAPrivateKey privateKey;

    public String generateAccessToken(UserEntity user) {
        Instant now = Instant.now();
        Instant expiration = now.plus(Duration.ofSeconds(ACCESS_TOKEN_EXPIRATION_SECONDS));

        return Jwts.builder()
                .header()
                    .keyId(KID)
                    .and()
                .issuer(ISSUER)
                .subject(user.getId().toString())
                .audience()
                    .add(AUDIENCE)
                    .and()
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }
}
