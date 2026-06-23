package com.cloud.cloudstorage.service;

import com.cloud.cloudstorage.model.User;
import com.cloud.cloudstorage.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    public User register(User user) {
        return userRepository.save(user);
    }

    public Optional<User> login(
            String email, String password
    ) {
        Optional<User> user =
                userRepository.findByEmail(email);
        if (user.isPresent() && user.get()
                .getPassword().equals(password)) {
            return user;
        }
        return Optional.empty();
    }
}