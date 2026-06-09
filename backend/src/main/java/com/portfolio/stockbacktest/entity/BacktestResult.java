package com.portfolio.stockbacktest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "backtest_results")
@Getter @Setter @NoArgsConstructor
public class BacktestResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private Strategy strategy;
    @ManyToOne(fetch = FetchType.LAZY)
    private Stock stock;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal initialCash;
    private BigDecimal finalAsset;
    private BigDecimal totalReturnPercent;
    private BigDecimal maxDrawdownPercent;
    private Integer tradeCount;
    private LocalDateTime createdAt = LocalDateTime.now();
}
