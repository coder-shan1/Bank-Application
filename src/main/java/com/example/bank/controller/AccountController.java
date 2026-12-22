
package com.example.bank.controller;

import com.example.bank.dto.AccountResponse;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @RequestBody CreateAccountRequest request) {

        AccountResponse created = accountService.createAccount(request);

        URI location = URI.create("/api/accounts/" + created.id());

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public AccountResponse getAccount(@PathVariable Long id) {
        return accountService.getAccount(id);
    }

//    @GetMapping("/customer/{customerId}")
//    public List<AccountResponse> getAccountsForCustomer(
//            @PathVariable Long customerId) {
//
//        return accountService.getAccountsForCustomer(customerId);
//    } // No more need of it we will wrote it in the CustomerController
}

