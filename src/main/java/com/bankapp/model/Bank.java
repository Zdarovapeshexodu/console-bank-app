package com.bankapp.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Bank {
    private String id;
    private String name;
    private BigDecimal commissionForForeignBanks;
    private Map<ClientType, BigDecimal> commissions;


    public Bank() {}


    public Bank(String id, String name, BigDecimal commissionForForeignBanks,
                Map<ClientType, BigDecimal> commissions) {
        this.id = id;
        this.name = name;
        this.commissionForForeignBanks = commissionForForeignBanks;
        this.commissions = commissions;
    }


    public Bank(String name, BigDecimal commissionForForeignBanks) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.commissionForForeignBanks = commissionForForeignBanks;
        this.commissions = new HashMap<>();
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getCommissionForForeignBanks() { return commissionForForeignBanks; }
    public void setCommissionForForeignBanks(BigDecimal commissionForForeignBanks) {
        this.commissionForForeignBanks = commissionForForeignBanks;
    }

    public Map<ClientType, BigDecimal> getCommissions() { return commissions; }
    public void setCommissions(Map<ClientType, BigDecimal> commissions) {
        this.commissions = commissions;
    }


    public void addCommission(ClientType clientType, BigDecimal commission) {
        if (this.commissions == null) {
            this.commissions = new HashMap<>();
        }
        this.commissions.put(clientType, commission);
    }

    public BigDecimal getCommissionForClientType(ClientType clientType) {
        return commissions != null ? commissions.get(clientType) : BigDecimal.ZERO;
    }

    @Override
    public String toString() {
        return String.format("Bank{id='%s', name='%s', commissionForForeignBanks=%s, commissions=%s}",
                id, name, commissionForForeignBanks, commissions);
    }
}