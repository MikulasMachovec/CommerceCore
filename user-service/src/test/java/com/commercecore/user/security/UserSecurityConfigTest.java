package com.commercecore.user.security;

import org.junit.jupiter.api.Test;

class UserSecurityConfigTest {

    @Test
    void shouldAllowPublicAuthEndpoints() {

        // 1. Send an unauthenticated request to a public endpoint

        // 2. Verify the request is not rejected for missing JWT
        //    (it may still fail validation or credentials)
    }

    @Test
    void shouldRejectUnauthenticatedProtectedEndpoint() {

        // 1. Send a request to an existing protected endpoint

        // 2. Verify HTTP 401 Unauthorized
    }
}
