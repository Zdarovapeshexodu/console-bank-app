package com.bankapp.command;

import com.bankapp.service.BankService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class CommandRegistry {
    private static final Logger log = LoggerFactory.getLogger(CommandRegistry.class);

    private final Map<String, Command> commands = new HashMap<>();
    private final BankService bankService;

    public CommandRegistry(BankService bankService) {
        this.bankService = bankService;
        registerCommands();
    }

    private void registerCommands() {
        // Регистрируем все команды
        register(new HelpCommand(this));
        register(new CreateBankCommand(bankService));
        register(new ListBanksCommand(bankService));
        register(new GetBankCommand(bankService));
        register(new DeleteBankCommand(bankService));
        register(new CreateClientCommand(bankService));
        register(new ListClientsCommand(bankService));
        register(new GetClientCommand(bankService));
        register(new DeleteClientCommand(bankService));
        register(new OpenAccountCommand(bankService));
        register(new ListAccountsCommand(bankService));
        register(new GetAccountCommand(bankService));
        register(new CloseAccountCommand(bankService));
        register(new TransferCommand(bankService));
        register(new AccountBalanceCommand(bankService));
        register(new ClientBalanceCommand(bankService));
        register(new TransactionsCommand(bankService));
        register(new ExitCommand());

        log.info("Registered {} commands", commands.size());
    }

    public void register(Command command) {
        String commandName = command.getClass().getSimpleName()
                .replace("Command", "")
                .toLowerCase();
        commands.put(commandName, command);
        log.debug("Registered command: {}", commandName);
    }

    public Command getCommand(String name) {
        return commands.get(name.toLowerCase());
    }

    public Map<String, Command> getAllCommands() {
        return new TreeMap<>(commands); // TreeMap для сортировки по ключу
    }

    public boolean hasCommand(String name) {
        return commands.containsKey(name.toLowerCase());
    }
}