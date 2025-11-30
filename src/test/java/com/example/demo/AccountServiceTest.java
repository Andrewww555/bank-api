package com.example.demo;

import com.example.demo.exception.BankExceptions;
import com.example.demo.model.entities.Account;
import com.example.demo.model.enums.Currency;
import com.example.demo.services.AccountService;
import com.example.demo.services.TransactionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
public class AccountServiceTest {

    @Autowired
    private AccountService accountService;
    @Autowired
    private TransactionService transactionService;

    private UUID customerId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
    }

    @Test
    void testCreateAccount() {
        Account account = accountService.createAccount(customerId, "Test account", Currency.USD,
                new BigDecimal("100.00"));
        Assertions.assertNotNull(account.getId(), "Идентификатор не должен быть null");
        Assertions.assertEquals("Test account", account.getName());
        Assertions.assertEquals(new BigDecimal("100.00"), account.getBalance());
        Assertions.assertEquals(Currency.USD, account.getCurrency());
    }

    @Test
    void testDeposit() {
        Account account = accountService.createAccount(customerId, "Deposit account", Currency.USD,
                new BigDecimal("100.00"));
        accountService.deposit(account.getId(), new BigDecimal("50.00"));
        Assertions.assertEquals(new BigDecimal("150.00"), accountService.getAccount(account.getId()).getBalance());
    }

    @Test
    void testWithdraw() {
        Account account = accountService.createAccount(customerId, "Withdraw Test", Currency.USD,
                new BigDecimal("100.00"));
        accountService.withdraw(account.getId(), new BigDecimal("40.00"));
        Assertions.assertEquals(new BigDecimal("60.00"), accountService.getAccount(account.getId()).getBalance());
    }

    @Test
    void testWithdrawOverflow() {
        Account account = accountService.createAccount(customerId, "Withdraw Test", Currency.USD,
                new BigDecimal("100.00"));

        BankExceptions.InsufficientFundsException ex =
                Assertions.assertThrows(BankExceptions.InsufficientFundsException.class,
                        () -> accountService.withdraw(account.getId(), new BigDecimal("150.00")));

        Assertions.assertEquals(
                String.format("[InsufficientFunds] Недостаточно средств: accountId=%s, balance=%s, required=%s",
                        account.getId(),
                        "100.00",
                        "150.00"),
                ex.getMessage());
    }

    @Test
    void testTransfer() {
        Account accountFrom = accountService.createAccount(customerId, "Transfer from", Currency.USD,
                new BigDecimal("200.00"));
        Account accountTo = accountService.createAccount(UUID.randomUUID(), "Transfer to", Currency.USD,
                new BigDecimal("100.00"));
        accountService.transfer(accountFrom.getId(), accountTo.getId(), new BigDecimal("50.00"));
        Assertions.assertEquals(new BigDecimal("150.00"), accountService.getAccount(accountFrom.getId()).getBalance());
        Assertions.assertEquals(new BigDecimal("150.00"), accountService.getAccount(accountTo.getId()).getBalance());
    }
}
