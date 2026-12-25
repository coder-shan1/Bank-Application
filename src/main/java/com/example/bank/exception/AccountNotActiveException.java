package com.example.bank.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class AccountNotActiveException extends RuntimeException {
    public AccountNotActiveException(Long id) {
        super("Account " + id + " is not active");
    }
}