package com.college.stock.dto;

import java.math.BigDecimal;

public record ItemDto(
        Integer id, String itemCode, String itemName,
        Integer categoryId, BigDecimal quantity, String unit,
        BigDecimal unitPrice, BigDecimal minimumStock,
        String storageLocation, String description) {
}