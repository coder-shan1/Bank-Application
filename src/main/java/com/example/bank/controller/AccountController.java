
package com.example.bank.controller;

import com.example.bank.dto.*;
import com.example.bank.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import com.example.bank.dto.AccountResponse;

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

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable Long id,
            @RequestBody UpdateAccountRequest request) {

        AccountResponse response = accountService.updateAccount(id, request);

        return ResponseEntity.ok(response);
    }
    @PostMapping("/{id}/deposit")
    public TransactionResponse deposit(@PathVariable Long id,
                                       @RequestBody AmountRequest request) {
        return accountService.deposit(id, request);
    }
    @PostMapping ("/{id}/withdraw")
    public TransactionResponse withdraw(@PathVariable Long id,
                                        @RequestBody AmountRequest request){
        return  accountService.withdraw(id,request);
    }

//    @GetMapping("/customer/{customerId}")
//    public List<AccountResponse> getAccountsForCustomer(
//            @PathVariable Long customerId) {
//
//        return accountService.getAccountsForCustomer(customerId);
//    } // No more need of it we will wrote it in the CustomerController
}

