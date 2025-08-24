package com.example.onlineBanking.service;

import com.example.onlineBanking.dto.LoginRequest;
import com.example.onlineBanking.modal.User;

public interface AuthService {
    // This is the required method signature
    User authenticateUser(LoginRequest loginRequest);
}