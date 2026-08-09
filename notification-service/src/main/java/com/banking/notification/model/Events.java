package com.banking.notification.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Events {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountEvent {
        private String eventType;
        private String accountId;
        private String accountNumber;
        private String ownerName;
        private String email;
        private String accountType;
        private String status;
        private LocalDateTime timestamp;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionEvent {
        private String eventType;
        private String transactionId;
        private String referenceNumber;
        private String transactionType;
        private BigDecimal amount;
        private String sourceAccountId;
        private String destinationAccountId;
        private String status;
        private String description;
        private LocalDateTime timestamp;
    }
}
