package com.portfolio.stockbacktest.service;

import com.portfolio.stockbacktest.dto.BacktestRequest;
import com.portfolio.stockbacktest.dto.BacktestResponse;
import com.portfolio.stockbacktest.entity.*;
import com.portfolio.stockbacktest.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BacktestService {
    private final StrategyRepository strategyRepository;
    private final StockRepository stockRepository;
    private final PriceCandleRepository priceCandleRepository;
    private final BacktestResultRepository backtestResultRepository;
    private final StringRedisTemplate redisTemplate;

    @Transactional
    public BacktestResponse run(BacktestRequest request) {
        Strategy strategy = strategyRepository.findById(request.strategyId())
                .orElseThrow(() -> new IllegalArgumentException("Strategy not found"));
        Stock stock = stockRepository.findById(request.stockId())
                .orElseThrow(() -> new IllegalArgumentException("Stock not found"));
        List<PriceCandle> candles = priceCandleRepository.findByStockAndTradeDateBetweenOrderByTradeDateAsc(
                stock, request.startDate(), request.endDate());
        if (candles.size() < strategy.getLongWindow()) {
            throw new IllegalArgumentException("Not enough price data for selected period");
        }

        BigDecimal cash = strategy.getInitialCash();
        BigDecimal quantity = BigDecimal.ZERO;
        BigDecimal peakAsset = cash;
        BigDecimal maxDrawdown = BigDecimal.ZERO;
        int tradeCount = 0;
        boolean holding = false;

        List<BigDecimal> closes = candles.stream().map(PriceCandle::getClosePrice).toList();
        for (int i = strategy.getLongWindow() - 1; i < candles.size(); i++) {
            BigDecimal shortMa = average(closes, i, strategy.getShortWindow());
            BigDecimal longMa = average(closes, i, strategy.getLongWindow());
            BigDecimal close = closes.get(i);

            if (!holding && shortMa.compareTo(longMa) > 0) {
                quantity = cash.divide(close, 8, RoundingMode.DOWN);
                cash = BigDecimal.ZERO;
                holding = true;
                tradeCount++;
            } else if (holding && shortMa.compareTo(longMa) < 0) {
                cash = quantity.multiply(close).setScale(2, RoundingMode.HALF_UP);
                quantity = BigDecimal.ZERO;
                holding = false;
                tradeCount++;
            }

            BigDecimal asset = cash.add(quantity.multiply(close)).setScale(2, RoundingMode.HALF_UP);
            if (asset.compareTo(peakAsset) > 0) peakAsset = asset;
            BigDecimal drawdown = peakAsset.subtract(asset).divide(peakAsset, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
            if (drawdown.compareTo(maxDrawdown) > 0) maxDrawdown = drawdown;
        }

        BigDecimal lastClose = closes.get(closes.size() - 1);
        BigDecimal finalAsset = cash.add(quantity.multiply(lastClose)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalReturn = finalAsset.subtract(strategy.getInitialCash())
                .divide(strategy.getInitialCash(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);

        BacktestResult result = new BacktestResult();
        result.setStrategy(strategy);
        result.setStock(stock);
        result.setStartDate(request.startDate());
        result.setEndDate(request.endDate());
        result.setInitialCash(strategy.getInitialCash());
        result.setFinalAsset(finalAsset);
        result.setTotalReturnPercent(totalReturn);
        result.setMaxDrawdownPercent(maxDrawdown.setScale(2, RoundingMode.HALF_UP));
        result.setTradeCount(tradeCount);
        BacktestResult saved = backtestResultRepository.save(result);
        redisTemplate.opsForValue().set("latest-backtest-result-id", String.valueOf(saved.getId()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BacktestResponse> findResults() {
        return backtestResultRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    private BigDecimal average(List<BigDecimal> values, int endIndex, int window) {
        List<BigDecimal> selected = new ArrayList<>(values.subList(endIndex - window + 1, endIndex + 1));
        return selected.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(window), 4, RoundingMode.HALF_UP);
    }

    private BacktestResponse toResponse(BacktestResult r) {
        return new BacktestResponse(r.getId(), r.getStrategy().getName(), r.getStock().getSymbol(), r.getStartDate(), r.getEndDate(),
                r.getInitialCash(), r.getFinalAsset(), r.getTotalReturnPercent(), r.getMaxDrawdownPercent(), r.getTradeCount());
    }
}
