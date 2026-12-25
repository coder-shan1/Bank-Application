package com.example.bank.dto;

import com.example.bank.entity.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        String transactionReference, TransactionType type,
        BigDecimal amount, BigDecimal balanceAfter, Instant createdAt) { }
