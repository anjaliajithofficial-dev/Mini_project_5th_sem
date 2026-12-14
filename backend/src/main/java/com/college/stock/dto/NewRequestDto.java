package com.college.stock.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record NewRequestDto(
        @NotBlank String purpose,
        @NotEmpty @Valid List<LineDto> lines) {
}
