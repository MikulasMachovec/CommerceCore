package com.commercecore.user.controller;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nimbusds.jose.jwk.RSAKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class JwksController {

    private final RSAPublicKey publicKey;

    private RSAKey buildPublicJwk() {
        return new RSAKey.Builder(publicKey)
        // Set key usage
                .keyUse(KeyUse.SIGNATURE)
        // Set signing algorithm
                .algorithm(JWSAlgorithm.RS256)
        // Set stable key ID
                .keyID("commercecore-key-1")
        // Build
                .build();
    }

    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> getJwks() {
        return new JWKSet(buildPublicJwk()).toJSONObject();
    }


}
