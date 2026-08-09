package com.banking.account.dto;

import com.banking.account.model.Account;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Owner name is required")
        private String ownerName;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotNull(message = "Account type is required")
        private Account.AccountType accountType;

        @DecimalMin(value = "0.0", message = "Initial deposit cannot be negative")
        private BigDecimal initialDeposit;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String id;
        private String ownerName;
        private String accountNumber;
        private String email;
        private Account.AccountType accountType;
        private BigDecimal balance;
        private Account.AccountStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BalanceUpdateRequest {
        @NotNull(message = "Amount is required")
        private BigDecimal amount;

        @NotBlank(message = "Operation type is required")
        private String operationType; // CREDIT or DEBIT
    }
}
