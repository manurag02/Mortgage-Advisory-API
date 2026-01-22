-- V2__Create_mortgage_applications_table.sql
-- Create table for storing mortgage applications

CREATE TABLE mortgage_applications (
    id BIGSERIAL PRIMARY KEY,
    application_id VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    income DECIMAL(15,2) NOT NULL,
    loan_amount DECIMAL(15,2) NOT NULL,
    home_value DECIMAL(15,2) NOT NULL,
    is_feasible BOOLEAN NOT NULL,
    monthly_costs DECIMAL(15,2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_mortgage_applications_application_id ON mortgage_applications (application_id);
CREATE INDEX idx_mortgage_applications_email ON mortgage_applications (email);
CREATE INDEX idx_mortgage_applications_created_at ON mortgage_applications (created_at);
CREATE INDEX idx_mortgage_applications_email_created ON mortgage_applications (email, created_at);

-- Add comments
COMMENT ON TABLE mortgage_applications IS 'Table storing mortgage eligibility assessments';
COMMENT ON COLUMN mortgage_applications.application_id IS 'Unique identifier for the mortgage application';
COMMENT ON COLUMN mortgage_applications.email IS 'Applicant email address';
COMMENT ON COLUMN mortgage_applications.income IS 'Applicant annual income amount';
COMMENT ON COLUMN mortgage_applications.loan_amount IS 'Requested loan amount';
COMMENT ON COLUMN mortgage_applications.home_value IS 'Estimated home/property value';
COMMENT ON COLUMN mortgage_applications.is_feasible IS 'Whether the mortgage is feasible for the applicant';
COMMENT ON COLUMN mortgage_applications.monthly_costs IS 'Calculated monthly mortgage payment';
