package com.bankapp.command;

import com.bankapp.model.Bank;
import com.bankapp.service.BankService;

import java.math.BigDecimal;

public class CreateBankCommand extends AbstractCommand {

    public CreateBankCommand(BankService bankService) {
        super(bankService);
    }

    @Override
    public void execute(String[] args) {
        try {
            if (args.length == 2) {
                // createbank "Название банка" 1.5
                String name = args[0];
                BigDecimal commission = new BigDecimal(args[1]);

                Bank bank = bankService.createBank(name, commission);
                printSuccess("Банк создан: " + bank.getName() + " (ID: " + bank.getId() + ")");

            } else if (args.length == 4) {
                // createbank "Название банка" 1.5 0.5 1.0
                String name = args[0];
                BigDecimal foreignCommission = new BigDecimal(args[1]);
                BigDecimal individualCommission = new BigDecimal(args[2]);
                BigDecimal legalCommission = new BigDecimal(args[3]);

                Bank bank = bankService.createBank(name, foreignCommission,
                        individualCommission, legalCommission);
                printSuccess("Банк создан с индивидуальными комиссиями: " + bank.getName() +
                        " (ID: " + bank.getId() + ")");
            } else {
                printError("Неверное количество аргументов");
                System.out.println("Использование: " + getUsage());
            }
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "Создать новый банк";
    }

    @Override
    public String getUsage() {
        return "createbank \"название\" комиссия [комиссия_физ комиссия_юр]";
    }
}