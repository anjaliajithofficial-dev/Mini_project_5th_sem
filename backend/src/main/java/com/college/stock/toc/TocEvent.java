package com.college.stock.toc;

import java.time.Instant;
import java.util.Map;

public record TocEvent(
        long seq,
        Instant at,
        String action,
        String entityType,
        Object entityId,
        Map<String, Object> payload
) {}