package com.bankapp.command;

import com.bankapp.service.BankService;
import java.util.Scanner;

public class DeleteBankCommand implements Command {
    private final BankService bankService;

    public DeleteBankCommand(BankService bankService) {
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

        System.out.print("Вы уверены, что хотите удалить банк? (yes/no): ");
        String confirm = new Scanner(System.in).nextLine().trim().toLowerCase();

        if (!confirm.equals("yes") && !confirm.equals("y")) {
            System.out.println("Операция отменена");
            return;
        }

        try {
            bankService.deleteBank(id);
            System.out.println("Банк успешно удален");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            System.out.println("  Возможно, у банка есть счета. Сначала закройте все счета.");
        }
    }

    @Override
    public String getDescription() {
        return "удалить банк по ID (только без счетов)";
    }

    @Override
    public String getUsage() {
        return "deletebank <id>";
    }
}