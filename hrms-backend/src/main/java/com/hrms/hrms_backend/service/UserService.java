package com.hrms.hrms_backend.service;

import com.hrms.hrms_backend.entity.User;

public interface UserService {

    User registerUser(User user);

    User login(String email, String password);

    User getProfile(String email);
}