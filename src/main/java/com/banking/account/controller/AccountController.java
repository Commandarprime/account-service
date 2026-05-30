package com.banking.account.controller;

import com.banking.account.dto.TransferRequest;
import com.banking.account.entity.Account;
import com.banking.account.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @PostMapping
    public ResponseEntity<Account> createAccount(
            @RequestParam Long userId,
            @RequestParam String accountType) {
        return ResponseEntity.ok(accountService.createAccount(userId, accountType));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Account>> getAccounts(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getAccountsByUserId(userId));
    }

    @PutMapping("/balance")
    public ResponseEntity<Account> updateBalance(
            @RequestParam Long userId,
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountService.updateBalance(userId, accountNumber, amount));
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestBody TransferRequest request) {
        return ResponseEntity.ok(accountService.transfer(request));
    }
}