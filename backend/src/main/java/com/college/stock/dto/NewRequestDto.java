package com.college.stock.dto;
<<<<<<< HEAD
import java.util.List;
public record NewRequestDto(String purpose, List<LineDto> items) {}
=======

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record NewRequestDto(
        @NotBlank String purpose,
        @NotEmpty @Valid List<LineDto> lines) {
}
>>>>>>> f1c5d877e936e3a279a1892a8838a3b48d47040c
