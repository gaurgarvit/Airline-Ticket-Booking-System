package com.airflee.authservice.controller;

import com.airflee.authservice.dto.AuthRequestDTO;
import com.airflee.authservice.dto.AuthResponseDTO;
import com.airflee.authservice.dto.GoogleAuthRequestDTO;
import com.airflee.authservice.dto.RegisterRequestDTO;
import com.airflee.authservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequestDTO requestDTO){
        authService.register(requestDTO);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public AuthResponseDTO login(@RequestBody AuthRequestDTO requestDTO){
        String token= authService.login(requestDTO);
        return new AuthResponseDTO(token);
    }

    @PostMapping("/google")
    public AuthResponseDTO googleLogin(@RequestBody GoogleAuthRequestDTO requestDTO){
        String token= authService.googleLogin(requestDTO.getIdToken());
        return new AuthResponseDTO(token);
    }
}
