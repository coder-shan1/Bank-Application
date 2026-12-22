package com.example.bank.dto;
import com.example.bank.entity.AccountType;

public  record CreateAccountRequest(Long customerId, AccountType accountType) {
}
