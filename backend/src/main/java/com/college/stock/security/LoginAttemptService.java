package com.college.stock.security;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    private static final int MAX = 5;
    private final ConcurrentHashMap<String, Integer> cache = new ConcurrentHashMap<>();

    public void success(String key) {
        cache.remove(key);
    }

    public void fail(String key) {
        cache.merge(key, 1, Integer::sum);
    }

    public boolean blocked(String key) {
        return cache.getOrDefault(key, 0) >= MAX;
    }
}