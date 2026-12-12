package com.college.stock.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record DecisionDto(
        @NotBlank String decision,
        Map<Long, Integer> approvedQty,
        String remarks) {
}