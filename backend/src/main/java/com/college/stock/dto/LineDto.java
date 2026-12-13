package com.college.stock.dto;
import java.math.BigDecimal;
public record LineDto(Integer itemId, BigDecimal quantity, String justification) {}
