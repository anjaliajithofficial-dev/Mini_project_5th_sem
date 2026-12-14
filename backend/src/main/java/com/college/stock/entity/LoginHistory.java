// src/main/java/com/college/stock/entity/LoginHistory.java
package com.college.stock.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "login_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginHistory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    private String ip;

    @Column(nullable = false)
    private boolean success;

    private String message;

    @Builder.Default
    private Instant createdAt = Instant.now();
}