package com.walletgo.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class TransferDtos {
    public static class TransferRequest {
        @NotNull public Long fromUserId;
        @NotBlank public String toUsername;
        @NotNull @Min(1) public BigDecimal amount;
        public String note;
    }

    public static class WalletResponse {
        public Long walletId;
        public Long userId;
        public String username;
        public java.math.BigDecimal balance;
        public WalletResponse(Long walletId, Long userId, String username, java.math.BigDecimal balance) {
            this.walletId = walletId; this.userId = userId; this.username = username; this.balance = balance;
        }
    }
}
