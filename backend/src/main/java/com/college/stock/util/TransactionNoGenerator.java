package com.college.stock.util;

import org.springframework.stereotype.Component;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class TransactionNoGenerator {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom RND = new SecureRandom();

    public String next() {
        byte[] b = new byte[2];
        RND.nextBytes(b);
        return "TRX-" + LocalDateTime.now().format(FMT) + "-" +
                String.format("%02X%02X", b[0], b[1]);
    }
}