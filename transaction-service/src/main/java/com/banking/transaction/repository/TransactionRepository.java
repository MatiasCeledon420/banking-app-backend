package com.banking.transaction.repository;

import com.banking.transaction.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    Optional<Transaction> findByReferenceNumber(String referenceNumber);

    List<Transaction> findBySourceAccountIdOrderByCreatedAtDesc(String accountId);

    List<Transaction> findByDestinationAccountIdOrderByCreatedAtDesc(String accountId);

    List<Transaction> findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
            String sourceAccountId, String destinationAccountId);

    List<Transaction> findByStatusOrderByCreatedAtDesc(Transaction.TransactionStatus status);

    List<Transaction> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime from, LocalDateTime to);
}
