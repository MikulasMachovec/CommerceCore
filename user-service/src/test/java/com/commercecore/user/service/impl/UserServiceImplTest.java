package com.commercecore.user.service.impl;

import com.commercecore.user.dto.request.RegisterRequest;
import com.commercecore.user.dto.response.RegisterResponse;
import com.commercecore.user.entity.UserEntity;
import com.commercecore.user.exception.DuplicateEmailException;
import com.commercecore.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldRegisterUserSuccessfully() {
//        Arrange
        RegisterRequest request = new RegisterRequest(
                "John",
                "Doe",
                "john@test.com",
                "TestPassword@123"
        );

        UUID userId = UUID.randomUUID();

        when(userRepository.existsByEmail("john@test.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("TestPassword@123"))
                .thenReturn("hashed-password");

        when(userRepository.saveAndFlush(any(UserEntity.class)))
                .thenAnswer(invocation -> {
                    UserEntity user = invocation.getArgument(0);

                    user.setId(userId);
                    user.setCreatedAt(java.time.Instant.now());

                    return user;
                });
//        Act
        RegisterResponse response = userService.register(request);

//        Assert
        assertThat(response.id()).isEqualTo(userId);
        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Doe");
        assertThat(response.email()).isEqualTo("john@test.com");
        assertThat(response.createdAt()).isNotNull();

        verify(userRepository).existsByEmail("john@test.com");
        verify(passwordEncoder).encode("TestPassword@123");
        verify(userRepository).saveAndFlush(any(UserEntity.class));
    }

    @Test
    void shouldNormalizeEmailBeforeSaving() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "John",
                "Doe",
                "  JOHN@Test.COM  ",
                "TestPassword@123"
        );

        when(passwordEncoder.encode("TestPassword@123"))
                .thenReturn("hashed-password");

        when(userRepository.saveAndFlush(any(UserEntity.class)))
                .thenAnswer(invocation -> {
                    UserEntity user = invocation.getArgument(0);
                    user.setId(UUID.randomUUID());
                    user.setCreatedAt(Instant.now());
                    return user;
                });

        // Act
        RegisterResponse response = userService.register(request);

        // Assert
        ArgumentCaptor<UserEntity> userCaptor =
                ArgumentCaptor.forClass(UserEntity.class);

        verify(userRepository)
                .existsByEmail("john@test.com");

        verify(userRepository)
                .saveAndFlush(userCaptor.capture());

        UserEntity savedUser = userCaptor.getValue();

        assertThat(savedUser.getEmail())
                .isEqualTo("john@test.com");

        assertThat(response.email())
                .isEqualTo("john@test.com");
    }

    @Test
    void shouldEncodePasswordBeforeSaving() {

        // Arrange
        String rawPassword = "TestPassword@123";
        String encodedPassword = "encoded-password-value";

        RegisterRequest request = new RegisterRequest(
                "John",
                "Doe",
                "john@test.com",
                rawPassword
        );

        when(passwordEncoder.encode(rawPassword))
                .thenReturn(encodedPassword);

        when(userRepository.saveAndFlush(any(UserEntity.class)))
                .thenAnswer(invocation -> {
                    UserEntity user = invocation.getArgument(0);

                    user.setId(UUID.randomUUID());
                    user.setCreatedAt(Instant.now());

                    return user;
                });

        // Act
        userService.register(request);

        // Assert
        ArgumentCaptor<UserEntity> userCaptor =
                ArgumentCaptor.forClass(UserEntity.class);

        verify(passwordEncoder).encode(rawPassword);

        verify(userRepository)
                .saveAndFlush(userCaptor.capture());

        UserEntity savedUser = userCaptor.getValue();

        assertThat(savedUser.getPasswordHash())
                .isEqualTo(encodedPassword);

        assertThat(savedUser.getPasswordHash())
                .isNotEqualTo(rawPassword);
    }

    @Test
    void shouldRejectRegistrationWhenEmailAlreadyExists() {
//        Arrange
        RegisterRequest request = new RegisterRequest(
                "Test",
                "User",
                "used@email.com",
                "TestPassword@123"
        );

        when((userRepository.existsByEmail("used@email.com")))
                .thenReturn(true);

//        Act & Assert
        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessage("Email already exists");

        verify(userRepository).existsByEmail("used@email.com");
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).saveAndFlush(any(UserEntity.class));

    }
}
