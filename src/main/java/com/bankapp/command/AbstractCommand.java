package com.bankapp.command;

import com.bankapp.service.BankService;



public abstract class AbstractCommand implements Command {
    protected final BankService bankService;

    public AbstractCommand(BankService bankService) {
        this.bankService = bankService;
    }

    protected void validateArgs(String[] args, int expectedCount, String usage) {
        if (args.length < expectedCount) {
            throw new IllegalArgumentException("Not enough arguments. Usage: " + usage);
        }
    }

    protected void printSuccess(String message) {
        System.out.println("✓ " + message);
    }

    protected void printError(String message) {
        System.out.println(" Error: " + message);
    }

    protected void printInfo(String message) {
        System.out.println("ℹ " + message);
    }
}