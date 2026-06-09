package com.portfolio.stockbacktest.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record BacktestRequest(
        @NotNull Long strategyId,
        @NotNull Long stockId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {}
