package com.college.stock.util;

import org.springframework.stereotype.Component;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class RequestNoGenerator {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final SecureRandom RND = new SecureRandom();

    public String next() {
        byte[] b = new byte[3];
        RND.nextBytes(b);
        return "REQ-" + LocalDate.now().format(FMT) + "-" +
                String.format("%02X%02X%02X", b[0], b[1], b[2]);
    }
}