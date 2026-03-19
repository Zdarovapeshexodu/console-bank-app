package com.bankapp.command;

import com.bankapp.model.Client;
import com.bankapp.service.BankService;
import java.util.List;

public class ListClientsCommand implements Command {
    private final BankService bankService;

    public ListClientsCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        try {
            List<Client> clients = bankService.getAllClients();

            if (clients.isEmpty()) {
                System.out.println("Клиентов не найдено");
                return;
            }

            System.out.println("\n=== Список всех клиентов ===");
            System.out.printf("%-36s %-20s %-10s %s\n", "ID", "Имя", "Тип", "Счетов");
            System.out.println("----------------------------------------------------------------");

            for (Client client : clients) {
                System.out.printf("%-36s %-20s %-10s %d\n",
                        client.getId(),
                        truncate(client.getName(), 20),
                        client.getClientType(),
                        client.getAccounts() != null ? client.getAccounts().size() : 0
                );
            }
            System.out.println("----------------------------------------------------------------");
            System.out.println("Всего клиентов: " + clients.size());

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private String truncate(String str, int length) {
        if (str.length() <= length) return str;
        return str.substring(0, length - 3) + "...";
    }

    @Override
    public String getDescription() {
        return "показать список всех клиентов";
    }

    @Override
    public String getUsage() {
        return "listclients";
    }
}