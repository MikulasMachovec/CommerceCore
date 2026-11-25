package com.commercecore.user.service;

import com.commercecore.user.dto.request.LoginRequest;
import com.commercecore.user.entity.UserEntity;
import com.commercecore.user.enums.UserStatus;
import com.commercecore.user.exception.InvalidCredentialsException;
import com.commercecore.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoginAuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private LoginAuthenticationService authenticationService;

    @Test
    void shouldAuthenticateUserWithCorrectCredentials() {

//        Arrange
        LoginRequest request = new LoginRequest(
                "AUTH@test.com",
                "TestPassword@123"
        );

        UserEntity user = new UserEntity(
                "auth@test.com",
                "stored-bcrypt-hash",
                "Test",
                "Case"
        );

        when(userRepository.findByEmail("auth@test.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )).thenReturn(true);

//        Act
        UserEntity authenticatedUser = authenticationService.authenticate(request);

//        Assert
        assertThat(authenticatedUser).isSameAs(user);
        assertThat(authenticatedUser.getStatus())
                .isEqualTo(UserStatus.ACTIVE);

        verify(userRepository).findByEmail("auth@test.com");

        verify(passwordEncoder).matches(
                request.password(),
                user.getPasswordHash()
        );
    }

    @Test
    void shouldRejectIncorrectPassword() {

//        Arrange
        LoginRequest request = new LoginRequest(
                "test@test.com",
                "WrongPassword@123"
        );

        UserEntity user = new UserEntity(
                "test@test.com",
                "stored-bcrypt-hash",
                "Test",
                "Case"
        );

        when(userRepository.findByEmail("test@test.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )).thenReturn(false);

//        Act & Assert
        assertThatThrownBy(() -> authenticationService.authenticate(request))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");

        verify(userRepository).findByEmail("test@test.com");
        verify(passwordEncoder).matches(
                request.password(),
                user.getPasswordHash()
        );
    }

    @Test
    void shouldRejectUnknownEmail() {

        // Arrange
        LoginRequest request = new LoginRequest(
                "unknown@test.com",
                "TestPassword@123"
        );

        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() ->
                authenticationService.authenticate(request)
        )
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");

        verify(userRepository).findByEmail("unknown@test.com");

        verify(passwordEncoder, never())
                .matches(anyString(), anyString());
    }


    @Test
    void shouldRejectDisabledAccount() {

        // Arrange
        LoginRequest request = new LoginRequest(
                "john@test.com",
                "TestPassword@123"
        );

        UserEntity user = new UserEntity(
                "john@test.com",
                "stored-bcrypt-hash",
                "John",
                "Doe"
        );

        user.setStatus(UserStatus.DISABLED);

        when(userRepository.findByEmail("john@test.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "TestPassword@123",
                "stored-bcrypt-hash"
        )).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() ->
                authenticationService.authenticate(request)
        )
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");

        verify(passwordEncoder).matches(
                "TestPassword@123",
                "stored-bcrypt-hash"
        );
    }

}
