package com.example.bank.service;

import com.example.bank.dto.CustomerRequest;
import com.example.bank.entity.Customer;
import com.example.bank.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Optional<Customer> updateCustomer(Long id, CustomerRequest request) {
        return customerRepository.findById(id)
                .map(customer -> {
                    customer.setName(request.name());
                    customer.setEmail(request.email());
                    return customer;   // no save() call
                });
    }
}