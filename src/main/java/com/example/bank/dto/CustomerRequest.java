package com.example.bank.dto;

public record CustomerRequest(String name, String email, String phone) {   // CHANGED: added phone
}