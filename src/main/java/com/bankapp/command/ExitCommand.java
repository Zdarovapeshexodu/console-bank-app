package com.bankapp.command;

public class ExitCommand implements Command {

    @Override
    public void execute(String[] args) {
        System.out.println("Завершение работы приложения...");
        System.out.println("До свидания!");
        System.exit(0);
    }

    @Override
    public String getDescription() {
        return "выйти из приложения";
    }

    @Override
    public String getUsage() {
        return "exit";
    }
}