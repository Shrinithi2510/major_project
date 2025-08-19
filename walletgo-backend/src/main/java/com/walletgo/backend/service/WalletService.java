package com.walletgo.backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.walletgo.backend.model.Transaction;
import com.walletgo.backend.model.TxnType;
import com.walletgo.backend.model.User;
import com.walletgo.backend.model.Wallet;
import com.walletgo.backend.repo.TransactionRepository;
import com.walletgo.backend.repo.WalletRepository;

@Service
public class WalletService {
    private final WalletRepository walletRepo;
    private final TransactionRepository txnRepo;

    public WalletService(WalletRepository walletRepo, TransactionRepository txnRepo) {
        this.walletRepo = walletRepo;
        this.txnRepo = txnRepo;
    }

    public Wallet getByUser(User user) {
        return walletRepo.findByUser(user).orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
    }

    public List<Transaction> getHistory(User user) {
        Wallet w = getByUser(user);
        return txnRepo.findByFromWalletOrToWalletOrderByCreatedAtDesc(w, w);
    }

    @Transactional
    public void transfer(User fromUser, User toUser, BigDecimal amount, String note) {
        if (fromUser.getId().equals(toUser.getId())) {
            throw new IllegalArgumentException("Cannot transfer to self");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Wallet from = getByUser(fromUser);
        Wallet to = getByUser(toUser);

        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        walletRepo.save(from);
        walletRepo.save(to);

        Transaction debit = new Transaction(from, to, amount, TxnType.DEBIT, note);
        Transaction credit = new Transaction(from, to, amount, TxnType.CREDIT, note);
        txnRepo.save(debit);
        txnRepo.save(credit);
    }
}
