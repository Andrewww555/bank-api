package com.example.demo.services;

import com.example.demo.model.entities.Customer;
import com.example.demo.model.enums.CustomerStatus;
import com.example.demo.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.*;

@Service
public class CustomerService {
    //private final Map<UUID, Customer> customerRepository = new HashMap<>();
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(String name, String lastname, String email, String address, String phone) {
        Customer customer = new Customer();
        customer.setId(UUID.randomUUID());
        customer.setName(name);
        customer.setLastname(lastname);
        customer.setEmail(email);
        customer.setAddress(address);
        customer.setPhone(phone);
        customer.setCreatedAt(OffsetDateTime.now());
        customer.setUpdatedAt(OffsetDateTime.now());
        customer.setStatus(CustomerStatus.ACTIVE);
        customerRepository.save(customer);
        return customer;
    }

    public Customer updateCustomer(Customer customer) {
        customer.setUpdatedAt(OffsetDateTime.now());
        customerRepository.save(customer);
        return customer;
    }

    public Customer getCustomer(UUID customerId) {
        return customerRepository.findById(customerId).orElse(null);
    }

    public List<Customer> getAll() {
        return customerRepository.findAll();
    }
}
