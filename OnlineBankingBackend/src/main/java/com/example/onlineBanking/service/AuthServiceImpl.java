package com.example.onlineBanking.service;

import com.example.onlineBanking.dto.LoginRequest;
import com.example.onlineBanking.exception.ResourceNotFoundException;
import com.example.onlineBanking.modal.User;
import com.example.onlineBanking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Override // This annotation confirms you are implementing the interface method
    @Transactional
    public User authenticateUser(LoginRequest loginRequest) {
    	System.out.println("Inside authenticate user");
    	 System.out.println("User name is "+loginRequest.getUsername());
         System.out.println("Password is "+ loginRequest.getPassword());
//         System.out.println(userRepository.findByUsername(loginRequest.getUsername()));
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid username or password"));
        System.out.println("User name is "+loginRequest.getUsername());
        System.out.println("Password is "+ loginRequest.getPassword());

        boolean isPasswordCorrect = loginRequest.getPassword().equals(user.getPassword());
        System.out.println(isPasswordCorrect);

        if (isPasswordCorrect) {
        	System.out.println("Inside sucess login");
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            return user;
        } else {
            throw new ResourceNotFoundException("Invalid username or password");
        }
    }
}