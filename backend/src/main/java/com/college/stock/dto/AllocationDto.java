package com.college.stock.dto;
import java.util.List;
public record AllocationDto(List<AllocationLine> allocations, String remarks) {
 public record AllocationLine(Integer requestItemId, Integer departmentId, Integer quantity) {}
}
