package com.commercecore.user.service;

import com.commercecore.user.dto.request.RegisterRequest;
import com.commercecore.user.dto.response.RegisterResponse;

public interface UserService {
    RegisterResponse register(RegisterRequest registerRequest);
}
