package com.banking.account.service;

import com.banking.account.dto.TransferRequest;
import com.banking.account.entity.Account;
import com.banking.account.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public Account createAccount(Long userId, String accountType) {
        Account account = new Account();
        account.setUserId(userId);
        account.setAccountType(accountType);
        account.setAccountNumber("ACC" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        account.setBalance(BigDecimal.ZERO);
        return accountRepository.save(account);
    }

    @Cacheable(value = "accounts", key = "#userId")
    public List<Account> getAccountsByUserId(Long userId) {
        System.out.println("DB se la raha hoon userId: " + userId);
        return accountRepository.findByUserId(userId);
    }

    @CacheEvict(value = "accounts", key = "#userId")
    public Account updateBalance(Long userId, String accountNumber, BigDecimal amount) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found!"));
        account.setBalance(account.getBalance().add(amount));
        return accountRepository.save(account);
    }

    @Transactional
    @Caching(evict = {
        @CacheEvict(value = "accounts", key = "#request.fromAccountNumber"),
        @CacheEvict(value = "accounts", key = "#request.toAccountNumber")
    })
    public String transfer(TransferRequest request) {
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Transfer amount must be greater than zero!");
        }

        Account sender = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> new RuntimeException("Sender account not found!"));

        Account receiver = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new RuntimeException("Receiver account not found!"));

        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance!");
        }

        sender.setBalance(sender.getBalance().subtract(request.getAmount()));
        receiver.setBalance(receiver.getBalance().add(request.getAmount()));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        return "Transfer successful! " + request.getAmount() + " transferred from "
                + request.getFromAccountNumber() + " to " + request.getToAccountNumber();
    }
}