package com.example.demo.services;

import com.example.demo.model.entities.Transaction;
import com.example.demo.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class TransactionService {

    //private Map<UUID, Transaction> transactionRepository = new HashMap<>();
    private TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction createTransaction(UUID debitAccount, UUID creditAccount, BigDecimal amount, String description) {
        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setDebitAccountId(debitAccount);
        transaction.setCreditAccountId(creditAccount);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setCreatedAt(OffsetDateTime.now());
        transactionRepository.save(transaction);
        return transaction;
    }

    public List<Transaction> getTransactionsForAccount(UUID accountId) {
        List<Transaction> transactions = new ArrayList<>();
        for(Transaction transaction : transactionRepository.findByDebitAccountIdOrCreditAccountId(accountId, accountId)) {
            if((transaction.getDebitAccountId() != null && transaction.getDebitAccountId().equals(accountId)) ||
                    (transaction.getCreditAccountId() != null && transaction.getCreditAccountId().equals(accountId))) {
            transactions.add(transaction);
            }
        }
        return transactions;
    }
}
