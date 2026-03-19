package com.bankapp.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Account {
    private String id;
    private String accountNumber;
    private String currency;
    private BigDecimal balance;
    private String clientId;
    private String bankId;


    public Account() {}


    public Account(String id, String accountNumber, String currency,
                   BigDecimal balance, String clientId, String bankId) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.currency = currency;
        this.balance = balance;
        this.clientId = clientId;
        this.bankId = bankId;
    }


    public Account(String accountNumber, String currency, String clientId, String bankId) {
        this.id = UUID.randomUUID().toString();
        this.accountNumber = accountNumber;
        this.currency = currency;
        this.balance = BigDecimal.ZERO;
        this.clientId = clientId;
        this.bankId = bankId;
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getBankId() { return bankId; }
    public void setBankId(String bankId) { this.bankId = bankId; }


    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            this.balance = this.balance.add(amount);
        } else {
            throw new IllegalArgumentException("Сумма депозита должна быть положительной");
        }
    }

    public void withdraw(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма снятия должна быть положительной");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Недостаточно средств");
        }
        this.balance = this.balance.subtract(amount);
    }

    @Override
    public String toString() {
        return String.format("Account{id='%s', number='%s', currency='%s', balance=%s, clientId='%s', bankId='%s'}",
                id, accountNumber, currency, balance, clientId, bankId);
    }
}