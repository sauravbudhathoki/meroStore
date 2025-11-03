package com.merostore.controller;

import com.merostore.dto.*;
import com.merostore.dto.Auth.AuthRequestDto;
import com.merostore.dto.Auth.AuthResponseDto;
import com.merostore.entity.User;
import com.merostore.security.JwtUtil;
import com.merostore.service.UserService;
import com.merostore.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepo;

    public AuthController(UserService userService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder, UserRepository userRepo) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.userRepo = userRepo;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDto req) {
        User u = userService.register(req);
        return ResponseEntity.ok(u);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequestDto req) {
        var userOpt = userRepo.findByEmail(req.getEmail());
        if (userOpt.isEmpty()) return ResponseEntity.status(401).body("Invalid credentials");
        var u = userOpt.get();
        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
        String token = jwtUtil.generateToken(u.getUserId(), u.getEmail(), u.getRole());
        AuthResponseDto resp = new AuthResponseDto(token, System.currentTimeMillis() + 86400000L, u.getUserId(), u.getEmail(),u.getRole());
        return ResponseEntity.ok(resp);
    }
}
