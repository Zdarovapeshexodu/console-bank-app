package com.bankapp.command;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

public class ConsoleHandler {
    private static final Logger log = LoggerFactory.getLogger(ConsoleHandler.class);

    private final CommandRegistry registry;
    private final Scanner scanner;
    private boolean running = true;

    public ConsoleHandler(CommandRegistry registry) {
        this.registry = registry;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printWelcomeMessage();

        while (running) {
            try {
                System.out.print("\n> ");
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue;
                }

                processCommand(input);

            } catch (Exception e) {
                log.error("Error processing command", e);
                System.out.println(" Непредвиденная ошибка: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private void processCommand(String input) {
        String[] parts = input.split("\\s+");
        String commandName = parts[0].toLowerCase();
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, parts.length - 1);

        if (!registry.hasCommand(commandName)) {
            System.out.println(" Неизвестная команда: " + commandName);
            System.out.println("  Введите 'help' для списка команд");
            return;
        }

        Command command = registry.getCommand(commandName);


        command.execute(args);
    }

    private void printWelcomeMessage() {
        System.out.println("========================================");
        System.out.println("   Добро пожаловать в Bank Console App");
        System.out.println("========================================");
        System.out.println("Введите 'help' для списка команд");
        System.out.println("Введите 'exit' для выхода");
    }

    public void stop() {
        this.running = false;
    }
}