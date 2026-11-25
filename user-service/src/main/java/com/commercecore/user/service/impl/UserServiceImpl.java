package com.commercecore.user.service.impl;

import com.commercecore.user.dto.request.RegisterRequest;
import com.commercecore.user.dto.response.RegisterResponse;
import com.commercecore.user.entity.UserEntity;
import com.commercecore.user.exception.DuplicateEmailException;
import com.commercecore.user.repository.UserRepository;
import com.commercecore.user.service.UserService;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public RegisterResponse register(RegisterRequest registerRequest) {

//        1. normalize input
        String email = registerRequest.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String firstName = registerRequest.firstName();
        String lastName = registerRequest.lastName();

//        2. Verify email availability
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }

//        3. Hash password
        String passwordHash =
                passwordEncoder.encode(registerRequest.password());

//        4.Create user entity
        UserEntity user = new UserEntity(
                email,
                passwordHash,
                firstName,
                lastName
        );

//        5. Save user
        UserEntity savedUser;

        try{
            savedUser = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            if (isDuplicateEmailConstraint(ex)) {
                throw new DuplicateEmailException();
            }
            throw  ex;
        }

//        6. Map to response
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getCreatedAt()
        );
    }

    private boolean isDuplicateEmailConstraint(Throwable ex) {
        Throwable current = ex;

        while (current != null) {
            if (current instanceof
                    org.hibernate.exception.ConstraintViolationException violation) {

                String constrainName = violation.getConstraintName();

                return constrainName !=null &&
                        (constrainName.equalsIgnoreCase("uk_user_email")
                        || constrainName.equalsIgnoreCase("email"));
            }
            current = current.getCause();
        }
        return false;
    }

}
