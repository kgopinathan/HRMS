package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.AuthRequest;
import com.hrms.hrms_backend.dto.AuthResponse;
import com.hrms.hrms_backend.dto.RegisterRequest;
import com.hrms.hrms_backend.entity.User;
import com.hrms.hrms_backend.repository.UserRepository;
import com.hrms.hrms_backend.security.JwtUtil;
import com.hrms.hrms_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public User register(@RequestBody RegisterRequest request) {

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setDepartment(request.getDepartment());

        return userService.registerUser(user);
    }
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {

        User user = userService.login(request.getEmail(), request.getPassword());

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponse(token);
    }

    @GetMapping("/profile")
    public User getProfile(org.springframework.security.core.Authentication authentication) {
        return userService.getProfile(authentication.getName());
    }

    @GetMapping("/validate")
    public String validate() {
        return "valid";
    }
    @GetMapping("/hr/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}