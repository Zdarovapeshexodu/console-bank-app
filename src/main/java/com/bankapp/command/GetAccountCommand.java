package com.bankapp.command;

import com.bankapp.model.Account;
import com.bankapp.service.BankService;

public class GetAccountCommand implements Command {
    private final BankService bankService;

    public GetAccountCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            System.out.println("Ошибка: Не указан ID счета");
            System.out.println("  " + getUsage());
            return;
        }

        String id = args[0];

        try {
            Account account = bankService.getAccount(id);

            System.out.println("\n=== Информация о счете ===");
            System.out.println("ID: " + account.getId());
            System.out.println("Номер счета: " + account.getAccountNumber());
            System.out.println("Валюта: " + account.getCurrency());
            System.out.println("Баланс: " + account.getBalance() + " " + account.getCurrency());
            System.out.println("ID клиента: " + account.getClientId());
            System.out.println("ID банка: " + account.getBankId());

            try {
                var client = bankService.getClient(account.getClientId());
                System.out.println("Владелец: " + client.getName() + " (" + client.getClientType() + ")");
            } catch (Exception e) {
            }

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "получить информацию о счете по ID";
    }

    @Override
    public String getUsage() {
        return "getaccount <id>";
    }
}