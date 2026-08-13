package com.hotel.fooddelivery.service;

import java.util.Map;

import com.hotel.fooddelivery.dto.LoginRequest;
import com.hotel.fooddelivery.dto.SignupRequest;

public interface AuthService {

    String register(SignupRequest request);

    Map<String, Object> login(LoginRequest request);
}