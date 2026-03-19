package com.bankapp.command;

import com.bankapp.service.BankService;
import java.math.BigDecimal;

public class TransferCommand implements Command {
    private final BankService bankService;

    public TransferCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 3) {
            System.out.println("Ошибка: Недостаточно аргументов");
            System.out.println("  " + getUsage());
            return;
        }

        String fromAccountId = args[0];
        String toAccountId = args[1];

        try {
            BigDecimal amount = new BigDecimal(args[2]);

            var transaction = bankService.transfer(fromAccountId, toAccountId, amount);

            System.out.println("\nПеревод выполнен успешно");
            System.out.println("Сумма: " + amount + " " + transaction.getCurrency());
            System.out.println("Комиссия: " + transaction.getCommission());
            System.out.println("ID транзакции: " + transaction.getId());

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Сумма должна быть числом");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "перевести деньги между счетами";
    }

    @Override
    public String getUsage() {
        return "transfer <fromAccountId> <toAccountId> <сумма>";
    }
}