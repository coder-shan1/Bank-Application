package com.example.bank.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(long id) {
        super("Insufficient balance in account with id: " + id);
    }
}