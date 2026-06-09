package com.portfolio.stockbacktest.service;

import com.opencsv.CSVReader;
import com.portfolio.stockbacktest.entity.PriceCandle;
import com.portfolio.stockbacktest.entity.Stock;
import com.portfolio.stockbacktest.repository.PriceCandleRepository;
import com.portfolio.stockbacktest.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CsvPriceImportService {
    private final StockRepository stockRepository;
    private final PriceCandleRepository priceCandleRepository;

    @Transactional
    public int importCsv(String symbol, String name, String market, MultipartFile file) throws Exception {
        Stock stock = stockRepository.findBySymbol(symbol).orElseGet(() -> {
            Stock s = new Stock();
            s.setSymbol(symbol);
            s.setName(name);
            s.setMarket(market);
            return stockRepository.save(s);
        });

        int inserted = 0;
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String[] row;
            reader.readNext();
            while ((row = reader.readNext()) != null) {
                LocalDate tradeDate = LocalDate.parse(row[0]);
                if (priceCandleRepository.existsByStockAndTradeDate(stock, tradeDate)) continue;
                PriceCandle candle = new PriceCandle();
                candle.setStock(stock);
                candle.setTradeDate(tradeDate);
                candle.setOpenPrice(new BigDecimal(row[1]));
                candle.setHighPrice(new BigDecimal(row[2]));
                candle.setLowPrice(new BigDecimal(row[3]));
                candle.setClosePrice(new BigDecimal(row[4]));
                candle.setVolume(Long.parseLong(row[5]));
                priceCandleRepository.save(candle);
                inserted++;
            }
        }
        return inserted;
    }
}
