package com.banking.account.repository;

import com.banking.account.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    Optional<Account> findByAccountNumber(String accountNumber);

    Optional<Account> findByEmail(String email);

    List<Account> findByOwnerNameContainingIgnoreCase(String ownerName);

    List<Account> findByStatus(Account.AccountStatus status);

    boolean existsByEmail(String email);

    boolean existsByAccountNumber(String accountNumber);

    @Query("SELECT a FROM Account a WHERE a.status = 'ACTIVE' ORDER BY a.createdAt DESC")
    List<Account> findAllActiveAccounts();
}
