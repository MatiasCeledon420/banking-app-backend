package com.banking.gateway.config;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/accounts")
    public ResponseEntity<Map<String, String>> accountFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
            Map.of(
                "status",
                "error",
                "message",
                "Account service is temporarily unavailable. Please try again later.",
                "service",
                "account-service"
            )
        );
    }

    @GetMapping("/transactions")
    public ResponseEntity<Map<String, String>> transactionFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
            Map.of(
                "status",
                "error",
                "message",
                "Transaction service is temporarily unavailable. Please try again later.",
                "service",
                "transaction-service"
            )
        );
    }
}
