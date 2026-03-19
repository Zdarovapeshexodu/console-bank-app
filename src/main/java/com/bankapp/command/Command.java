package com.bankapp.command;

public interface Command {
    void execute(String[] args);
    String getDescription();
    String getUsage();
}