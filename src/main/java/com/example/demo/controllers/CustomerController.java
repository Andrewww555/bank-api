package com.example.demo.controllers;

import com.example.demo.model.entities.Customer;
import com.example.demo.services.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody CreateCustomerRequest req) {
        Customer customer = customerService.createCustomer(req.getName(), req.getLastname(), req.getEmail(),
                req.getAddress(), req.getPhone());
        return ResponseEntity.ok(customer);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable UUID id) {
        Customer customer = customerService.getCustomer(id);
        return customer != null ? ResponseEntity.ok(customer) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable UUID id, @RequestBody UpdateCustomerRequest req) {
        Customer existing = customerService.getCustomer(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        existing.setName(req.getName());
        existing.setLastname(req.getLastname());
        existing.setEmail(req.getEmail());
        existing.setAddress(req.getAddress());
        existing.setPhone(req.getPhone());
        Customer updated = customerService.updateCustomer(existing);
        return ResponseEntity.ok(updated);
    }

    public static class CreateCustomerRequest {
        private String name;
        private String lastname;
        private String email;
        private String address;
        private String phone;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLastname() {
            return lastname;
        }

        public void setLastname(String lastname) {
            this.lastname = lastname;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }

    public static class UpdateCustomerRequest extends CreateCustomerRequest {
    }
}
