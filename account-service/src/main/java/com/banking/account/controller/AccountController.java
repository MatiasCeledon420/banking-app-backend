package com.banking.account.controller;

import com.banking.account.dto.AccountDto;
import com.banking.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountDto.Response> createAccount(@Valid @RequestBody AccountDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request));
    }

    @GetMapping
    public ResponseEntity<List<AccountDto.Response>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDto.Response> getAccountById(@PathVariable String id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<AccountDto.Response> getAccountByNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccountByNumber(accountNumber));
    }

    @GetMapping("/search")
    public ResponseEntity<List<AccountDto.Response>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(accountService.searchAccountsByName(name));
    }

    @PatchMapping("/{id}/credit")
    public ResponseEntity<AccountDto.Response> credit(
            @PathVariable String id,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountService.credit(id, amount));
    }

    @PatchMapping("/{id}/debit")
    public ResponseEntity<AccountDto.Response> debit(
            @PathVariable String id,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountService.debit(id, amount));
    }

    @PatchMapping("/{id}/suspend")
    public ResponseEntity<AccountDto.Response> suspendAccount(@PathVariable String id) {
        return ResponseEntity.ok(accountService.suspendAccount(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<AccountDto.Response> closeAccount(@PathVariable String id) {
        return ResponseEntity.ok(accountService.closeAccount(id));
    }
}
