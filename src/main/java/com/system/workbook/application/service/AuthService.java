package com.system.workbook.application.service;

import com.system.workbook.infrastructure.dto.LoginRequest;
import com.system.workbook.infrastructure.dto.RegisterRequest;

public interface AuthService {
    void register(RegisterRequest request);
    String login(LoginRequest request);
}