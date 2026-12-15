package com.college.stock.util;

import com.college.stock.entity.Category;
import org.springframework.stereotype.Component;
import java.util.regex.Pattern;

@Component
public class ItemCodeGenerator {
    private static final Pattern VALID = Pattern.compile("^[A-Z]{2,6}-\\d{3,}$");

    public String generate(Category category, Integer existingCount) {
        String prefix = buildPrefix(category.getName());
        int next = (existingCount == null ? 0 : existingCount) + 1;
        return prefix + "-" + String.format("%03d", next);
    }

    public boolean isValid(String code) {
        return code != null && VALID.matcher(code).matches();
    }

    private String buildPrefix(String name) {
        String[] words = name.split("[\\s&/\\-]+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            String clean = w.replaceAll("[^a-zA-Z0-9]", "");
            if (clean.isEmpty())
                continue;
            sb.append(clean.substring(0, Math.min(3, clean.length())).toUpperCase());
            if (sb.length() >= 4)
                break;
        }
        return sb.substring(0, Math.min(6, sb.length()));
    }
}