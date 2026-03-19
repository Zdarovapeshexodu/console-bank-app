package com.bankapp.command;

import com.bankapp.model.Account;
import com.bankapp.service.BankService;
import java.util.List;

public class ListAccountsCommand implements Command {
    private final BankService bankService;

    public ListAccountsCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            System.out.println("Ошибка: Не указан ID клиента");
            System.out.println("  " + getUsage());
            return;
        }

        try {
            List<Account> accounts;
            String title;

            if (args[0].equals("bank") && args.length >= 2) {
                accounts = bankService.getBankAccounts(args[1]);
                title = "Счета банка " + args[1];
            } else {
                accounts = bankService.getClientAccounts(args[0]);
                title = "Счета клиента " + args[0];
            }

            if (accounts.isEmpty()) {
                System.out.println("Счетов не найдено");
                return;
            }

            System.out.println("\n=== " + title + " ===");
            System.out.printf("%-20s %-36s %-10s %-12s %s\n",
                    "Номер счета", "ID", "Валюта", "Баланс", "Банк ID");
            System.out.println("--------------------------------------------------------------------------------");

            for (Account acc : accounts) {
                System.out.printf("%-20s %-36s %-10s %-12.2f %s\n",
                        acc.getAccountNumber(),
                        acc.getId(),
                        acc.getCurrency(),
                        acc.getBalance(),
                        acc.getBankId().substring(0, 8) + "..."
                );
            }
            System.out.println("--------------------------------------------------------------------------------");
            System.out.println("Всего счетов: " + accounts.size());

            double total = accounts.stream()
                    .mapToDouble(a -> a.getBalance().doubleValue())
                    .sum();
            System.out.printf("Общий баланс: %.2f\n", total);

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "показать счета клиента или банка";
    }

    @Override
    public String getUsage() {
        return "listaccounts <clientId>  или  listaccounts bank <bankId>";
    }
}