-- V1__Create_mortgage_rates_table.sql
-- Create table for storing mortgage interest rates

CREATE TABLE mortgage_rates (
    id BIGSERIAL PRIMARY KEY,
    lender_name VARCHAR(100) NOT NULL,
    maturity_period INTEGER NOT NULL,
    interest_rate DECIMAL(5,4) NOT NULL,
    annual_percentage_rate DECIMAL(5,4) NOT NULL,
    min_credit_score INTEGER NOT NULL,
    last_update TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_mortgage_rates_maturity ON mortgage_rates (maturity_period);
CREATE INDEX idx_mortgage_rates_credit_score ON mortgage_rates (min_credit_score);
CREATE INDEX idx_mortgage_rates_interest_rate ON mortgage_rates (interest_rate);

-- Add comments
COMMENT ON TABLE mortgage_rates IS 'Table storing current mortgage interest rates by lender';
COMMENT ON COLUMN mortgage_rates.lender_name IS 'Name of the lending institution';
COMMENT ON COLUMN mortgage_rates.maturity_period IS 'Loan maturity period in years';
COMMENT ON COLUMN mortgage_rates.interest_rate IS 'Annual interest rate as percentage (e.g., 3.5000 for 3.5%)';
COMMENT ON COLUMN mortgage_rates.annual_percentage_rate IS 'Annual percentage rate including fees';
COMMENT ON COLUMN mortgage_rates.min_credit_score IS 'Minimum credit score required for this rate';
COMMENT ON COLUMN mortgage_rates.last_update IS 'Timestamp when the rate was last updated';
