package com.college.stock.dto;

import java.util.Map;

public record DecisionDto(
                String decision,
                Map<Integer, Integer> approvedQty,
                String remarks) {
}