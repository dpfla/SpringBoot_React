package com.portfolio.stockbacktest.repository;

import com.portfolio.stockbacktest.entity.PriceCandle;
import com.portfolio.stockbacktest.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PriceCandleRepository extends JpaRepository<PriceCandle, Long> {
    List<PriceCandle> findByStockAndTradeDateBetweenOrderByTradeDateAsc(Stock stock, LocalDate startDate, LocalDate endDate);
    boolean existsByStockAndTradeDate(Stock stock, LocalDate tradeDate);
}
