package com.college.stock.dto;
<<<<<<< HEAD
import java.math.BigDecimal;
public record LineDto(Integer itemId, BigDecimal quantity, String justification) {}
=======

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LineDto(
        @NotNull Integer itemId,
        @NotNull @DecimalMin("0.01") BigDecimal quantity,
        String justification) {
}
>>>>>>> f1c5d877e936e3a279a1892a8838a3b48d47040c
