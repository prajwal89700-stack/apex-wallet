package com.prajwal.apexwallet.controller;

import com.prajwal.apexwallet.dto.AuthRequest;
import com.prajwal.apexwallet.entity.User;
import com.prajwal.apexwallet.repository.UserRepository;
import com.prajwal.apexwallet.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public Map<String, String> register(@Valid @RequestBody AuthRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
            String hash = passwordEncoder.encode(request.password());
            userRepository.save(new User(request.username(), hash));
            return Map.of("message", "User registered successfully");
        }

        @PostMapping("/login")
        public Map<String, String> login (@Valid @RequestBody AuthRequest request){
            User user = userRepository.findByUsername(request.username())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
            if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
                throw new IllegalArgumentException("Invalid username or password");
            }
                String token = jwtService.generateToken(user.getUsername());
                return Map.of("token", token);
            }
}
