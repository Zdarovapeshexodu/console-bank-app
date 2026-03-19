package com.bankapp.service;

import com.bankapp.model.*;
import com.bankapp.repository.Repository;
import com.bankapp.exception.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BankServiceImpl implements BankService {

    private static final Logger log = LoggerFactory.getLogger(BankServiceImpl.class);

    private final Repository repository;

    public BankServiceImpl(Repository repository) {
        this.repository = repository;
    }

    @Override
    public Bank createBank(String name, BigDecimal commissionForForeignBanks) {
        log.info("Creating new bank with name: {}", name);

        // Проверяем, не существует ли уже банк с таким именем
        repository.findBankByName(name).ifPresent(b -> {
            throw new IllegalArgumentException("Bank with name " + name + " already exists");
        });

        Bank bank = new Bank(name, commissionForForeignBanks);
        return repository.saveBank(bank);
    }

    @Override
    public Bank createBank(String name, BigDecimal commissionForForeignBanks,
                           BigDecimal individualCommission, BigDecimal legalCommission) {
        Bank bank = createBank(name, commissionForForeignBanks);
        bank.addCommission(ClientType.INDIVIDUAL, individualCommission);
        bank.addCommission(ClientType.LEGAL, legalCommission);
        return repository.saveBank(bank);
    }

    @Override
    public Bank getBank(String id) {
        return repository.findBankById(id)
                .orElseThrow(() -> new BankNotFoundException("Bank not found with id: " + id));
    }

    @Override
    public Bank getBankByName(String name) {
        return repository.findBankByName(name)
                .orElseThrow(() -> new BankNotFoundException("Bank not found with name: " + name));
    }

    @Override
    public List<Bank> getAllBanks() {
        return repository.findAllBanks();
    }

    @Override
    public void updateBankCommission(String bankId, ClientType clientType, BigDecimal newCommission) {
        log.info("Updating commission for bank {} and client type {} to {}", bankId, clientType, newCommission);

        Bank bank = getBank(bankId);
        bank.addCommission(clientType, newCommission);
        repository.saveBank(bank);
    }

    @Override
    public void deleteBank(String id) {
        log.info("Deleting bank with id: {}", id);

        // Проверяем, есть ли счета в этом банке
        List<Account> bankAccounts = repository.findAccountsByBank(id);
        if (!bankAccounts.isEmpty()) {
            throw new IllegalStateException("Cannot delete bank with existing accounts");
        }

        repository.deleteBank(id);
    }

    @Override
    public Client createClient(String name, ClientType clientType) {
        log.info("Creating new client: {} with type: {}", name, clientType);

        Client client = new Client(name, clientType);
        return repository.saveClient(client);
    }

    @Override
    public Client getClient(String id) {
        return repository.findClientById(id)
                .orElseThrow(() -> new ClientNotFoundException("Client not found with id: " + id));
    }

    @Override
    public List<Client> getAllClients() {
        return repository.findAllClients();
    }

    @Override
    public List<Client> getClientsByBank(String bankId) {
        return repository.findClientsByBank(bankId);
    }

    @Override
    public void deleteClient(String id) {
        log.info("Deleting client with id: {}", id);

        // Проверяем, есть ли счета у клиента
        List<Account> clientAccounts = repository.findAccountsByClient(id);
        if (!clientAccounts.isEmpty()) {
            throw new IllegalStateException("Cannot delete client with existing accounts");
        }

        repository.deleteClient(id);
    }

    @Override
    public Account openAccount(String clientId, String bankId, String currency) {
        return openAccount(clientId, bankId, currency, BigDecimal.ZERO);
    }

    @Override
    public Account openAccount(String clientId, String bankId, String currency, BigDecimal initialBalance) {
        log.info("Opening account for client {} in bank {} with currency {}", clientId, bankId, currency);


        Client client = getClient(clientId);
        Bank bank = getBank(bankId);


        String accountNumber = generateAccountNumber(bankId, currency);

        Account account = new Account(accountNumber, currency, clientId, bankId);

        if (initialBalance.compareTo(BigDecimal.ZERO) > 0) {
            account.deposit(initialBalance);
        }

        Account savedAccount = repository.saveAccount(account);


        client.addAccount(savedAccount);
        repository.saveClient(client);

        log.info("Account opened successfully with number: {}", accountNumber);
        return savedAccount;
    }

    private String generateAccountNumber(String bankId, String currency) {

        return bankId.substring(0, Math.min(4, bankId.length())) +
                currency +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    public Account getAccount(String id) {
        return repository.findAccountById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));
    }

    @Override
    public Account getAccountByNumber(String accountNumber) {
        return repository.findAccountByNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));
    }

    @Override
    public List<Account> getClientAccounts(String clientId) {
        return repository.findAccountsByClient(clientId);
    }

    @Override
    public List<Account> getBankAccounts(String bankId) {
        return repository.findAccountsByBank(bankId);
    }

    @Override
    public void closeAccount(String accountId) {
        log.info("Closing account with id: {}", accountId);

        Account account = getAccount(accountId);


        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Cannot close account with non-zero balance");
        }

        repository.deleteAccount(accountId);
    }

    @Override
    public Transaction transfer(String fromAccountId, String toAccountId, BigDecimal amount) {
        log.info("Initiating transfer from {} to {} amount: {}", fromAccountId, toAccountId, amount);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }


        Account fromAccount = getAccount(fromAccountId);
        Account toAccount = getAccount(toAccountId);


        if (!fromAccount.getCurrency().equals(toAccount.getCurrency())) {
            throw new CurrencyMismatchException("Cannot transfer between different currencies: " +
                    fromAccount.getCurrency() + " -> " + toAccount.getCurrency());
        }


        Bank fromBank = getBank(fromAccount.getBankId());
        Bank toBank = getBank(toAccount.getBankId());


        Client fromClient = getClient(fromAccount.getClientId());


        BigDecimal commission = calculateCommission(fromBank, toBank, fromClient, amount);
        BigDecimal totalDeduction = amount.add(commission);


        if (fromAccount.getBalance().compareTo(totalDeduction) < 0) {
            throw new InsufficientFundsException(
                    String.format("Insufficient funds. Required: %s (including commission: %s), Available: %s",
                            totalDeduction, commission, fromAccount.getBalance())
            );
        }


        fromAccount.withdraw(totalDeduction);
        toAccount.deposit(amount);


        repository.saveAccount(fromAccount);
        repository.saveAccount(toAccount);


        String description = createTransferDescription(fromBank, toBank, commission);
        Transaction transaction = new Transaction(
                fromAccountId, toAccountId, amount,
                fromAccount.getCurrency(), commission, description
        );

        Transaction savedTransaction = repository.saveTransaction(transaction);

        log.info("Transfer completed successfully. Transaction id: {}", savedTransaction.getId());
        return savedTransaction;
    }

    private BigDecimal calculateCommission(Bank fromBank, Bank toBank, Client client, BigDecimal amount) {

        if (fromBank.getId().equals(toBank.getId())) {
            return BigDecimal.ZERO;
        }


        BigDecimal commission = fromBank.getCommissionForClientType(client.getClientType());


        if (commission == null) {
            commission = fromBank.getCommissionForForeignBanks();
        }

        return amount.multiply(commission).divide(new BigDecimal("100"));
    }

    private String createTransferDescription(Bank fromBank, Bank toBank, BigDecimal commission) {
        if (fromBank.getId().equals(toBank.getId())) {
            return String.format("Internal transfer in %s", fromBank.getName());
        } else {
            return String.format("Transfer from %s to %s (commission: %s)",
                    fromBank.getName(), toBank.getName(), commission);
        }
    }

    @Override
    public List<Transaction> getAccountTransactions(String accountId) {
        return repository.findTransactionsByAccount(accountId);
    }

    @Override
    public List<Transaction> getClientTransactions(String clientId, LocalDateTime from, LocalDateTime to) {
        return repository.findTransactionsByClient(clientId, from, to);
    }

    @Override
    public BigDecimal getAccountBalance(String accountId) {
        return getAccount(accountId).getBalance();
    }

    @Override
    public BigDecimal getClientTotalBalance(String clientId) {
        return getClientAccounts(clientId).stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}