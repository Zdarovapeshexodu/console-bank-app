package com.bankapp.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Client {
    private String id;
    private String name;
    private ClientType clientType;
    private List<Account> accounts;


    public Client() {}


    public Client(String id, String name, ClientType clientType, List<Account> accounts) {
        this.id = id;
        this.name = name;
        this.clientType = clientType;
        this.accounts = accounts;
    }

    // Конструктор для нового клиента
    public Client(String name, ClientType clientType) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.clientType = clientType;
        this.accounts = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public ClientType getClientType() { return clientType; }
    public void setClientType(ClientType clientType) { this.clientType = clientType; }

    public List<Account> getAccounts() { return accounts; }
    public void setAccounts(List<Account> accounts) { this.accounts = accounts; }


    public void addAccount(Account account) {
        if (this.accounts == null) {
            this.accounts = new ArrayList<>();
        }
        this.accounts.add(account);
    }

    public BigDecimal getTotalBalance() {
        return accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String toString() {
        return String.format("Client{id='%s', name='%s', type=%s, accounts=%d}",
                id, name, clientType, accounts != null ? accounts.size() : 0);
    }
}