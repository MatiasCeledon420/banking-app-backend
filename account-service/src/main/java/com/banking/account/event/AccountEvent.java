package com.banking.account.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountEvent {
    private String eventType;       // ACCOUNT_CREATED, ACCOUNT_CLOSED, ACCOUNT_SUSPENDED
    private String accountId;
    private String accountNumber;
    private String ownerName;
    private String email;
    private String accountType;
    private String status;
    private LocalDateTime timestamp;
}
