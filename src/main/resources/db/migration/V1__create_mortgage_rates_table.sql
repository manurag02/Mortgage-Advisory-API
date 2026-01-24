CREATE TABLE IF NOT EXISTS mortgage_rates (
    id SERIAL PRIMARY KEY,
    maturity_period INTEGER NOT NULL,
    interest_rate NUMERIC(5, 2) NOT NULL,
    last_update TIMESTAMP NOT NULL
);

