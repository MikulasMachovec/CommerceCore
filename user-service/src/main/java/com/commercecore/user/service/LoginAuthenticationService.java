package com.commercecore.user.service;

import com.commercecore.user.dto.request.LoginRequest;
import com.commercecore.user.entity.UserEntity;
import com.commercecore.user.enums.UserStatus;
import com.commercecore.user.exception.InvalidCredentialsException;
import com.commercecore.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class LoginAuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserEntity authenticate(LoginRequest loginRequest) {

//        1. Normalize email
        String email = loginRequest.email()
                .trim()
                .toLowerCase(Locale.ROOT);

//        2. Find User
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

//        3. Verify password
        if (!passwordEncoder.matches(
                loginRequest.password(),
                user.getPasswordHash()
        )) {
            throw new InvalidCredentialsException();
        }

//        4. Verify account status
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new InvalidCredentialsException();
        }

        return user;
    }

}
