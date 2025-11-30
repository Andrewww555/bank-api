package com.example.demo;

import com.example.demo.model.entities.Customer;
import com.example.demo.services.CustomerService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class CustomerServiceTest {
    @Autowired
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testCreateCustomer() {
        Customer customer = customerService.createCustomer("John", "Doe", "john.doe@example.com",
                "123 Main st.", "123456789");
        Assertions.assertNotNull(customerService.getCustomer(customer.getId()), "Клиент должен быть создан");
    }

    @Test
    void testUpdateCustomer() throws InterruptedException {
        Customer customer = customerService.createCustomer( "John", "Doe", "john.doe@example.com",
                "123 Main st.", "123456789");
        customer.setEmail("new.doe@example.com");
        Thread.sleep(2000);
        Customer updatedCustomer = customerService.updateCustomer(customer);
        Assertions.assertEquals("new.doe@example.com", updatedCustomer.getEmail());
        Assertions.assertTrue(updatedCustomer.getUpdatedAt().isAfter(updatedCustomer.getCreatedAt()));
    }
}
