-- Add TransactionRecord table for blockchain transaction logging
-- This table was previously created by JPA but now needs explicit migration (MySQL)

CREATE TABLE IF NOT EXISTS transaction_records (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_hash VARCHAR(66) NOT NULL,
    block_number BIGINT,
    block_hash VARCHAR(66),
    from_address VARCHAR(42),
    to_address VARCHAR(42),
    gas_used BIGINT,
    gas_price BIGINT,
    transaction_type VARCHAR(50),
    status VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    network_id BIGINT
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_transaction_records_hash ON transaction_records (transaction_hash);
CREATE INDEX IF NOT EXISTS idx_transaction_records_type ON transaction_records (transaction_type);
CREATE INDEX IF NOT EXISTS idx_transaction_records_status ON transaction_records (status);
CREATE INDEX IF NOT EXISTS idx_transaction_records_created_at ON transaction_records (created_at);