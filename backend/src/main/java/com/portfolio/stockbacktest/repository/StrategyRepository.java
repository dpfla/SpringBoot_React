package com.portfolio.stockbacktest.repository;

import com.portfolio.stockbacktest.entity.Strategy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StrategyRepository extends JpaRepository<Strategy, Long> {}
