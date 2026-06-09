package com.portfolio.stockbacktest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "strategies")
@Getter @Setter @NoArgsConstructor
public class Strategy {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    private String description;
    @Column(nullable = false)
    private Integer shortWindow;
    @Column(nullable = false)
    private Integer longWindow;
    @Column(nullable = false)
    private BigDecimal initialCash;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
