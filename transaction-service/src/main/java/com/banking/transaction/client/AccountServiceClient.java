package com.banking.transaction.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.Map;

@FeignClient(name = "account-service", path = "/accounts")
public interface AccountServiceClient {

    @PatchMapping("/{id}/credit")
    ResponseEntity<Map<String, Object>> credit(
            @PathVariable String id,
            @RequestParam BigDecimal amount);

    @PatchMapping("/{id}/debit")
    ResponseEntity<Map<String, Object>> debit(
            @PathVariable String id,
            @RequestParam BigDecimal amount);
}
