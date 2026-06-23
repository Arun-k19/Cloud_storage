package com.cloud.cloudstorage.controller;

import com.cloud.cloudstorage.model.User;
import com.cloud.cloudstorage.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody User user
    ) {
        User saved = authService.register(user);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody User loginRequest
    ) {
        Optional<User> user = authService.login(
                loginRequest.getEmail(),
                loginRequest.getPassword()
        );
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        }
        return ResponseEntity
                .status(401)
                .body("Invalid credentials!");
    }



}