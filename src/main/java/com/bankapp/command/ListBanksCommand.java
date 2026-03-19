package com.bankapp.command;

import com.bankapp.model.Bank;
import com.bankapp.service.BankService;

import java.util.List;

public class ListBanksCommand extends AbstractCommand {

    public ListBanksCommand(BankService bankService) {
        super(bankService);
    }

    @Override
    public void execute(String[] args) {
        List<Bank> banks = bankService.getAllBanks();

        if (banks.isEmpty()) {
            printInfo("Банков не найдено");
            return;
        }

        System.out.println("\n=== Список банков ===");
        for (Bank bank : banks) {
            System.out.printf("ID: %s | Название: %s | Комиссия: %s%%%n",
                    bank.getId(), bank.getName(), bank.getCommissionForForeignBanks());

            if (bank.getCommissions() != null && !bank.getCommissions().isEmpty()) {
                System.out.printf("   Комиссии: физ.лица: %s%%, юр.лица: %s%%%n",
                        bank.getCommissionForClientType(com.bankapp.model.ClientType.INDIVIDUAL),
                        bank.getCommissionForClientType(com.bankapp.model.ClientType.LEGAL));
            }
        }
        System.out.println("=== Конец списка ===\n");
    }

    @Override
    public String getDescription() {
        return "Показать все банки";
    }

    @Override
    public String getUsage() {
        return "listbanks";
    }
}