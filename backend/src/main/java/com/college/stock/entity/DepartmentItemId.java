package com.college.stock.entity;

import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DepartmentItemId implements Serializable {
    private Integer departmentId; // Changed from Long to Integer
    private Integer itemId; // Changed from Long to Integer
}