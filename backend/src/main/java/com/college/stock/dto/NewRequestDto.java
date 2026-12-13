package com.college.stock.dto;
import java.util.List;
public record NewRequestDto(String purpose, List<LineDto> items) {}
