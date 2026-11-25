package com.commercecore.user.repository;

import com.commercecore.user.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.Optional;

import com.commercecore.user.entity.UserEntity;
import com.commercecore.user.enums.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class UserRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static final MySQLContainer mysql =
            new MySQLContainer("mysql:8.4");

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldConnectToMySqlAndCreateUsersTable() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData()
                    .getDatabaseProductName())
                    .isEqualTo("MySQL");

            try (ResultSet tables =
                    connection.getMetaData().getTables(
                            null,
                            null,
                            null,
                            null)) {
                assertThat(tables.next()).isTrue();
            }
        }
    }

    @Test
    void  shouldSaveAndFindUserByEmail() {
//        Arrange
        UserEntity user = new UserEntity(
                "test@example.com",
                "test-password-hash",
                "John",
                "Doe"
        );
//        Act
        UserEntity savedUser = userRepository.saveAndFlush(user);

        Optional<UserEntity> foundUser =
                userRepository.findByEmail("test@example.com");
//        Assert
        assertThat(savedUser.getId()).isNotNull();

        assertThat(foundUser).isPresent();

        assertThat(foundUser.get().getId())
                .isEqualTo(savedUser.getId());

        assertThat(foundUser.get().getEmail())
                .isEqualTo("test@example.com");

        assertThat(foundUser.get().getRole())
                .isEqualTo(UserRole.CUSTOMER);

        assertThat(foundUser.get().getStatus())
                .isEqualTo(UserStatus.ACTIVE);
    }


    @Test
    void shouldCheckWhetherEmailExists() {

        // Arrange
        UserEntity user = new UserEntity(
                "existing@example.com",
                "test-password-hash",
                "Jane",
                "Doe"
        );

        userRepository.saveAndFlush(user);

        // Act
        boolean existingEmail =
                userRepository.existsByEmail("existing@example.com");

        boolean unknownEmail =
                userRepository.existsByEmail("unknown@example.com");

        // Assert
        assertThat(existingEmail).isTrue();
        assertThat(unknownEmail).isFalse();
    }


    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {

        // Act
        Optional<UserEntity> result =
                userRepository.findByEmail("missing@example.com");

        // Assert
        assertThat(result).isEmpty();
    }


    @Test
    void shouldRejectDuplicateEmail() {

        // Arrange
        UserEntity firstUser = new UserEntity(
                "duplicate@example.com",
                "first-password-hash",
                "John",
                "Doe"
        );

        UserEntity secondUser = new UserEntity(
                "duplicate@example.com",
                "second-password-hash",
                "Jane",
                "Smith"
        );

        // Persist the first user
        userRepository.saveAndFlush(firstUser);

        // Act & Assert
        assertThatThrownBy(() ->
                userRepository.saveAndFlush(secondUser)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

}