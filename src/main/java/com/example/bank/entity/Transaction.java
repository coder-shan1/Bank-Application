package com.example.bank.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;                                   // NEW

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // NEW: one unique reference per row
    @Column(name = "transaction_reference", nullable = false, unique = true)
    private String transactionReference;

    // The account on which this transaction is recorded
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    // The other account involved, if any
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "related_account_id", nullable = true)
    private Account relatedAccount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    // CHANGED: explicit column name
    @Column(name = "balance_after", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "transfer_reference")
    private String transferReference;

    // CHANGED: explicit column name
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Required by JPA
    protected Transaction() {
    }

    // CHANGED: takes transactionReference, and validates its input
    public Transaction(
            String transactionReference,
            Account account,
            Account relatedAccount,
            TransactionType type,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String transferReference
    ) {
        this.transactionReference = Objects.requireNonNull(transactionReference, "transactionReference must not be null");
        this.account = Objects.requireNonNull(account, "account must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(balanceAfter, "balanceAfter must not be null");

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        if (balanceAfter.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("balanceAfter must not be negative");
        }
        // NEW: shape rules, depending on the type
        boolean isTransfer = type == TransactionType.TRANSFER_DEBIT
                || type == TransactionType.TRANSFER_CREDIT;

        if (isTransfer) {
            if (relatedAccount == null || transferReference == null) {
                throw new IllegalArgumentException(
                        "transfer transactions require relatedAccount and transferReference");
            }
            if (relatedAccount == account) {
                throw new IllegalArgumentException(
                        "relatedAccount must differ from account");
            }
        } else {
            if (relatedAccount != null || transferReference != null) {
                throw new IllegalArgumentException(
                        "deposit and withdrawal must not have relatedAccount or transferReference");
            }
        }

        this.relatedAccount = relatedAccount;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transferReference = transferReference;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    // NEW: getters only, no setters (history is immutable)
    public Long getId() { return id; }
    public String getTransactionReference() { return transactionReference; }
    public Account getAccount() { return account; }
    public Account getRelatedAccount() { return relatedAccount; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public String getTransferReference() { return transferReference; }
    public Instant getCreatedAt() { return createdAt; }
}