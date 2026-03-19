package com.bankapp.command;

import com.bankapp.service.BankService;
import java.util.Scanner;

public class CloseAccountCommand implements Command {
    private final BankService bankService;

    public CloseAccountCommand(BankService bankService) {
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
            var balance = bankService.getAccountBalance(accountId);

            if (balance.compareTo(java.math.BigDecimal.ZERO) > 0) {
                System.out.printf("На счете есть средства: %s\n", balance);
                System.out.print("Перевести их на другой счет перед закрытием? (yes/no): ");
                String confirm = new Scanner(System.in).nextLine().trim().toLowerCase();

                if (!confirm.equals("yes") && !confirm.equals("y")) {
                    System.out.println("Операция отменена");
                    return;
                }

                System.out.println("  Сначала выполните перевод средств, затем повторите закрытие");
                return;
            }

            System.out.print("Вы уверены, что хотите закрыть счет? (yes/no): ");
            String confirm = new Scanner(System.in).nextLine().trim().toLowerCase();

            if (!confirm.equals("yes") && !confirm.equals("y")) {
                System.out.println("Операция отменена");
                return;
            }

            bankService.closeAccount(accountId);
            System.out.println("Счет успешно закрыт");

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "закрыть счет по ID (только с нулевым балансом)";
    }

    @Override
    public String getUsage() {
        return "closeaccount <id>";
    }
}