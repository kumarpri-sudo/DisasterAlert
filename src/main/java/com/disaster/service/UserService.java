package com.disaster.service;

import java.util.List;
import com.disaster.model.User;

public interface UserService {
    User findByEmail(String email);
    User saveUser(User user);
    
    // Sirf method define karein, body nahi
    List<User> getAllUsers(); 
}