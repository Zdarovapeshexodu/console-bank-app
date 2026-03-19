package com.bankapp.command;

import com.bankapp.model.Client;
import com.bankapp.model.ClientType;
import com.bankapp.service.BankService;

public class CreateClientCommand implements Command {
    private final BankService bankService;

    public CreateClientCommand(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 2) {
            System.out.println("Ошибка: Недостаточно аргументов");
            System.out.println("  " + getUsage());
            return;
        }

        String name;
        ClientType type;

        try {
            if (args[0].startsWith("\"")) {
                StringBuilder nameBuilder = new StringBuilder();
                int i = 0;
                while (i < args.length) {
                    nameBuilder.append(args[i]).append(" ");
                    if (args[i].endsWith("\"")) {
                        i++;
                        break;
                    }
                    i++;
                }
                name = nameBuilder.toString().trim().replaceAll("^\"|\"$", "");

                if (i < args.length) {
                    type = ClientType.valueOf(args[i].toUpperCase());
                } else {
                    throw new IllegalArgumentException("Не указан тип клиента");
                }
            } else {
                name = args[0];
                type = ClientType.valueOf(args[1].toUpperCase());
            }

            Client client = bankService.createClient(name, type);
            System.out.println("\nКлиент успешно создан!");
            System.out.println("ID: " + client.getId());
            System.out.println("Имя: " + client.getName());
            System.out.println("Тип: " + client.getClientType());

        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: Неверный тип клиента. Используйте INDIVIDUAL или LEGAL");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "создать нового клиента";
    }

    @Override
    public String getUsage() {
        return "createclient \"<имя>\" <тип>   (тип: INDIVIDUAL или LEGAL)";
    }
}