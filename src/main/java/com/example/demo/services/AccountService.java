package com.example.demo.services;

import com.example.demo.exception.BankExceptions;
import com.example.demo.model.entities.Account;
import com.example.demo.model.enums.AccountStatus;
import com.example.demo.model.enums.Currency;
import com.example.demo.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    //private Map<UUID, Account> accountRepository = new HashMap<>();
    private TransactionService transactionService;
    private AccountRepository accountRepository;

    public AccountService(TransactionService transactionService, AccountRepository accountRepository) {
        this.transactionService = transactionService;
        this.accountRepository = accountRepository;
    }

    public Account createAccount(UUID customerId, String name, Currency currency, BigDecimal initialBalance) {
        Account account = new Account();
        account.setId(UUID.randomUUID());
        account.setCustomerId(customerId);
        account.setName(name);
        account.setCurrency(currency);
        account.setBalance(initialBalance);
        account.setCreatedAt(OffsetDateTime.now());
        account.setUpdatedAt(OffsetDateTime.now());
        account.setStatus(AccountStatus.ACTIVE);
        accountRepository.save(account);
        return account;
    }

    public void deposit(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId).orElse(null);
        if(account == null) {
            throw new BankExceptions.AccountNotFoundException(
                    String.format("Не найден счёт для пополнения: accountId=%s", accountId)
            );
        }
        if(account.getStatus() != AccountStatus.ACTIVE) {
            throw new BankExceptions.AccountInactiveException(
                    String.format("Нельзя пополнить неактивный счёт: accountId=%s, status=%s", accountId, account.getStatus())
            );
        }
        account.setBalance(account.getBalance().add(amount));
        account.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(account);
        transactionService.createTransaction(null, accountId, amount, "Пополнение счёта");
    }

    public void withdraw(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId).orElse(null);
        if(account == null) {
            throw new BankExceptions.AccountNotFoundException(
                    String.format("Не найден счёт для списания: accountId=%s", accountId)
            );
        }
        if(account.getStatus() != AccountStatus.ACTIVE) {
            throw new BankExceptions.AccountInactiveException(
                    String.format("Нельзя списать средства с неактивного счёта: accountId=%s, status=%s", accountId, account.getStatus())
            );
        }
        if(account.getBalance().compareTo(amount) < 0) {
            throw new BankExceptions.InsufficientFundsException(
                    String.format("Недостаточно средств: accountId=%s, balance=%s, required=%s", accountId, account.getBalance(), amount)
            );
        }

        account.setBalance(account.getBalance().subtract(amount));

        account.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(account);
        transactionService.createTransaction(accountId, null, amount, "Снятие со счёта");
    }

    public void transfer(UUID fromAccountId, UUID toAccountId, BigDecimal amount) {
        Account fromAccount = accountRepository.findById(fromAccountId).orElse(null);
        Account toAccount = accountRepository.findById(toAccountId).orElse(null);
        if(fromAccount == null) {
            throw new BankExceptions.AccountNotFoundException(
                    String.format("Счёт-источник не найден: fromAccountId=%s", fromAccountId)
            );
        }
        if(fromAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BankExceptions.AccountInactiveException(
                    String.format("Счёт-источник не активен: fromAccountId=%s, status=%s", fromAccountId, fromAccount.getStatus())
            );
        }
        if(toAccount == null) {
            throw new BankExceptions.AccountNotFoundException(
                    String.format("Счёт-получатель не найден: toAccountId=%s", toAccountId)
            );
        }
        if(toAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BankExceptions.AccountInactiveException(
                    String.format("Счёт-получатель не активен: toAccountId=%s, status=%s", toAccountId, toAccount.getStatus())
            );
        }

        if(fromAccount.getBalance().compareTo(amount) < 0) {
            throw new BankExceptions.InsufficientFundsException(
                    String.format("Недостаточно средств для перевода: fromAccountId=%s, balance=%s, required=%s", fromAccountId, fromAccount.getBalance(), amount)
            );
        }

        toAccount.setBalance(toAccount.getBalance().add(amount));
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        fromAccount.setUpdatedAt(OffsetDateTime.now());
        toAccount.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        transactionService.createTransaction(fromAccountId, toAccountId, amount, "Перевод средств");
    }

    public Account getAccount(UUID accountId) {
        return accountRepository.findById(accountId).orElse(null);
    }

    public List<Account> getAll() {
        return accountRepository.findAll();
    }
}
