-- Update all CHECKING account types to CURRENT
UPDATE accounts SET account_type = 'CURRENT' WHERE account_type = 'CHECKING';

-- Verify the update
SELECT account_id, account_type, account_number FROM accounts WHERE account_type = 'CURRENT';
