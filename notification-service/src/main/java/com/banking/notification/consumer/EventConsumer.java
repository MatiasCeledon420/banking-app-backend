package com.banking.notification.consumer;

import com.banking.notification.model.Events;
import com.banking.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "account-events", groupId = "notification-group")
    public void consumeAccountEvent(Events.AccountEvent event) {
        log.info("Received account event: {} for account {}", event.getEventType(), event.getAccountNumber());
        try {
            notificationService.sendAccountNotification(event);
        } catch (Exception e) {
            log.error("Failed to process account event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "transaction-events", groupId = "notification-group")
    public void consumeTransactionEvent(Events.TransactionEvent event) {
        log.info("Received transaction event: {} ref: {}", event.getEventType(), event.getReferenceNumber());
        try {
            notificationService.sendTransactionNotification(event);
        } catch (Exception e) {
            log.error("Failed to process transaction event: {}", e.getMessage());
        }
    }
}
