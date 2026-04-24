package com.airflee.authservice.service;

import com.airflee.authservice.dto.AuthRequestDTO;
import com.airflee.authservice.dto.RegisterRequestDTO;

public interface AuthService {
    void register(RegisterRequestDTO requestDto);
    String login(AuthRequestDTO authRequestDTO);
    String googleLogin(String idToken);
}
