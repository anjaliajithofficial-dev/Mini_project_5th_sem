package com.college.stock.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LineDto(
        @NotNull Integer itemId,
        @NotNull @DecimalMin("0.01") BigDecimal quantity,
        String justification) {
}
