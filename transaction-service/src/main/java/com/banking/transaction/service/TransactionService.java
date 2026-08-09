package com.banking.transaction.service;

import com.banking.transaction.client.AccountServiceClient;
import com.banking.transaction.dto.TransactionDto;
import com.banking.transaction.event.TransactionEvent;
import com.banking.transaction.model.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;
    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    @Transactional
    public TransactionDto.Response deposit(TransactionDto.DepositRequest request) {
        Transaction transaction = Transaction.builder()
                .referenceNumber(generateReference())
                .type(Transaction.TransactionType.DEPOSIT)
                .amount(request.getAmount())
                .destinationAccountId(request.getAccountId())
                .description(request.getDescription())
                .status(Transaction.TransactionStatus.PENDING)
                .build();

        transaction = transactionRepository.save(transaction);

        try {
            accountServiceClient.credit(request.getAccountId(), request.getAmount());
            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            transaction.setProcessedAt(LocalDateTime.now());
            log.info("Deposit completed: {} -> {}", request.getAmount(), request.getAccountId());
            publishEvent("TRANSACTION_COMPLETED", transaction);
        } catch (Exception e) {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            log.error("Deposit failed: {}", e.getMessage());
            publishEvent("TRANSACTION_FAILED", transaction);
        }

        return mapToResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionDto.Response withdraw(TransactionDto.WithdrawalRequest request) {
        Transaction transaction = Transaction.builder()
                .referenceNumber(generateReference())
                .type(Transaction.TransactionType.WITHDRAWAL)
                .amount(request.getAmount())
                .sourceAccountId(request.getAccountId())
                .description(request.getDescription())
                .status(Transaction.TransactionStatus.PENDING)
                .build();

        transaction = transactionRepository.save(transaction);

        try {
            accountServiceClient.debit(request.getAccountId(), request.getAmount());
            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            transaction.setProcessedAt(LocalDateTime.now());
            log.info("Withdrawal completed: {} from {}", request.getAmount(), request.getAccountId());
            publishEvent("TRANSACTION_COMPLETED", transaction);
        } catch (Exception e) {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            log.error("Withdrawal failed: {}", e.getMessage());
            publishEvent("TRANSACTION_FAILED", transaction);
        }

        return mapToResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionDto.Response transfer(TransactionDto.TransferRequest request) {
        if (request.getSourceAccountId().equals(request.getDestinationAccountId())) {
            throw new IllegalArgumentException("Source and destination accounts cannot be the same");
        }

        Transaction transaction = Transaction.builder()
                .referenceNumber(generateReference())
                .type(Transaction.TransactionType.TRANSFER)
                .amount(request.getAmount())
                .sourceAccountId(request.getSourceAccountId())
                .destinationAccountId(request.getDestinationAccountId())
                .description(request.getDescription())
                .status(Transaction.TransactionStatus.PENDING)
                .build();

        transaction = transactionRepository.save(transaction);

        try {
            // Debit source, credit destination
            accountServiceClient.debit(request.getSourceAccountId(), request.getAmount());
            try {
                accountServiceClient.credit(request.getDestinationAccountId(), request.getAmount());
                transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
                transaction.setProcessedAt(LocalDateTime.now());
                log.info("Transfer completed: {} from {} to {}",
                        request.getAmount(), request.getSourceAccountId(), request.getDestinationAccountId());
                publishEvent("TRANSACTION_COMPLETED", transaction);
            } catch (Exception e) {
                // Rollback: re-credit source if destination credit fails
                accountServiceClient.credit(request.getSourceAccountId(), request.getAmount());
                throw e;
            }
        } catch (Exception e) {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            log.error("Transfer failed: {}", e.getMessage());
            publishEvent("TRANSACTION_FAILED", transaction);
        }

        return mapToResponse(transactionRepository.save(transaction));
    }

    public TransactionDto.Response getById(String id) {
        return transactionRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + id));
    }

    public TransactionDto.Response getByReference(String reference) {
        return transactionRepository.findByReferenceNumber(reference)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + reference));
    }

    public List<TransactionDto.Response> getAccountTransactions(String accountId) {
        return transactionRepository
                .findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(accountId, accountId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<TransactionDto.Response> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    private String generateReference() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    private void publishEvent(String eventType, Transaction tx) {
        try {
            TransactionEvent event = TransactionEvent.builder()
                    .eventType(eventType)
                    .transactionId(tx.getId())
                    .referenceNumber(tx.getReferenceNumber())
                    .transactionType(tx.getType().name())
                    .amount(tx.getAmount())
                    .sourceAccountId(tx.getSourceAccountId())
                    .destinationAccountId(tx.getDestinationAccountId())
                    .status(tx.getStatus().name())
                    .description(tx.getDescription())
                    .timestamp(LocalDateTime.now())
                    .build();
            kafkaTemplate.send("transaction-events", event);
        } catch (Exception e) {
            log.warn("Failed to publish Kafka event: {}", e.getMessage());
        }
    }

    private TransactionDto.Response mapToResponse(Transaction tx) {
        return TransactionDto.Response.builder()
                .id(tx.getId())
                .referenceNumber(tx.getReferenceNumber())
                .type(tx.getType())
                .status(tx.getStatus())
                .amount(tx.getAmount())
                .sourceAccountId(tx.getSourceAccountId())
                .destinationAccountId(tx.getDestinationAccountId())
                .description(tx.getDescription())
                .failureReason(tx.getFailureReason())
                .createdAt(tx.getCreatedAt())
                .processedAt(tx.getProcessedAt())
                .build();
    }
}
