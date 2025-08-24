-- Migration script to add available_balance column
-- Run this script in H2 console or your database management tool

-- Step 1: Add available_balance column
ALTER TABLE accounts ADD COLUMN available_balance DECIMAL(15,2) DEFAULT 0.00;

-- Step 2: Initialize available_balance with current balance for existing accounts
UPDATE accounts SET available_balance = balance WHERE available_balance IS NULL;

-- Step 3: Verify the changes
SELECT account_id, account_number, balance, available_balance, min_balance, status FROM accounts;

-- Step 4: Verify all accounts have available_balance set
SELECT COUNT(*) as accounts_without_available_balance FROM accounts WHERE available_balance IS NULL;
