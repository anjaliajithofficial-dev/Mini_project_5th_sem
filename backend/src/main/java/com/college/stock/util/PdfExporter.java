package com.college.stock.util;

import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;

@Component
public class PdfExporter {
    public byte[] exportTextReport(String title, String body) {
        String text = title + "\n\n" + body;
        return text.getBytes(StandardCharsets.UTF_8);
    }
}