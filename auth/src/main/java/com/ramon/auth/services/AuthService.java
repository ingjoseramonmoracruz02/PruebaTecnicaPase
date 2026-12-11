package com.ramon.auth.services;

import com.ramon.auth.dto.LoginRequest;
import com.ramon.auth.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}