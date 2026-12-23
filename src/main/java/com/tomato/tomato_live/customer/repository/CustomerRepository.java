package com.tomato.tomato_live.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tomato.tomato_live.customer.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

}