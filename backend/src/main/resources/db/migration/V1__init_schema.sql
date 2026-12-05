CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    monthly_budget_limit NUMERIC(14, 2) NOT NULL DEFAULT 50000.00,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE linked_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    aa_provider VARCHAR(32) NOT NULL,
    consent_handle VARCHAR(160) NOT NULL UNIQUE,
    consent_status VARCHAR(24) NOT NULL,
    bank_name VARCHAR(120) NOT NULL,
    masked_account_number VARCHAR(32) NOT NULL,
    upi_vpa VARCHAR(160),
    last_synced_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_linked_accounts_user_id ON linked_accounts(user_id);

CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    linked_account_id UUID REFERENCES linked_accounts(id) ON DELETE SET NULL,
    amount NUMERIC(14, 2) NOT NULL,
    type VARCHAR(16) NOT NULL,
    payment_mode VARCHAR(24) NOT NULL,
    category VARCHAR(32) NOT NULL,
    merchant_name VARCHAR(160) NOT NULL,
    upi_vpa VARCHAR(160),
    utr_number VARCHAR(64),
    account_mask VARCHAR(32),
    raw_narration TEXT NOT NULL,
    sync_source VARCHAR(32) NOT NULL,
    transaction_time TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_user_time ON transactions(user_id, transaction_time DESC);
CREATE INDEX idx_transactions_user_category ON transactions(user_id, category);
CREATE UNIQUE INDEX uq_transactions_user_utr ON transactions(user_id, utr_number) WHERE utr_number IS NOT NULL;

CREATE TABLE category_budgets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category VARCHAR(32) NOT NULL,
    budget_month VARCHAR(7) NOT NULL,
    monthly_limit NUMERIC(14, 2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_category_budgets_user_cat_month UNIQUE (user_id, category, budget_month)
);

CREATE INDEX idx_category_budgets_user_month ON category_budgets(user_id, budget_month);
