package com.banking.notification.service;

import com.banking.notification.model.Events;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    public void sendAccountNotification(Events.AccountEvent event) {
        String message = switch (event.getEventType()) {
            case "ACCOUNT_CREATED" -> String.format(
                    "Welcome %s! Your %s account (%s) has been created successfully.",
                    event.getOwnerName(), event.getAccountType(), event.getAccountNumber());
            case "ACCOUNT_SUSPENDED" -> String.format(
                    "Dear %s, your account (%s) has been suspended. Please contact support.",
                    event.getOwnerName(), event.getAccountNumber());
            case "ACCOUNT_CLOSED" -> String.format(
                    "Dear %s, your account (%s) has been closed. Thank you for banking with us.",
                    event.getOwnerName(), event.getAccountNumber());
            default -> "Account update notification for " + event.getAccountNumber();
        };

        log.info("[NOTIFICATION] TO: {} | SUBJECT: Account Update | MESSAGE: {}", event.getEmail(), message);
    }

    public void sendTransactionNotification(Events.TransactionEvent event) {
        String message = switch (event.getEventType()) {
            case "TRANSACTION_COMPLETED" -> buildCompletedMessage(event);
            case "TRANSACTION_FAILED" -> String.format(
                    "Transaction %s for $%.2f has FAILED. Reference: %s",
                    event.getTransactionType(), event.getAmount(), event.getReferenceNumber());
            default -> "Transaction update: " + event.getReferenceNumber();
        };

        log.info("[NOTIFICATION] TRANSACTION ALERT | TYPE: {} | STATUS: {} | MESSAGE: {}",
                event.getTransactionType(), event.getStatus(), message);
    }

    private String buildCompletedMessage(Events.TransactionEvent event) {
        return switch (event.getTransactionType()) {
            case "DEPOSIT" -> String.format(
                    "Deposit of $%.2f completed successfully. Reference: %s",
                    event.getAmount(), event.getReferenceNumber());
            case "WITHDRAWAL" -> String.format(
                    "Withdrawal of $%.2f completed successfully. Reference: %s",
                    event.getAmount(), event.getReferenceNumber());
            case "TRANSFER" -> String.format(
                    "Transfer of $%.2f from account %s to %s completed. Reference: %s",
                    event.getAmount(), event.getSourceAccountId(),
                    event.getDestinationAccountId(), event.getReferenceNumber());
            default -> "Transaction completed. Reference: " + event.getReferenceNumber();
        };
    }
}
