package com.bank.service;

import com.bank.model.Account;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account getAccountByUsername(String username) {
        return accountRepository.findByUserUsername(username);
    }

    public Account deposit(String username, double amount) {
        Account acc = getAccountByUsername(username);
        acc.setBalance(acc.getBalance() + amount);
        return accountRepository.save(acc);
    }

    public Account withdraw(String username, double amount) {
        Account acc = getAccountByUsername(username);
        if (acc.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }
        acc.setBalance(acc.getBalance() - amount);
        return accountRepository.save(acc);
    }
}
