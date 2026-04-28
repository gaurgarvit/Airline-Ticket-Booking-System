package com.airflee.authservice.service;

import com.airflee.authservice.config.GoogleTokenVerifier;
import com.airflee.authservice.config.JwtUtil;
import com.airflee.authservice.dto.AuthRequestDTO;
import com.airflee.authservice.dto.RegisterRequestDTO;
import com.airflee.authservice.entity.User;
import com.airflee.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

import jakarta.transaction.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final GoogleTokenVerifier googleTokenVerifier;


    @Override
    public void register(RegisterRequestDTO requestDto) {
        Optional<User> userCheck= userRepository.findByEmail(requestDto.getEmail());
        if(userCheck.isPresent()){
            throw new RuntimeException("User already exists");
        }

        String role = (requestDto.getRole() != null && !requestDto.getRole().isEmpty()) 
                ? requestDto.getRole().toUpperCase() 
                : "PASSENGER";

        User user= User.builder()
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .phone(requestDto.getPhone())
                .role(role)
                .build();

        userRepository.save(user);
    }

    @Override
    public String login(AuthRequestDTO authRequestDTO) {
        User user= userRepository.findByEmail(authRequestDTO.getEmail())
                .orElseThrow(()-> new RuntimeException("User Not Found"));

        if ("GOOGLE".equals(user.getProvider())) {
            throw new RuntimeException("Use Google login for this account");
        }


        if(!passwordEncoder.matches(authRequestDTO.getPassword(), user.getPassword())){
            throw new RuntimeException("Invalid credentials");
        }

        return jwtUtil.generateToken(user);
    }

    @Override
    public String googleLogin(String idToken) {
        var payload= googleTokenVerifier.verify(idToken);

        Boolean emailVerified = (Boolean) payload.get("email_verified");
        if (emailVerified == null || !emailVerified) {
            throw new RuntimeException("Google email is not verified");
        }

        String email= payload.getEmail();
        String name= (String) payload.get("name");

        User user = userRepository.findByEmail(email)
                .map(existing -> {
                    if (existing.getProvider() == null || existing.getProvider().isBlank()) {
                        throw new RuntimeException("This email is already registered with password login");
                    }
                    if (!"GOOGLE".equals(existing.getProvider())) {
                        throw new RuntimeException("This email is registered with another provider");
                    }
                    return existing;
                })
                .orElseGet(() -> userRepository.save(
                        User.builder()
                                .name(name)
                                .email(email)
                                .role("PASSENGER")
                                .provider("GOOGLE")
                                .build()
                ));


        return jwtUtil.generateToken(user);
    }
}
