package com.example.bank.repository;

import com.example.bank.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;        // NEW
import org.springframework.data.repository.query.Param;      // NEW
import org.springframework.stereotype.Repository;

import java.util.List;                                       // NEW
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);

    Optional<Customer> findByEmail(String email);

    // NEW: everything below is the addition
    @Query("select c from Customer c " +
            "where lower(c.name) like lower(concat('%', :name, '%')) " +
            "order by c.id")
    List<Customer> searchByName(@Param("name") String name);
}