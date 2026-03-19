package com.bankapp.repository;

import com.bankapp.model.*;
import com.bankapp.util.JsonFileManager;
import com.fasterxml.jackson.core.type.TypeReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class JsonRepository implements Repository {

    private static final Logger log = LoggerFactory.getLogger(JsonRepository.class);

    private static final String BANKS_FILE = "banks.json";
    private static final String CLIENTS_FILE = "clients.json";
    private static final String ACCOUNTS_FILE = "accounts.json";
    private static final String TRANSACTIONS_FILE = "transactions.json";

    private final JsonFileManager fileManager;

    // In-memory кэш для быстрого доступа
    private final Map<String, Bank> banks = new ConcurrentHashMap<>();
    private final Map<String, Client> clients = new ConcurrentHashMap<>();
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();

    public JsonRepository() {
        this.fileManager = new JsonFileManager();
        loadData();
    }

    private void loadData() {
        log.info("Loading data from JSON files...");


        List<Bank> bankList = fileManager.readFromFile(BANKS_FILE, new TypeReference<List<Bank>>() {});
        if (bankList != null) {
            bankList.forEach(bank -> banks.put(bank.getId(), bank));
            log.info("Loaded {} banks", bankList.size());
        }


        List<Client> clientList = fileManager.readFromFile(CLIENTS_FILE, new TypeReference<List<Client>>() {});
        if (clientList != null) {
            clientList.forEach(client -> clients.put(client.getId(), client));
            log.info("Loaded {} clients", clientList.size());
        }


        List<Account> accountList = fileManager.readFromFile(ACCOUNTS_FILE, new TypeReference<List<Account>>() {});
        if (accountList != null) {
            accountList.forEach(account -> accounts.put(account.getId(), account));
            log.info("Loaded {} accounts", accountList.size());
        }

        List<Transaction> transactionList = fileManager.readFromFile(TRANSACTIONS_FILE, new TypeReference<List<Transaction>>() {});
        if (transactionList != null) {
            transactionList.forEach(transaction -> transactions.put(transaction.getId(), transaction));
            log.info("Loaded {} transactions", transactionList.size());
        }
    }

    private void saveBanks() {
        fileManager.writeToFile(BANKS_FILE, new ArrayList<>(banks.values()));
    }

    private void saveClients() {
        fileManager.writeToFile(CLIENTS_FILE, new ArrayList<>(clients.values()));
    }

    private void saveAccounts() {
        fileManager.writeToFile(ACCOUNTS_FILE, new ArrayList<>(accounts.values()));
    }

    private void saveTransactions() {
        fileManager.writeToFile(TRANSACTIONS_FILE, new ArrayList<>(transactions.values()));
    }


    @Override
    public Bank saveBank(Bank bank) {
        banks.put(bank.getId(), bank);
        saveBanks();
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
        saveBanks();
    }


    @Override
    public Client saveClient(Client client) {
        clients.put(client.getId(), client);
        saveClients();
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
        saveClients();
    }


    @Override
    public Account saveAccount(Account account) {
        accounts.put(account.getId(), account);
        saveAccounts();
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
        saveAccounts();
    }


    @Override
    public Transaction saveTransaction(Transaction transaction) {
        transactions.put(transaction.getId(), transaction);
        saveTransactions();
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
                    LocalDateTime dt1 = t1.getTimestampAsDate();
                    LocalDateTime dt2 = t2.getTimestampAsDate();
                    if (dt1 == null || dt2 == null) return 0;
                    return dt2.compareTo(dt1);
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
                    return tTime != null && !tTime.isBefore(from) && !tTime.isAfter(to);
                })
                .sorted((t1, t2) -> {
                    LocalDateTime dt1 = t1.getTimestampAsDate();
                    LocalDateTime dt2 = t2.getTimestampAsDate();
                    if (dt1 == null || dt2 == null) return 0;
                    return dt2.compareTo(dt1);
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


        fileManager.deleteFile(BANKS_FILE);
        fileManager.deleteFile(CLIENTS_FILE);
        fileManager.deleteFile(ACCOUNTS_FILE);
        fileManager.deleteFile(TRANSACTIONS_FILE);

        log.info("All data cleared");
    }
}