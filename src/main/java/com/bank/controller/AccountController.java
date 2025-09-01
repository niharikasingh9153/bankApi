package com.bank.controller;

import com.bank.model.Account;
import com.bank.service.AccountService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private static final Logger logger = LoggerFactory.getLogger(AccountController.class);

    @GetMapping("/balance")
    public double getBalance(Authentication auth) {
        return accountService.getAccountByUsername(auth.getName()).getBalance();
    }

    @PostMapping("/deposit")
    public Account deposit(@RequestParam double amount, Authentication auth) {
        logger.info("Deposit: {} by {}", amount, auth.getName());
        return accountService.deposit(auth.getName(), amount);
    }

    @PostMapping("/withdraw")
    @RateLimiter(name = "withdrawRateLimiter", fallbackMethod = "rateLimitFallback")
    public Account withdraw(@RequestParam double amount, Authentication auth) {
        logger.info("Withdraw: {} by {}", amount, auth.getName());
        return accountService.withdraw(auth.getName(), amount);
    }

    public Account rateLimitFallback(double amount, Authentication auth, Throwable t) {
        throw new RuntimeException("Too many withdrawal attempts. Try again later.");
    }
}
