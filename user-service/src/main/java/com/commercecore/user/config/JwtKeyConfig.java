package com.commercecore.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JwtKeyConfig {

    @Bean
    public RSAPrivateKey rsaPrivateKey(
            @Value("${JWT_PRIVATE_KEY_PATH}") String path
    ) throws Exception {
       byte[] keyBytes = readPem(path);

       KeyFactory keyFactory = KeyFactory.getInstance("RSA");

       return (RSAPrivateKey) keyFactory.generatePrivate(
               new PKCS8EncodedKeySpec(keyBytes)
       );
    }
    @Bean
    public RSAPublicKey rsaPublicKey(
            @Value("${JWT_PUBLIC_KEY_PATH}") String path
    ) throws Exception {

        byte[] keyBytes = readPem(path);

        KeyFactory keyFactory = KeyFactory.getInstance("RSA");

        return (RSAPublicKey) keyFactory.generatePublic(
                new X509EncodedKeySpec(keyBytes)
        );
    }

    private byte[] readPem(String path) throws Exception{
        String pem = Files.readString(
                Paths.get(path),
                StandardCharsets.US_ASCII
        );
        String base64 = pem
                .replaceAll("-----BEGIN [A-Z ]+-----", "")
                .replaceAll("-----END [A-Z ]+-----", "")
                .replaceAll("\\s", "");

        return Base64.getDecoder().decode(base64);
    }


}
