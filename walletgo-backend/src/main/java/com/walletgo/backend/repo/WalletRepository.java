package com.walletgo.backend.repo;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.walletgo.backend.model.Wallet;
import com.walletgo.backend.model.User;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByUser(User user);
}
