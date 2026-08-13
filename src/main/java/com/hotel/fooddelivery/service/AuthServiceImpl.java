package com.hotel.fooddelivery.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hotel.fooddelivery.dto.LoginRequest;
import com.hotel.fooddelivery.dto.SignupRequest;
import com.hotel.fooddelivery.entity.LoginHistory;
import com.hotel.fooddelivery.entity.User;
import com.hotel.fooddelivery.repository.LoginHistoryRepository;
import com.hotel.fooddelivery.repository.UserRepository;
import com.hotel.fooddelivery.security.JwtUtil;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private LoginHistoryRepository loginHistoryRepository;

    @Override
    public String register(SignupRequest request) {

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        repository.save(user);

        return "User Registered Successfully";
    }

    @Override
    public Map<String, Object> login(LoginRequest request) {
        Optional<User> optionalUser = repository.findByEmail(request.getEmail());
        Map<String, Object> result = new HashMap<>();

        if (optionalUser.isEmpty()) {
            result.put("error", "User Not Found");
            return result;
        }

        User user = optionalUser.get();
        if (!user.getPassword().equals(request.getPassword())) {
            result.put("error", "Invalid Password");
            return result;
        }

        LoginHistory history = new LoginHistory();
        history.setUser(user);
        history.setLoginTime(LocalDateTime.now());
        loginHistoryRepository.save(history);

        String token = jwtUtil.generateToken(user.getEmail());
        result.put("token", token);
        result.put("email", user.getEmail());
        result.put("fullName", user.getFullName());
        return result;
    }

}