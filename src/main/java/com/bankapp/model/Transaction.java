package com.bankapp.model;

import com.bankapp.util.DateUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private String id;
    private String fromAccountId;
    private String toAccountId;
    private BigDecimal amount;
    private String currency;
    private BigDecimal commission;
    private String timestamp;
    private String description;


    public Transaction() {}


    public Transaction(String id, String fromAccountId, String toAccountId,
                       BigDecimal amount, String currency, BigDecimal commission,
                       String timestamp, String description) {
        this.id = id;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.currency = currency;
        this.commission = commission;
        this.timestamp = timestamp;
        this.description = description;
    }


    public Transaction(String fromAccountId, String toAccountId,
                       BigDecimal amount, String currency,
                       BigDecimal commission, String description) {
        this.id = UUID.randomUUID().toString();
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.currency = currency;
        this.commission = commission;
        this.timestamp = DateUtils.toString(LocalDateTime.now());
        this.description = description;
    }

    public Transaction(String fromAccountId, String toAccountId,
                       BigDecimal amount, String currency, String description) {
        this(fromAccountId, toAccountId, amount, currency, BigDecimal.ZERO, description);
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFromAccountId() { return fromAccountId; }
    public void setFromAccountId(String fromAccountId) { this.fromAccountId = fromAccountId; }

    public String getToAccountId() { return toAccountId; }
    public void setToAccountId(String toAccountId) { this.toAccountId = toAccountId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getCommission() { return commission; }
    public void setCommission(BigDecimal commission) { this.commission = commission; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }


    public LocalDateTime getTimestampAsDate() {
        return DateUtils.fromString(this.timestamp);
    }

    public void setTimestampFromDate(LocalDateTime dateTime) {
        this.timestamp = DateUtils.toString(dateTime);
    }

    @Override
    public String toString() {
        return String.format("Transaction{id='%s', from='%s', to='%s', amount=%s %s, commission=%s, time=%s}",
                id, fromAccountId, toAccountId, amount, currency, commission, timestamp);
    }
}