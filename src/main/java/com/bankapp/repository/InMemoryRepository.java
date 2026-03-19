package com.bankapp.repository;

import com.bankapp.model.Bank;
import com.bankapp.model.Client;
import com.bankapp.model.Account;
import com.bankapp.model.Transaction;


import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryRepository implements Repository {

    private final Map<String, Bank> banks = new ConcurrentHashMap<>();
    private final Map<String, Client> clients = new ConcurrentHashMap<>();
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();

    @Override
    public Bank saveBank(Bank bank) {
        banks.put(bank.getId(), bank);
        return bank;
    }

    @Override
    public Optional<Bank> findBankById(String id) {
        return Optional.ofNullable(banks.get(id));
    }

    @Override
    public Optional<Bank> findBankByName(String name) {
        return banks.values().stream()
                .filter(bank -> bank.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public List<Bank> findAllBanks() {
        return new ArrayList<>(banks.values());
    }

    @Override
    public void deleteBank(String id) {
        banks.remove(id);
    }

    @Override
    public Client saveClient(Client client) {
        clients.put(client.getId(), client);
        return client;
    }

    @Override
    public Optional<Client> findClientById(String id) {
        return Optional.ofNullable(clients.get(id));
    }

    @Override
    public List<Client> findAllClients() {
        return new ArrayList<>(clients.values());
    }

    @Override
    public List<Client> findClientsByBank(String bankId) {
        // Находим все счета этого банка, потом уникальных клиентов
        Set<String> clientIds = accounts.values().stream()
                .filter(account -> account.getBankId().equals(bankId))
                .map(Account::getClientId)
                .collect(Collectors.toSet());

        return clientIds.stream()
                .map(clients::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteClient(String id) {
        clients.remove(id);
    }

    @Override
    public Account saveAccount(Account account) {
        accounts.put(account.getId(), account);
        return account;
    }

    @Override
    public Optional<Account> findAccountById(String id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public Optional<Account> findAccountByNumber(String accountNumber) {
        return accounts.values().stream()
                .filter(account -> account.getAccountNumber().equals(accountNumber))
                .findFirst();
    }

    @Override
    public List<Account> findAccountsByClient(String clientId) {
        return accounts.values().stream()
                .filter(account -> account.getClientId().equals(clientId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> findAccountsByBank(String bankId) {
        return accounts.values().stream()
                .filter(account -> account.getBankId().equals(bankId))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAccount(String id) {
        accounts.remove(id);
    }

    @Override
    public Transaction saveTransaction(Transaction transaction) {
        transactions.put(transaction.getId(), transaction);
        return transaction;
    }

    @Override
    public Optional<Transaction> findTransactionById(String id) {
        return Optional.ofNullable(transactions.get(id));
    }

    @Override
    public List<Transaction> findTransactionsByAccount(String accountId) {
        return transactions.values().stream()
                .filter(t -> t.getFromAccountId().equals(accountId) ||
                        t.getToAccountId().equals(accountId))
                .sorted((t1, t2) -> {
                    LocalDateTime t1Time = t1.getTimestampAsDate();
                    LocalDateTime t2Time = t2.getTimestampAsDate();
                    return t2Time.compareTo(t1Time);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findTransactionsByClient(String clientId, LocalDateTime from, LocalDateTime to) {

        List<String> accountIds = findAccountsByClient(clientId).stream()
                .map(Account::getId)
                .collect(Collectors.toList());


        return transactions.values().stream()
                .filter(t -> (accountIds.contains(t.getFromAccountId()) ||
                        accountIds.contains(t.getToAccountId())))
                .filter(t -> {
                    LocalDateTime tTime = t.getTimestampAsDate();
                    return !tTime.isBefore(from) && !tTime.isAfter(to);
                })
                .sorted((t1, t2) -> {
                    LocalDateTime t1Time = t1.getTimestampAsDate();
                    LocalDateTime t2Time = t2.getTimestampAsDate();
                    return t2Time.compareTo(t1Time);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findAllTransactions() {
        return new ArrayList<>(transactions.values());
    }

    public void clearAll() {
        banks.clear();
        clients.clear();
        accounts.clear();
        transactions.clear();
    }
}