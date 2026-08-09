package com.banking.transaction.service;

import com.banking.transaction.client.AccountServiceClient;
import com.banking.transaction.dto.TransactionDto;
import com.banking.transaction.event.TransactionEvent;
import com.banking.transaction.model.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountServiceClient accountServiceClient;

    @Mock
    private KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    @DisplayName("Should complete a deposit successfully")
    void deposit_success() {
        TransactionDto.DepositRequest request = TransactionDto.DepositRequest.builder()
                .accountId("acc-001")
                .amount(new BigDecimal("500.00"))
                .description("Salary")
                .build();

        Transaction pending = Transaction.builder()
                .id("tx-001")
                .referenceNumber("TXN-ABCDEF123456")
                .type(Transaction.TransactionType.DEPOSIT)
                .status(Transaction.TransactionStatus.PENDING)
                .amount(request.getAmount())
                .destinationAccountId(request.getAccountId())
                .build();

        Transaction completed = Transaction.builder()
                .id("tx-001")
                .referenceNumber("TXN-ABCDEF123456")
                .type(Transaction.TransactionType.DEPOSIT)
                .status(Transaction.TransactionStatus.COMPLETED)
                .amount(request.getAmount())
                .destinationAccountId(request.getAccountId())
                .build();

        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(pending)
                .thenReturn(completed);
        when(accountServiceClient.credit(anyString(), any(BigDecimal.class)))
                .thenReturn(ResponseEntity.ok(Map.of()));

        TransactionDto.Response response = transactionService.deposit(request);

        assertThat(response.getStatus()).isEqualTo(Transaction.TransactionStatus.COMPLETED);
        verify(accountServiceClient).credit("acc-001", new BigDecimal("500.00"));
    }

    @Test
    @DisplayName("Should mark deposit as FAILED when account service throws")
    void deposit_accountServiceFails_markedFailed() {
        TransactionDto.DepositRequest request = TransactionDto.DepositRequest.builder()
                .accountId("acc-bad")
                .amount(new BigDecimal("100.00"))
                .build();

        Transaction pending = Transaction.builder()
                .id("tx-002")
                .referenceNumber("TXN-FAIL")
                .type(Transaction.TransactionType.DEPOSIT)
                .status(Transaction.TransactionStatus.PENDING)
                .amount(request.getAmount())
                .build();

        Transaction failed = Transaction.builder()
                .id("tx-002")
                .referenceNumber("TXN-FAIL")
                .status(Transaction.TransactionStatus.FAILED)
                .build();

        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(pending)
                .thenReturn(failed);
        when(accountServiceClient.credit(anyString(), any(BigDecimal.class)))
                .thenThrow(new RuntimeException("Account not found"));

        TransactionDto.Response response = transactionService.deposit(request);

        assertThat(response.getStatus()).isEqualTo(Transaction.TransactionStatus.FAILED);
    }

    @Test
    @DisplayName("Should reject transfer to same account")
    void transfer_sameAccount_throws() {
        TransactionDto.TransferRequest request = TransactionDto.TransferRequest.builder()
                .sourceAccountId("acc-001")
                .destinationAccountId("acc-001")
                .amount(new BigDecimal("100.00"))
                .build();

        assertThatThrownBy(() -> transactionService.transfer(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cannot be the same");
    }
}
