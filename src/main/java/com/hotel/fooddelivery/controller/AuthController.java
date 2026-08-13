package com.hotel.fooddelivery.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hotel.fooddelivery.dto.LoginRequest;
import com.hotel.fooddelivery.dto.SignupRequest;
import com.hotel.fooddelivery.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService service;

    @PostMapping("/signup")
    public String signup(@RequestBody SignupRequest request) {

        return service.register(request);

    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Map<String, Object> result = service.login(request);
        if (result.containsKey("error")) {
            return ResponseEntity.status(401).body(result.get("error"));
        }
        return ResponseEntity.ok(result);
    }

}