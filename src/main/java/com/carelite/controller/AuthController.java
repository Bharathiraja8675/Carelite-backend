package com.carelite.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.carelite.entity.User;
import com.carelite.service.UserService;
import com.carelite.util.JwtUtil;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserService userService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    // ✅ REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        if (user.getPhone() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Phone & Password required"
            ));
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userService.saveUser(user);

        String token = jwtUtil.generateToken(savedUser.getPhone());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "user", savedUser
        ));
    }

    // ✅ LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {

        String phone = body.get("phone");
        String password = body.get("password");

        if (phone == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Phone & Password required"
            ));
        }

        User user = userService.findByPhone(phone).orElse(null);

        if (user == null) {
            return ResponseEntity.status(401).body(Map.of(
                    "message", "Invalid phone number"
            ));
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of(
                    "message", "Invalid password"
            ));
        }

        String token = jwtUtil.generateToken(user.getPhone());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "user", user
        ));
    }
}
