package com.portfolio.stockbacktest.controller;

import com.portfolio.stockbacktest.dto.BacktestRequest;
import com.portfolio.stockbacktest.dto.BacktestResponse;
import com.portfolio.stockbacktest.service.BacktestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/backtests")
@RequiredArgsConstructor
public class BacktestController {
    private final BacktestService backtestService;

    @GetMapping
    public List<BacktestResponse> findResults() {
        return backtestService.findResults();
    }

    @PostMapping("/run")
    public BacktestResponse run(@Valid @RequestBody BacktestRequest request) {
        return backtestService.run(request);
    }
}
