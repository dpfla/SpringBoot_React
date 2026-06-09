package com.portfolio.stockbacktest.controller;

import com.portfolio.stockbacktest.entity.Stock;
import com.portfolio.stockbacktest.repository.StockRepository;
import com.portfolio.stockbacktest.service.CsvPriceImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {
    private final StockRepository stockRepository;
    private final CsvPriceImportService csvPriceImportService;

    @GetMapping
    public List<Stock> findStocks() {
        return stockRepository.findAll();
    }

    @PostMapping("/import")
    public Map<String, Object> importPrices(@RequestParam String symbol,
                                            @RequestParam String name,
                                            @RequestParam(defaultValue = "CSV") String market,
                                            @RequestPart MultipartFile file) throws Exception {
        int inserted = csvPriceImportService.importCsv(symbol, name, market, file);
        return Map.of("symbol", symbol, "inserted", inserted);
    }
}
