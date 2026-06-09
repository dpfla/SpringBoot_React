package com.portfolio.stockbacktest.repository;

import com.portfolio.stockbacktest.entity.BacktestResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BacktestResultRepository extends JpaRepository<BacktestResult, Long> {
    List<BacktestResult> findAllByOrderByCreatedAtDesc();
}
