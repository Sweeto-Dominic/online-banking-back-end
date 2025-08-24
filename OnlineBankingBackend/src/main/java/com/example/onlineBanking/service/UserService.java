package com.example.onlineBanking.service;

import com.example.onlineBanking.modal.User;
import java.util.List;

public interface UserService {
    List<User> getAllUsers();
    User getUserById(int id);
    User createUser(User user);
    User updateUser(User user);
    void deleteUser(int id);
    List<User> searchUsers(String query);
}
