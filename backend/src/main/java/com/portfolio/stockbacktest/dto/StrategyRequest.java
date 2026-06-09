package com.portfolio.stockbacktest.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record StrategyRequest(
        @NotBlank String name,
        String description,
        @Min(2) Integer shortWindow,
        @Min(3) Integer longWindow,
        @DecimalMin("1000") BigDecimal initialCash
) {}
