package com.diu.bussystem.service;

import com.diu.bussystem.model.User;

public interface UserService {
    void saveUser(User user);
    User findByEmail(String email);
}


