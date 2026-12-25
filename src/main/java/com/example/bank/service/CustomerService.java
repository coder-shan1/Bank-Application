package com.example.bank.service;

import com.example.bank.dto.CustomerRequest;
import com.example.bank.dto.CustomerResponse;
import com.example.bank.entity.Customer;
import com.example.bank.exception.CustomerHasAccountsException;
import com.example.bank.exception.CustomerNotFoundException;
import com.example.bank.exception.DuplicateEmailException;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.CustomerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;   // NEW: needed for the delete rule

    public CustomerService(CustomerRepository customerRepository,
                           AccountRepository accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        Customer saved = customerRepository.save(new Customer(
                request.name(), request.email(), request.phone(),
                "PLACEHOLDER_HASH_PHASE_10"));   // NOT a real hash
        return toResponse(saved);
    }

    public List<CustomerResponse> getCustomers(String name) {
        List<Customer> customers = (name == null || name.isBlank())
                ? customerRepository.findAll(Sort.by("id"))
                : customerRepository.searchByName(name);
        return customers.stream().map(this::toResponse).toList();
    }

    public CustomerResponse getCustomer(Long id) {
        return toResponse(findCustomer(id));
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = findCustomer(id);

        if (!customer.getEmail().equalsIgnoreCase(request.email())
                && customerRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        return toResponse(customer);   // no save(): Hibernate detects the changes
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = findCustomer(id);               // 404 if missing

        if (accountRepository.existsByCustomerId(id)) {     // NEW: the rule
            throw new CustomerHasAccountsException(id);     // 409
        }

        customerRepository.delete(customer);
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getEmail(), c.getPhone());
    }
}