package com.bankapp.service;

import com.bankapp.model.Bank;
import com.bankapp.model.Client;
import com.bankapp.model.Account;
import com.bankapp.model.Transaction;
import com.bankapp.model.ClientType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface BankService {
    Bank createBank(String name, BigDecimal commissionForForeignBanks);
    Bank createBank(String name, BigDecimal commissionForForeignBanks,
                    BigDecimal individualCommission, BigDecimal legalCommission);
    Bank getBank(String id);
    Bank getBankByName(String name);
    List<Bank> getAllBanks();
    void updateBankCommission(String bankId, ClientType clientType, BigDecimal newCommission);
    void deleteBank(String id);


    Client createClient(String name, ClientType clientType);
    Client getClient(String id);
    List<Client> getAllClients();
    List<Client> getClientsByBank(String bankId);
    void deleteClient(String id);


    Account openAccount(String clientId, String bankId, String currency);
    Account openAccount(String clientId, String bankId, String currency, BigDecimal initialBalance);
    Account getAccount(String id);
    Account getAccountByNumber(String accountNumber);
    List<Account> getClientAccounts(String clientId);
    List<Account> getBankAccounts(String bankId);
    void closeAccount(String accountId);

    Transaction transfer(String fromAccountId, String toAccountId, BigDecimal amount);
    List<Transaction> getAccountTransactions(String accountId);
    List<Transaction> getClientTransactions(String clientId, LocalDateTime from, LocalDateTime to);


    BigDecimal getAccountBalance(String accountId);
    BigDecimal getClientTotalBalance(String clientId);
}