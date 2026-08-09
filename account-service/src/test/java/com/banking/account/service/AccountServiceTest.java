package com.banking.account.service;

import com.banking.account.dto.AccountDto;
import com.banking.account.event.AccountEvent;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.exception.InsufficientFundsException;
import com.banking.account.model.Account;
import com.banking.account.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private KafkaTemplate<String, AccountEvent> kafkaTemplate;

    @InjectMocks
    private AccountService accountService;

    private Account activeAccount;

    @BeforeEach
    void setUp() {
        activeAccount = Account.builder()
                .id("acc-001")
                .ownerName("Alice Smith")
                .email("alice@example.com")
                .accountNumber("ACC0000000001")
                .accountType(Account.AccountType.CHECKING)
                .balance(new BigDecimal("1000.00"))
                .status(Account.AccountStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("Should create account successfully")
    void createAccount_success() {
        AccountDto.CreateRequest request = AccountDto.CreateRequest.builder()
                .ownerName("Alice Smith")
                .email("alice@example.com")
                .accountType(Account.AccountType.CHECKING)
                .initialDeposit(new BigDecimal("500.00"))
                .build();

        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(activeAccount);

        AccountDto.Response response = accountService.createAccount(request);

        assertThat(response).isNotNull();
        assertThat(response.getOwnerName()).isEqualTo("Alice Smith");
        assertThat(response.getStatus()).isEqualTo(Account.AccountStatus.ACTIVE);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void createAccount_duplicateEmail_throws() {
        AccountDto.CreateRequest request = AccountDto.CreateRequest.builder()
                .ownerName("Bob")
                .email("alice@example.com")
                .accountType(Account.AccountType.SAVINGS)
                .build();

        when(accountRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> accountService.createAccount(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    @DisplayName("Should credit account balance correctly")
    void credit_success() {
        when(accountRepository.findById("acc-001")).thenReturn(Optional.of(activeAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(activeAccount);

        accountService.credit("acc-001", new BigDecimal("250.00"));

        assertThat(activeAccount.getBalance()).isEqualByComparingTo("1250.00");
        verify(accountRepository).save(activeAccount);
    }

    @Test
    @DisplayName("Should debit account balance correctly")
    void debit_success() {
        when(accountRepository.findById("acc-001")).thenReturn(Optional.of(activeAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(activeAccount);

        accountService.debit("acc-001", new BigDecimal("300.00"));

        assertThat(activeAccount.getBalance()).isEqualByComparingTo("700.00");
    }

    @Test
    @DisplayName("Should throw InsufficientFundsException when balance is too low")
    void debit_insufficientFunds_throws() {
        when(accountRepository.findById("acc-001")).thenReturn(Optional.of(activeAccount));

        assertThatThrownBy(() -> accountService.debit("acc-001", new BigDecimal("9999.00")))
                .isInstanceOf(InsufficientFundsException.class)
                .hasMessageContaining("Insufficient funds");
    }

    @Test
    @DisplayName("Should throw AccountNotFoundException for unknown ID")
    void getAccountById_notFound_throws() {
        when(accountRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccountById("unknown"))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("Should suspend account and publish event")
    void suspendAccount_success() {
        when(accountRepository.findById("acc-001")).thenReturn(Optional.of(activeAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(activeAccount);

        accountService.suspendAccount("acc-001");

        assertThat(activeAccount.getStatus()).isEqualTo(Account.AccountStatus.SUSPENDED);
        verify(kafkaTemplate).send(eq("account-events"), any(AccountEvent.class));
    }
}
