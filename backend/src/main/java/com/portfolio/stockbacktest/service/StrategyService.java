package com.portfolio.stockbacktest.service;

import com.portfolio.stockbacktest.dto.StrategyRequest;
import com.portfolio.stockbacktest.entity.Strategy;
import com.portfolio.stockbacktest.repository.StrategyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StrategyService {
    private final StrategyRepository strategyRepository;

    @Transactional
    public Strategy create(StrategyRequest request) {
        if (request.shortWindow() >= request.longWindow()) {
            throw new IllegalArgumentException("shortWindow must be smaller than longWindow");
        }
        Strategy strategy = new Strategy();
        strategy.setName(request.name());
        strategy.setDescription(request.description());
        strategy.setShortWindow(request.shortWindow());
        strategy.setLongWindow(request.longWindow());
        strategy.setInitialCash(request.initialCash());
        return strategyRepository.save(strategy);
    }

    @Transactional(readOnly = true)
    public List<Strategy> findAll() {
        return strategyRepository.findAll();
    }
}
