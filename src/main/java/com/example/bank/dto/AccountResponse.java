package com.example.bank.dto;


import com.example.bank.entity.AccountStatus;
import com.example.bank.entity.AccountType;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        AccountType accountType,
        BigDecimal balance,
        AccountStatus status,
        Long customerId
) {
}
