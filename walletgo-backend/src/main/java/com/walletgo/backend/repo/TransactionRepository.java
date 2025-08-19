package com.walletgo.backend.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.walletgo.backend.model.Transaction;
import com.walletgo.backend.model.Wallet;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByFromWalletOrToWalletOrderByCreatedAtDesc(Wallet from, Wallet to);
}
