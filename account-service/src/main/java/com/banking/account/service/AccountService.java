package com.banking.account.service;

import com.banking.account.dto.AccountDto;
import com.banking.account.event.AccountEvent;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.exception.InsufficientFundsException;
import com.banking.account.model.Account;
import com.banking.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final KafkaTemplate<String, AccountEvent> kafkaTemplate;

    @Transactional
    public AccountDto.Response createAccount(AccountDto.CreateRequest request) {
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        Account account = Account.builder()
                .ownerName(request.getOwnerName())
                .email(request.getEmail())
                .accountNumber(generateAccountNumber())
                .accountType(request.getAccountType())
                .balance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO)
                .status(Account.AccountStatus.ACTIVE)
                .build();

        Account saved = accountRepository.save(account);
        log.info("Account created: {}", saved.getAccountNumber());

        publishEvent("ACCOUNT_CREATED", saved);

        return mapToResponse(saved);
    }

    public AccountDto.Response getAccountById(String id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));
        return mapToResponse(account);
    }

    public AccountDto.Response getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
        return mapToResponse(account);
    }

    public List<AccountDto.Response> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AccountDto.Response> searchAccountsByName(String name) {
        return accountRepository.findByOwnerNameContainingIgnoreCase(name).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AccountDto.Response credit(String accountId, BigDecimal amount) {
        Account account = getActiveAccount(accountId);
        account.setBalance(account.getBalance().add(amount));
        Account updated = accountRepository.save(account);
        log.info("Credited {} to account {}", amount, account.getAccountNumber());
        return mapToResponse(updated);
    }

    @Transactional
    public AccountDto.Response debit(String accountId, BigDecimal amount) {
        Account account = getActiveAccount(accountId);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds. Available: " + account.getBalance() + ", Required: " + amount);
        }
        account.setBalance(account.getBalance().subtract(amount));
        Account updated = accountRepository.save(account);
        log.info("Debited {} from account {}", amount, account.getAccountNumber());
        return mapToResponse(updated);
    }

    @Transactional
    public AccountDto.Response suspendAccount(String accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
        account.setStatus(Account.AccountStatus.SUSPENDED);
        Account updated = accountRepository.save(account);
        publishEvent("ACCOUNT_SUSPENDED", updated);
        return mapToResponse(updated);
    }

    @Transactional
    public AccountDto.Response closeAccount(String accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
        account.setStatus(Account.AccountStatus.CLOSED);
        Account updated = accountRepository.save(account);
        publishEvent("ACCOUNT_CLOSED", updated);
        log.info("Account closed: {}", account.getAccountNumber());
        return mapToResponse(updated);
    }

    private Account getActiveAccount(String accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not active: " + account.getAccountNumber());
        }
        return account;
    }

    private String generateAccountNumber() {
        String number;
        do {
            number = "ACC" + String.format("%010d", new Random().nextLong(9_999_999_999L));
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    private void publishEvent(String eventType, Account account) {
        try {
            AccountEvent event = AccountEvent.builder()
                    .eventType(eventType)
                    .accountId(account.getId())
                    .accountNumber(account.getAccountNumber())
                    .ownerName(account.getOwnerName())
                    .email(account.getEmail())
                    .accountType(account.getAccountType().name())
                    .status(account.getStatus().name())
                    .timestamp(LocalDateTime.now())
                    .build();
            kafkaTemplate.send("account-events", event);
        } catch (Exception e) {
            log.warn("Failed to publish Kafka event: {}", e.getMessage());
        }
    }

    private AccountDto.Response mapToResponse(Account account) {
        return AccountDto.Response.builder()
                .id(account.getId())
                .ownerName(account.getOwnerName())
                .accountNumber(account.getAccountNumber())
                .email(account.getEmail())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
