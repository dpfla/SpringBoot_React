CREATE TABLE stocks (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    market VARCHAR(30) NOT NULL
);

CREATE TABLE price_candles (
    id BIGSERIAL PRIMARY KEY,
    stock_id BIGINT NOT NULL REFERENCES stocks(id),
    trade_date DATE NOT NULL,
    open_price NUMERIC(15, 2) NOT NULL,
    high_price NUMERIC(15, 2) NOT NULL,
    low_price NUMERIC(15, 2) NOT NULL,
    close_price NUMERIC(15, 2) NOT NULL,
    volume BIGINT NOT NULL,
    CONSTRAINT uk_stock_trade_date UNIQUE(stock_id, trade_date)
);

CREATE TABLE strategies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    short_window INT NOT NULL,
    long_window INT NOT NULL,
    initial_cash NUMERIC(15, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE backtest_results (
    id BIGSERIAL PRIMARY KEY,
    strategy_id BIGINT NOT NULL REFERENCES strategies(id),
    stock_id BIGINT NOT NULL REFERENCES stocks(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    initial_cash NUMERIC(15, 2) NOT NULL,
    final_asset NUMERIC(15, 2) NOT NULL,
    total_return_percent NUMERIC(8, 2) NOT NULL,
    max_drawdown_percent NUMERIC(8, 2) NOT NULL,
    trade_count INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO stocks(symbol, name, market) VALUES ('SAMPLE', 'Sample Stock', 'CSV');
