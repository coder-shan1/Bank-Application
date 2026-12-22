package com.example.bank.dto;

public record CustomerResponse(Long id, String name, String email, String phone) {   // CHANGED: added phone
}