package com.bankapp.repository;

import com.bankapp.model.Bank;
import com.bankapp.model.Client;
import com.bankapp.model.Account;
import com.bankapp.model.Transaction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface Repository {

    Bank saveBank(Bank bank);
    Optional<Bank> findBankById(String id);
    Optional<Bank> findBankByName(String name);
    List<Bank> findAllBanks();
    void deleteBank(String id);


    Client saveClient(Client client);
    Optional<Client> findClientById(String id);
    List<Client> findAllClients();
    List<Client> findClientsByBank(String bankId);
    void deleteClient(String id);


    Account saveAccount(Account account);
    Optional<Account> findAccountById(String id);
    Optional<Account> findAccountByNumber(String accountNumber);
    List<Account> findAccountsByClient(String clientId);
    List<Account> findAccountsByBank(String bankId);
    void deleteAccount(String id);


    Transaction saveTransaction(Transaction transaction);
    Optional<Transaction> findTransactionById(String id);
    List<Transaction> findTransactionsByAccount(String accountId);
    List<Transaction> findTransactionsByClient(String clientId, LocalDateTime from, LocalDateTime to);
    List<Transaction> findAllTransactions();
}