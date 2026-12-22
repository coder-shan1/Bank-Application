package com.example.bank.service;

import com.example.bank.dto.AccountResponse;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.entity.Account;
import com.example.bank.entity.Customer;
import com.example.bank.exception.AccountNotFoundException;
import com.example.bank.exception.CustomerNotFoundException;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.Objects;
import com.example.bank.dto.UpdatedAccountRequest;
import com.example.bank.entity.AccountType;

import java.util.Optional;


import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final SecureRandom random = new SecureRandom();

    public AccountService(AccountRepository accountRepository,
                          CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    public AccountResponse createAccount(CreateAccountRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.customerId()));

        Account account = new Account(
                generateAccountNumber(), request.accountType(),
                customer, BigDecimal.ZERO);

        return toResponse(accountRepository.save(account));
    }

    public AccountResponse getAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return toResponse(account);
    }

    public List<AccountResponse> getAccountsForCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }
        return accountRepository.findAllByCustomerId(customerId)
                .stream().map(this::toResponse).toList();
    }

    private String generateAccountNumber() {
        String number;
        do {
            number = String.valueOf(
                    random.nextLong(100_000_000_000L, 1_000_000_000_000L));
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    private AccountResponse toResponse(Account a) {
        return new AccountResponse(
                a.getId(), a.getAccountNumber(), a.getAccountType(),
                a.getBalance(), a.getStatus(), a.getCustomer().getId());
    }
    @Transactional
    public Optional<Account> updateAccount(Long id, UpdatedAccountRequest request) {

        Objects.requireNonNull(request, "Update request cannot be null");

        return accountRepository.findById(id)
                .map(account -> {
                    account.changeAccountType(request.accountType());
                    return account;
                });
    }
}