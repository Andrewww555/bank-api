package com.example.demo;

import com.example.demo.model.entities.Transaction;
import com.example.demo.services.TransactionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
public class TransactionServiceTest {
    @Autowired
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testCreateTransaction() {
        Transaction transaction = transactionService.createTransaction(UUID.randomUUID(), UUID.randomUUID(),
                BigDecimal.valueOf(100), "Test transaction");
        Assertions.assertNotNull(transaction, "Должна была создаться транзакция");
        Assertions.assertEquals(BigDecimal.valueOf(100), transaction.getAmount());
        Assertions.assertEquals("Test transaction", transaction.getDescription());
    }

    @Test
    void testGetTransactionsAccount() {
        UUID accountId = UUID.randomUUID();
        transactionService.createTransaction(accountId, null, BigDecimal.valueOf(100),
                "Withdrawal");
        transactionService.createTransaction(null, accountId, BigDecimal.valueOf(50), "Deposit");
        transactionService.createTransaction(UUID.randomUUID(), UUID.randomUUID(), BigDecimal.valueOf(30),
                "Transfer");
        List<Transaction> transactions = transactionService.getTransactionsForAccount(accountId);
        Assertions.assertEquals(2, transactions.size());
    }
}
