package com.benicio.ledgerlock.controller;

import com.benicio.ledgerlock.model.Account;
import com.benicio.ledgerlock.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/ledger")
@RequiredArgsConstructor
public class LedgerController {
    private final LedgerService service;

    @PostMapping("/account")
    public Account createAccount(@RequestParam String owner, @RequestParam BigDecimal initialBalance) {
        return service.createAccount(owner, initialBalance);
    }

    @GetMapping("/account/{id}")
    public Account getAccount(@PathVariable Long id) {
        return service.getAccount(id);
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam Long from, @RequestParam Long to, @RequestParam BigDecimal amount) {
        service.transferFunds(from, to, amount);
        return "Transfer Successful";
    }
}
