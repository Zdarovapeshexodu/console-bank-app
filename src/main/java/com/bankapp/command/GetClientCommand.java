package com.bankapp.command;

import com.bankapp.model.Account;
import com.bankapp.model.Client;
import com.bankapp.service.BankService;
import java.math.BigDecimal;
import java.util.List;

public class GetClientCommand implements Command {
    private final BankService bankService;

    public GetClientCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            System.out.println("Ошибка: Не указан ID клиента");
            System.out.println("  " + getUsage());
            return;
        }

        String id = args[0];

        try {
            Client client = bankService.getClient(id);
            List<Account> accounts = bankService.getClientAccounts(id);
            BigDecimal totalBalance = bankService.getClientTotalBalance(id);

            System.out.println("\n=== Информация о клиенте ===");
            System.out.println("ID: " + client.getId());
            System.out.println("Имя: " + client.getName());
            System.out.println("Тип: " + client.getClientType());
            System.out.println("Всего счетов: " + accounts.size());
            System.out.println("Общий баланс: " + totalBalance + " ?");

            if (!accounts.isEmpty()) {
                System.out.println("\nСчета клиента:");
                for (Account acc : accounts) {
                    System.out.printf("  %s (%s): %s %s\n",
                            acc.getAccountNumber(),
                            acc.getId().substring(0, 8) + "...",
                            acc.getBalance(),
                            acc.getCurrency()
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "получить информацию о клиенте по ID";
    }

    @Override
    public String getUsage() {
        return "getclient <id>";
    }
}