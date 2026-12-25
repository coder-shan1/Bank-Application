
package com.example.bank.service;

import com.example.bank.dto.AccountResponse;
import com.example.bank.dto.AmountRequest;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.UpdateAccountRequest;
import com.example.bank.dto.TransactionResponse;

import com.example.bank.entity.Account;
import com.example.bank.entity.AccountStatus;
import com.example.bank.entity.Customer;
import com.example.bank.entity.Transaction;
import com.example.bank.entity.TransactionType;

import com.example.bank.exception.*;

import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.CustomerRepository;
import com.example.bank.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    private final SecureRandom random = new SecureRandom();

    // Single constructor: inject all three repositories
    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    // Create account
    public AccountResponse createAccount(CreateAccountRequest request) {

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() ->
                        new CustomerNotFoundException(request.customerId()));

        Account account = new Account(
                generateAccountNumber(),
                request.accountType(),
                customer,
                BigDecimal.ZERO
        );

        return toResponse(accountRepository.save(account));
    }

    // Get account by ID
    public AccountResponse getAccount(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));

        return toResponse(account);
    }

    // Get all accounts belonging to a customer
    public List<AccountResponse> getAccountsForCustomer(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }

        return accountRepository.findAllByCustomerId(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Generate unique 12-digit account number
    private String generateAccountNumber() {

        String number;

        do {
            number = String.valueOf(
                    random.nextLong(
                            100_000_000_000L,
                            1_000_000_000_000L
                    )
            );
        } while (accountRepository.existsByAccountNumber(number));

        return number;
    }

    // Convert Account entity into AccountResponse
    private AccountResponse toResponse(Account a) {

        return new AccountResponse(
                a.getId(),
                a.getAccountNumber(),
                a.getAccountType(),
                a.getBalance(),
                a.getStatus(),
                a.getCustomer().getId()
        );
    }

    // Update account type
    @Transactional
    public AccountResponse updateAccount(Long id, UpdateAccountRequest request) {
        if (request == null || request.accountType() == null) {
            throw new InvalidRequestException("accountType is required");
        }

        Account account = accountRepository.findByIdForUpdate(id)   // CHANGED: was findById
                .orElseThrow(() -> new AccountNotFoundException(id));

        account.changeAccountType(request.accountType());
        return toResponse(account);
    }

    // Deposit money
    @Transactional
    public TransactionResponse deposit(Long id, AmountRequest request) {

        if (request == null) {
            throw new InvalidRequestException("Request is required");
        }

        BigDecimal amount = request.amount();

        if (amount == null || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > 2) {

            throw new InvalidRequestException(
                    "amount must be positive with at most 2 decimal places");
        }

        // Acquire pessimistic write lock
        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new AccountNotFoundException(id));

        // Check account status
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException(id);
        }

        // Update account balance
        account.deposit(amount);

        // Create transaction history record
        Transaction record = transactionRepository.save(new Transaction(
                UUID.randomUUID().toString(),
                account,
                null,
                TransactionType.DEPOSIT,
                amount,
                account.getBalance(),
                null
        ));

        return new TransactionResponse(
                record.getTransactionReference(),
                record.getType(),
                record.getAmount(),
                record.getBalanceAfter(),
                record.getCreatedAt()
        );
    }
    @Transactional
    public TransactionResponse withdraw(Long id, AmountRequest request) {

        if (request == null) {
            throw new InvalidRequestException("Request is required");
        }

        BigDecimal amount = request.amount();

        if (amount == null || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > 2) {

            throw new InvalidRequestException(
                    "amount must be positive with at most 2 decimal places");
        }


        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new AccountNotFoundException(id));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException(id);
        }
        if (amount.compareTo(account.getBalance()) > 0) {
            throw new InsufficientBalanceException(id);
        }
        // update the balance
        account.withdraw(amount);

        // Create transaction history record
        Transaction record = transactionRepository.save(new Transaction(
                UUID.randomUUID().toString(),
                account,
                null,
                TransactionType.WITHDRAWAL,
                amount,
                account.getBalance(),
                null
        ));
        return new TransactionResponse(
                record.getTransactionReference(),
                record.getType(),
                record.getAmount(),
                record.getBalanceAfter(),
                record.getCreatedAt()
        );
    }


}
