package com.bankapp.command;

import com.bankapp.model.Transaction;
import com.bankapp.service.BankService;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TransactionsCommand implements Command {
    private final BankService bankService;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public TransactionsCommand(BankService bankService) {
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
            List<Transaction> transactions = bankService.getAccountTransactions(accountId);

            if (transactions.isEmpty()) {
                System.out.println("По счету нет транзакций");
                return;
            }

            System.out.println("\nИстория операций по счету " + account.getAccountNumber());
            System.out.println("Текущий баланс: " + account.getBalance() + " " + account.getCurrency());
            System.out.println("\nДата и время          | Тип           | Сумма      | Комиссия | Описание");
            System.out.println("--------------------------------------------------------------------------------");

            for (Transaction t : transactions) {
                String type;
                if (t.getFromAccountId().equals(accountId)) {
                    type = "Списание";
                } else {
                    type = "Поступление";
                }

                String amount = t.getAmount() + " " + t.getCurrency();
                String commission = t.getCommission().compareTo(java.math.BigDecimal.ZERO) > 0
                        ? t.getCommission() + ""
                        : "-";

                String dateTime = t.getTimestampAsDate() != null
                        ? t.getTimestampAsDate().format(DATE_FORMAT)
                        : t.getTimestamp();

                System.out.printf("%-19s | %-11s | %-10s | %-8s | %s\n",
                        dateTime,
                        type,
                        amount,
                        commission,
                        truncate(t.getDescription(), 30)
                );
            }
            System.out.println("--------------------------------------------------------------------------------");
            System.out.println("Всего операций: " + transactions.size());

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private String truncate(String str, int length) {
        if (str == null) return "";
        if (str.length() <= length) return str;
        return str.substring(0, length - 3) + "...";
    }

    @Override
    public String getDescription() {
        return "показать историю транзакций по счету";
    }

    @Override
    public String getUsage() {
        return "transactions <accountId>";
    }
}