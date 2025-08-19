package com.walletgo.backend.service;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.walletgo.backend.model.User;
import com.walletgo.backend.model.Wallet;
import com.walletgo.backend.repo.UserRepository;
import com.walletgo.backend.repo.WalletRepository;
import com.walletgo.backend.util.PasswordUtil;

@Service
public class UserService {
    private final UserRepository userRepo;
    private final WalletRepository walletRepo;

    public UserService(UserRepository userRepo, WalletRepository walletRepo) {
        this.userRepo = userRepo;
        this.walletRepo = walletRepo;
    }

    @Transactional
    public User register(String username, String rawPassword) {
        if (userRepo.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already taken");
        }
        User u = new User(username, PasswordUtil.hash(rawPassword));
        userRepo.save(u);
        Wallet w = new Wallet(u);
        walletRepo.save(w);
        return u;
    }

    public Optional<User> findByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    public Optional<User> findById(Long id) { return userRepo.findById(id); }

    public boolean verifyPassword(User u, String rawPassword) {
        return u.getPasswordHash().equals(PasswordUtil.hash(rawPassword));
    }
}
