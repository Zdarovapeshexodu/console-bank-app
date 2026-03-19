package com.bankapp.command;

import com.bankapp.service.BankService;
import java.util.Scanner;

public class DeleteClientCommand implements Command {
    private final BankService bankService;

    public DeleteClientCommand(BankService bankService) {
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

        System.out.print("Вы уверены, что хотите удалить клиента? (yes/no): ");
        String confirm = new Scanner(System.in).nextLine().trim().toLowerCase();

        if (!confirm.equals("yes") && !confirm.equals("y")) {
            System.out.println("Операция отменена");
            return;
        }

        try {
            bankService.deleteClient(id);
            System.out.println("Клиент успешно удален");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            System.out.println("  Возможно, у клиента есть счета. Сначала закройте все счета.");
        }
    }

    @Override
    public String getDescription() {
        return "удалить клиента по ID (только без счетов)";
    }

    @Override
    public String getUsage() {
        return "deleteclient <id>";
    }
}