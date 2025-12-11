package com.rupesh.service;

import com.rupesh.response.SignUpRequest;
import com.rupesh.response.UserResponse;

public interface AuthService {
    UserResponse registerUser(SignUpRequest request);
}
