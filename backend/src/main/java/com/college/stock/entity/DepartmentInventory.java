// DepartmentInventory.java
package com.college.stock.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "department_inventory",
       uniqueConstraints = @UniqueConstraint(columnNames = {"department_id","item_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DepartmentInventory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(nullable = false)
    private Integer quantity = 0;
}