package com.bankapp.command;

import com.bankapp.model.Bank;
import com.bankapp.service.BankService;

public class GetBankCommand implements Command {
    private final BankService bankService;

    public GetBankCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            System.out.println("Ошибка: Не указан ID банка");
            System.out.println("  " + getUsage());
            return;
        }

        String id = args[0];

        try {
            Bank bank = bankService.getBank(id);
            System.out.println("\n=== Информация о банке ===");
            System.out.println("ID: " + bank.getId());
            System.out.println("Название: " + bank.getName());
            System.out.println("Комиссия для межбанковских переводов: " +
                    bank.getCommissionForForeignBanks() + "%");

            if (bank.getCommissions() != null && !bank.getCommissions().isEmpty()) {
                System.out.println("\nКомиссии по типам клиентов:");
                bank.getCommissions().forEach((type, commission) ->
                        System.out.println("  " + type + ": " + commission + "%")
                );
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "получить информацию о банке по ID";
    }

    @Override
    public String getUsage() {
        return "getbank <id>";
    }
}