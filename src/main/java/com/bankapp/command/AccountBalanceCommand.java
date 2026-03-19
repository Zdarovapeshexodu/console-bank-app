package com.bankapp.command;

import com.bankapp.service.BankService;

public class AccountBalanceCommand implements Command {
    private final BankService bankService;

    public AccountBalanceCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            System.out.println("Ошибка: Не указан ID счета");
            System.out.println("  " + getUsage());
            return;
        }

        String accountId = args[0];

        try {
            var account = bankService.getAccount(accountId);
            var balance = bankService.getAccountBalance(accountId);

            System.out.println("\nБаланс счета");
            System.out.println("Номер счета: " + account.getAccountNumber());
            System.out.println("Баланс: " + balance + " " + account.getCurrency());

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "показать баланс счета";
    }

    @Override
    public String getUsage() {
        return "accountbalance <accountId>";
    }
}