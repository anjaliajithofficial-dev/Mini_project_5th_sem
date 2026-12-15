package com.college.stock.dto;

import java.util.Map;

public record AllocationDto(Map<Integer, Map<Integer, Integer>> allocation) {
}