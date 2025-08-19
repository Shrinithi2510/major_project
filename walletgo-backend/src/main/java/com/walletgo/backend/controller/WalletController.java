package com.walletgo.backend.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.walletgo.backend.dto.TransferDtos.*;
import com.walletgo.backend.model.Transaction;
import com.walletgo.backend.model.User;
import com.walletgo.backend.model.Wallet;
import com.walletgo.backend.service.UserService;
import com.walletgo.backend.service.WalletService;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class WalletController {
    private final UserService userService;
    private final WalletService walletService;

    public WalletController(UserService userService, WalletService walletService) {
        this.userService = userService;
        this.walletService = walletService;
    }

    @GetMapping("/wallet/{userId}")
    public ResponseEntity<?> getWallet(@PathVariable Long userId) {
        User u = userService.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Wallet w = walletService.getByUser(u);
        return ResponseEntity.ok(new WalletResponse(w.getId(), u.getId(), u.getUsername(), w.getBalance()));
    }

    @GetMapping("/transactions/{userId}")
    public ResponseEntity<?> getTransactions(@PathVariable Long userId) {
        User u = userService.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<Object> result = walletService.getHistory(u).stream().map(t -> {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", t.getId());
            m.put("fromWalletId", t.getFromWallet().getId());
            m.put("toWalletId", t.getToWallet().getId());
            m.put("amount", t.getAmount());
            m.put("type", t.getType().toString());
            m.put("note", t.getNote());
            m.put("createdAt", t.getCreatedAt().toString());
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@Validated @RequestBody TransferRequest req) {
        User from = userService.findById(req.fromUserId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        User to = userService.findByUsername(req.toUsername).orElseThrow(() -> new IllegalArgumentException("Recipient not found"));
        walletService.transfer(from, to, req.amount, req.note);
        Wallet fromWallet = walletService.getByUser(from);
        return ResponseEntity.ok(new WalletResponse(fromWallet.getId(), from.getId(), from.getUsername(), fromWallet.getBalance()));
    }
}
