package com.portfolio.stockbacktest.controller;

import com.portfolio.stockbacktest.dto.StrategyRequest;
import com.portfolio.stockbacktest.entity.Strategy;
import com.portfolio.stockbacktest.service.StrategyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/strategies")
@RequiredArgsConstructor
public class StrategyController {
    private final StrategyService strategyService;

    @GetMapping
    public List<Strategy> findStrategies() {
        return strategyService.findAll();
    }

    @PostMapping
    public Strategy create(@Valid @RequestBody StrategyRequest request) {
        return strategyService.create(request);
    }
}
