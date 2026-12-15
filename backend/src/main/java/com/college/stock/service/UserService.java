package com.college.stock.service;

import com.college.stock.entity.User;
import com.college.stock.enums.UserStatus;
import com.college.stock.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public List<User> findAll() {
        return repo.findAll();
    }

    public User create(User u, String rawPassword) {
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setStatus(UserStatus.ACTIVE);
        return repo.save(u);
    }
}