package com.bankapp.command;

import com.bankapp.service.BankService;
import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

public class ClientBalanceCommand implements Command {
    private final BankService bankService;

    public ClientBalanceCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            System.out.println("Ошибка: Не указан ID клиента");
            System.out.println("  " + getUsage());
            return;
        }

        String clientId = args[0];

        try {
            var client = bankService.getClient(clientId);
            var accounts = bankService.getClientAccounts(clientId);
            var totalBalance = bankService.getClientTotalBalance(clientId);

            System.out.println("\nБаланс клиента: " + client.getName());
            System.out.println("Тип: " + client.getClientType());

            if (accounts.isEmpty()) {
                System.out.println("У клиента нет счетов");
                return;
            }

            System.out.println("\nСчета:");

            Map<String, BigDecimal> balanceByCurrency = accounts.stream()
                    .collect(Collectors.groupingBy(
                            acc -> acc.getCurrency(),
                            Collectors.reducing(BigDecimal.ZERO, acc -> acc.getBalance(), BigDecimal::add)
                    ));

            for (var acc : accounts) {
                System.out.printf("  %s (%s): %s %s\n",
                        acc.getAccountNumber(),
                        acc.getId().substring(0, 8),
                        acc.getBalance(),
                        acc.getCurrency()
                );
            }

            System.out.println("\nОбщий баланс по валютам:");
            balanceByCurrency.forEach((currency, balance) ->
                    System.out.println("  " + currency + ": " + balance)
            );

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "показать общий баланс клиента по всем счетам";
    }

    @Override
    public String getUsage() {
        return "clientbalance <clientId>";
    }
}