package com.bankapp.command;

import java.util.Map;
import java.util.TreeMap;

public class HelpCommand implements Command {
    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void execute(String[] args) {
        System.out.println("\n===========================================");
        System.out.println("         ДОСТУПНЫЕ КОМАНДЫ");
        System.out.println("===========================================");

        Map<String, Command> commands = registry.getAllCommands();

        new TreeMap<>(commands).forEach((name, cmd) -> {
            System.out.printf("\n%s\n", name);
            System.out.printf("  %s\n", cmd.getDescription());
            System.out.printf("  Использование: %s\n", cmd.getUsage());
        });

        System.out.println("\n===========================================");
        System.out.println("Советы:");
        System.out.println("• Названия с пробелами берите в кавычки: \"Мой Банк\"");
        System.out.println("• ID можно скопировать из результатов создания");
        System.out.println("===========================================");
    }

    @Override
    public String getDescription() {
        return "показать список всех команд с описанием";
    }

    @Override
    public String getUsage() {
        return "help";
    }
}