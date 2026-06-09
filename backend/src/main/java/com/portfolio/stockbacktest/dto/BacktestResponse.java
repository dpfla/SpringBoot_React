package com.portfolio.stockbacktest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BacktestResponse(
        Long resultId,
        String strategyName,
        String stockSymbol,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal initialCash,
        BigDecimal finalAsset,
        BigDecimal totalReturnPercent,
        BigDecimal maxDrawdownPercent,
        Integer tradeCount
) {}
