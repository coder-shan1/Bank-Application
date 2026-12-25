package com.example.bank.dto;

import com.example.bank.entity.AccountType;

public record UpdateAccountRequest(AccountType accountType) {
}
