-- Update university wallet addresses to match Ganache accounts
USE blockchain_db;

-- Update Tech University (TU) to use Account 0 from Ganache
UPDATE universities 
SET issuer_wallet_address = '0x58a53457fa235f94fDaBFDA17e8e022AC839c490'
WHERE short_code = 'TU';

-- Update MIT to use Account 1 from Ganache  
UPDATE universities 
SET issuer_wallet_address = '0xcb2680461c8dcFD3D9086f7bB1D01978561C1b35'
WHERE short_code = 'MIT';

-- Insert Tech University if it doesn't exist
INSERT IGNORE INTO universities (name, short_code, country, address, issuer_wallet_address, created_at) VALUES
('Tech University', 'TU', 'USA', '123 Tech Street, Tech City, TC 12345', '0x58a53457fa235f94fDaBFDA17e8e022AC839c490', NOW());

-- Verify the updates
SELECT university_id, name, short_code, issuer_wallet_address FROM universities WHERE short_code IN ('TU', 'MIT');