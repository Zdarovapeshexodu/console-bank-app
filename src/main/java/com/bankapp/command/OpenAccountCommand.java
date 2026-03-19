package com.bankapp.command;

import com.bankapp.model.Account;
import com.bankapp.service.BankService;
import java.math.BigDecimal;

public class OpenAccountCommand implements Command {
    private final BankService bankService;

    public OpenAccountCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 3) {
            System.out.println("Ошибка: Недостаточно аргументов");
            System.out.println("  " + getUsage());
            return;
        }

        String clientId = args[0];
        String bankId = args[1];
        String currency = args[2].toUpperCase();

        if (!currency.matches("RUB|USD|EUR")) {
            System.out.println("Предупреждение: нестандартная валюта: " + currency);
            System.out.print("Продолжить? (yes/no): ");
            String confirm = new java.util.Scanner(System.in).nextLine().trim().toLowerCase();
            if (!confirm.equals("yes") && !confirm.equals("y")) {
                System.out.println("Операция отменена");
                return;
            }
        }

        try {
            Account account;
            if (args.length >= 4) {
                BigDecimal initialBalance = new BigDecimal(args[3]);
                account = bankService.openAccount(clientId, bankId, currency, initialBalance);
                System.out.printf("Счет успешно открыт с балансом %s %s\n",
                        initialBalance, currency);
            } else {
                account = bankService.openAccount(clientId, bankId, currency);
                System.out.println("Счет успешно открыт (нулевой баланс)");
            }

            System.out.println("ID счета: " + account.getId());
            System.out.println("Номер счета: " + account.getAccountNumber());

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "открыть новый счет для клиента";
    }

    @Override
    public String getUsage() {
        return "openaccount <clientId> <bankId> <валюта> [начальный_баланс]";
    }
}