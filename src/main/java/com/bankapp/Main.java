package com.bankapp;

import com.bankapp.command.CommandRegistry;
import com.bankapp.command.ConsoleHandler;
import com.bankapp.repository.JsonRepository;
import com.bankapp.repository.Repository;
import com.bankapp.service.BankService;
import com.bankapp.service.BankServiceImpl;
import com.bankapp.model.ClientType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    static {
        System.out.println(">>> Main static init START");
        try {

            checkClass("com.bankapp.repository.Repository");
            checkClass("com.bankapp.repository.JsonRepository");
            checkClass("com.bankapp.service.BankService");
            checkClass("com.bankapp.service.BankServiceImpl");
            checkClass("com.bankapp.command.Command");
            checkClass("com.bankapp.command.CommandRegistry");
            checkClass("com.bankapp.model.Transaction");
            checkClass("com.bankapp.util.DateUtils");
        } catch (Throwable t) {
            System.err.println("!!! Error in Main static init: " + t);
            t.printStackTrace();
            throw new ExceptionInInitializerError(t);
        }
        System.out.println("<<< Main static init END");
    }

    private static void checkClass(String className) {
        try {
            Class.forName(className);
            System.out.println("  ✓ " + className);
        } catch (ClassNotFoundException e) {
            System.err.println(" ✗ " + className + " - NOT FOUND");
            throw new RuntimeException("Class not found: " + className);
        }
    }

    public static void main(String[] args) {
        System.out.println("\n=== Запуск Bank Console Application ===\n");
        log.info("Starting Bank Console Application");

        try {
            System.out.println(" Инициализация репозитория...");
            Repository repository = new JsonRepository();
            System.out.println("✓ Репозиторий инициализирован");

            System.out.println(" Инициализация сервиса...");
            BankService bankService = new BankServiceImpl(repository);
            System.out.println(" Сервис инициализирован");

            System.out.println(" Инициализация команд...");
            CommandRegistry commandRegistry = new CommandRegistry(bankService);
            System.out.println(" Команды инициализированы");

            System.out.println(" Инициализация консольного обработчика...");
            ConsoleHandler consoleHandler = new ConsoleHandler(commandRegistry);
            System.out.println(" Консольный обработчик инициализирован");

            if (bankService.getAllBanks().isEmpty()) {
                System.out.println("\n Загрузка тестовых данных...");
                initializeTestData(bankService);
            }

            System.out.println("\n Приложение успешно инициализировано!");
            consoleHandler.start();

        } catch (Exception e) {
            System.err.println("\n КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
            e.printStackTrace();
            log.error("Fatal error", e);
            System.exit(1);
        }
    }

    private static void initializeTestData(BankService bankService) {
        try {
            log.info("Initializing test data");
            var bank = bankService.createBank("Тестовый Банк",
                    new BigDecimal("1.5"),
                    new BigDecimal("1.0"),
                    new BigDecimal("2.0"));

            var client1 = bankService.createClient("Иван Петров", ClientType.INDIVIDUAL);
            bankService.openAccount(client1.getId(), bank.getId(), "RUB",
                    new BigDecimal("10000"));

            var client2 = bankService.createClient("ООО Ромашка", ClientType.LEGAL);
            bankService.openAccount(client2.getId(), bank.getId(), "RUB",
                    new BigDecimal("50000"));

            System.out.println(" Тестовые данные загружены");

        } catch (Exception e) {
            log.warn("Could not initialize test data: {}", e.getMessage());
        }
    }
}