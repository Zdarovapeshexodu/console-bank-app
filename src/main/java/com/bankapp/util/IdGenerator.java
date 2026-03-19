package com.bankapp.util;

import java.util.UUID;

public class IdGenerator {
    public static String generateId() {
        return UUID.randomUUID().toString();
    }

    public static String generateAccountNumber(String bankId, String currency) {
        return bankId.substring(0, Math.min(4, bankId.length())) +
                currency +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}