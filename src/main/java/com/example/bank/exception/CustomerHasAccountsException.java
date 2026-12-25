package com.example.bank.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class CustomerHasAccountsException extends RuntimeException {
    public CustomerHasAccountsException(Long customerId) {
        super("Customer " + customerId + " still has accounts and cannot be deleted");
    }
}