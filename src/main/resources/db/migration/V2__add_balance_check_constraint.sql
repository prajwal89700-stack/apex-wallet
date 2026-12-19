ALTER TABLE wallets
ADD CONSTRAINT chek_wallet_balance_non_negative
CHECK (balance >= 0);