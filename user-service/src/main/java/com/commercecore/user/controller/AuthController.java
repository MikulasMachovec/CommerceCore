package com.commercecore.user.controller;

import com.commercecore.user.dto.request.LoginRequest;
import com.commercecore.user.dto.request.RegisterRequest;
import com.commercecore.user.dto.response.LoginResponse;
import com.commercecore.user.dto.response.RegisterResponse;
import com.commercecore.user.entity.UserEntity;
import com.commercecore.user.service.JwtTokenService;
import com.commercecore.user.service.LoginAuthenticationService;
import com.commercecore.user.service.UserService;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@OpenAPIDefinition(
        servers = {
                @Server(
                        url = "http://localhost:8080",
                        description = "API Gateway"
                ),
                @Server(
                        url = "http://localhost:8081",
                        description = "User Service"
                )
        }
)
public class AuthController {

    private final UserService userService;
    private final LoginAuthenticationService loginAuthenticationService;
    private final JwtTokenService jwtTokenService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response = userService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ){
//        Authenticate credentials
        UserEntity user =
                loginAuthenticationService.authenticate(request);

//        Generate signed JWT
        String accessToken =
                jwtTokenService.generateAccessToken(user);

//        Create response
        LoginResponse response = new LoginResponse(
                accessToken,
                "Bearer",
                jwtTokenService.ACCESS_TOKEN_EXPIRATION_SECONDS
        );

        return ResponseEntity.ok(response);
    }
}
