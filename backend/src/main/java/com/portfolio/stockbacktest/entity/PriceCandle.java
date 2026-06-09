package com.portfolio.stockbacktest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "price_candles")
@Getter @Setter @NoArgsConstructor
public class PriceCandle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;
    @Column(nullable = false)
    private LocalDate tradeDate;
    @Column(nullable = false)
    private BigDecimal openPrice;
    @Column(nullable = false)
    private BigDecimal highPrice;
    @Column(nullable = false)
    private BigDecimal lowPrice;
    @Column(nullable = false)
    private BigDecimal closePrice;
    @Column(nullable = false)
    private Long volume;
}
