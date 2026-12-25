package com.example.bank.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;                        // NEW: for requireNonNull

import com.example.bank.exception.InsufficientBalanceException;
import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    // NEW: TODO 1. precision 19 + scale 2 becomes DECIMAL(19,2)
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    // NEW: TODO 2. STRING stores "SAVINGS", not 0
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false)
    private AccountType accountType;

    // NEW: TODO 3
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    // NEW: TODO 4. LAZY plus the two "customer is required" guards
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Account() {
        // required by JPA
    }

    // NEW: TODO 5. an Account can't be created in an invalid state
    public Account(String accountNumber, AccountType accountType,
                   Customer customer, BigDecimal openingBalance) {
        this.accountNumber = Objects.requireNonNull(accountNumber, "accountNumber must not be null");
        this.accountType = Objects.requireNonNull(accountType, "accountType must not be null");
        this.customer = Objects.requireNonNull(customer, "customer must not be null");
        Objects.requireNonNull(openingBalance, "openingBalance must not be null");
        if (openingBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("openingBalance must not be negative");
        }
        this.balance = openingBalance;
        this.status = AccountStatus.ACTIVE;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
    public void changeAccountType(AccountType accountType) {
        this.accountType = Objects.requireNonNull(accountType, "Account type cannot be null");
    }
    public void deposit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        this.balance = this.balance.add(amount);   // BigDecimal is immutable, so reassign
    }
    public void withdraw(BigDecimal amount){
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (amount.compareTo(balance) > 0) {
            throw new InsufficientBalanceException(id);
        }

        this.balance = this.balance.subtract(amount);

    }

    public Long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getBalance() { return balance; }
    public AccountType getAccountType() { return accountType; }
    public AccountStatus getStatus() { return status; }
    public Customer getCustomer() { return customer; }
    public Instant getCreatedAt() { return createdAt; }

    // NEW: TODO 6. deliberately no setBalance. deposit() and withdraw() arrive in Phase 7
}