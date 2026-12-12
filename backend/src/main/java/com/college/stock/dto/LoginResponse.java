package com.college.stock.dto;

import com.college.stock.enums.Role;

public record LoginResponse(
        Integer id, String name, String email, Role role,
        Integer departmentId, String departmentName) {
}