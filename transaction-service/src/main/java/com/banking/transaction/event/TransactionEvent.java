package com.banking.transaction.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEvent {
    private String eventType;           // TRANSACTION_COMPLETED, TRANSACTION_FAILED
    private String transactionId;
    private String referenceNumber;
    private String transactionType;     // DEPOSIT, WITHDRAWAL, TRANSFER
    private BigDecimal amount;
    private String sourceAccountId;
    private String destinationAccountId;
    private String status;
    private String description;
    private LocalDateTime timestamp;
}
