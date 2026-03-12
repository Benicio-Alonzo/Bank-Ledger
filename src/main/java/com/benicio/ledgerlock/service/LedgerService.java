package com.benicio.ledgerlock.service;

import com.benicio.ledgerlock.model.Account;
import com.benicio.ledgerlock.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private final AccountRepository repository;

    public Account createAccount(String owner, BigDecimal initialBalance) {
        return repository.save(Account.builder().owner(owner).balance(initialBalance).build());
    }

    public Account getAccount(Long id) {
        return repository.findById(id).orElseThrow();
    }

    // ACID TRANSACTION
    @Transactional
    public void transferFunds(Long fromId, Long toId, BigDecimal amount) {
        // 1. Lock both accounts (Prevents Race Conditions)
        // We must lock them in a specific order (e.g., by ID) to prevent Deadlocks!
        Long firstLock = fromId < toId ? fromId : toId;
        Long secondLock = fromId < toId ? toId : fromId;

        Account from = repository.findByIdWithLock(firstLock).orElseThrow();
        Account to = repository.findByIdWithLock(secondLock).orElseThrow();

        // 2. Business Logic Validation
        if (from.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient Funds!");
        }

        // 3. Update Balances
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        // 4. Save (Commit happens automatically at end of method)
        repository.save(from);
        repository.save(to);
    }
}
