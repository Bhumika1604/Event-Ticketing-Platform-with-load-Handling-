package com.eventticket.service;

import com.eventticket.dto.RegisterDto;
import com.eventticket.entity.User;

import java.util.List;

public interface UserService {
    User register(RegisterDto dto);
    User findByEmail(String email);
    User findById(Long id);
    List<User> findAll();
    void toggleEnabled(Long id);
    void deleteUser(Long id);
    long countUsers();
}
