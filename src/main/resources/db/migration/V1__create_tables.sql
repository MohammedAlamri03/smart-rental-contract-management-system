-- Smart Rental Contract Management System
-- V1: all tables of the system

CREATE TABLE landlords (
    id                  BIGSERIAL PRIMARY KEY,
    username            VARCHAR(30)  NOT NULL UNIQUE,
    email               VARCHAR(100) NOT NULL UNIQUE,
    phone               VARCHAR(20)  NOT NULL,
    password_hash       VARCHAR(100) NOT NULL,
    full_name           VARCHAR(80),
    due_soon_days       INTEGER      NOT NULL DEFAULT 7  CHECK (due_soon_days BETWEEN 1 AND 60),
    overdue_after_days  INTEGER      NOT NULL DEFAULT 0  CHECK (overdue_after_days BETWEEN 0 AND 30),
    contract_end_days   INTEGER      NOT NULL DEFAULT 30 CHECK (contract_end_days BETWEEN 7 AND 180),
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE properties (
    id           BIGSERIAL PRIMARY KEY,
    landlord_id  BIGINT       NOT NULL REFERENCES landlords (id) ON DELETE CASCADE,
    name         VARCHAR(80)  NOT NULL,
    type         VARCHAR(20)  NOT NULL CHECK (type IN ('Building', 'Apartment', 'Villa', 'House', 'Shop')),
    address      VARCHAR(120) NOT NULL,
    city         VARCHAR(60)  NOT NULL,
    description  VARCHAR(500),
    photo_file   VARCHAR(150),
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE units (
    id            BIGSERIAL PRIMARY KEY,
    property_id   BIGINT        NOT NULL REFERENCES properties (id) ON DELETE CASCADE,
    unit_number   VARCHAR(80)   NOT NULL,
    type          VARCHAR(20)   NOT NULL CHECK (type IN ('Apartment', 'Villa', 'House', 'Shop')),
    floor         VARCHAR(20),
    monthly_rent  NUMERIC(10,3) NOT NULL CHECK (monthly_rent > 0),
    UNIQUE (property_id, unit_number)
);

CREATE TABLE tenants (
    id           BIGSERIAL PRIMARY KEY,
    landlord_id  BIGINT       NOT NULL REFERENCES landlords (id) ON DELETE CASCADE,
    full_name    VARCHAR(80)  NOT NULL,
    phone        VARCHAR(20)  NOT NULL,
    email        VARCHAR(100),
    id_number    VARCHAR(30),
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (landlord_id, id_number)
);

CREATE TABLE contracts (
    id                BIGSERIAL PRIMARY KEY,
    contract_number   VARCHAR(30)   NOT NULL,
    unit_id           BIGINT        NOT NULL REFERENCES units (id),
    tenant_id         BIGINT        NOT NULL REFERENCES tenants (id),
    start_date        DATE          NOT NULL,
    end_date          DATE          NOT NULL,
    monthly_rent      NUMERIC(10,3) NOT NULL CHECK (monthly_rent > 0),
    payment_frequency VARCHAR(20)   NOT NULL CHECK (payment_frequency IN ('Monthly', 'Quarterly', 'Semi-annually', 'Annually')),
    security_deposit  NUMERIC(10,3) CHECK (security_deposit >= 0),
    notes             VARCHAR(500),
    terminated        BOOLEAN       NOT NULL DEFAULT FALSE,
    termination_date  DATE,
    renewed           BOOLEAN       NOT NULL DEFAULT FALSE,
    document_name     VARCHAR(150),
    document_file     VARCHAR(150),
    created_at        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (end_date > start_date)
);

CREATE TABLE payments (
    id           BIGSERIAL PRIMARY KEY,
    contract_id  BIGINT        NOT NULL REFERENCES contracts (id) ON DELETE CASCADE,
    due_date     DATE          NOT NULL,
    amount_due   NUMERIC(10,3) NOT NULL CHECK (amount_due > 0),
    paid_date    DATE,
    amount_paid  NUMERIC(10,3) CHECK (amount_paid > 0),
    method       VARCHAR(20)   CHECK (method IN ('Cash', 'Transfer', 'Cheque', 'Card')),
    UNIQUE (contract_id, due_date)
);

CREATE TABLE expenses (
    id            BIGSERIAL PRIMARY KEY,
    property_id   BIGINT        NOT NULL REFERENCES properties (id) ON DELETE CASCADE,
    category      VARCHAR(20)   NOT NULL CHECK (category IN ('Maintenance', 'Utilities', 'Repairs', 'Cleaning', 'Other')),
    description   VARCHAR(120),
    amount        NUMERIC(10,3) NOT NULL CHECK (amount > 0),
    expense_date  DATE          NOT NULL
);

CREATE INDEX idx_properties_landlord ON properties (landlord_id);
CREATE INDEX idx_units_property      ON units (property_id);
CREATE INDEX idx_tenants_landlord    ON tenants (landlord_id);
CREATE INDEX idx_contracts_unit      ON contracts (unit_id);
CREATE INDEX idx_contracts_tenant    ON contracts (tenant_id);
CREATE INDEX idx_payments_contract   ON payments (contract_id);
CREATE INDEX idx_payments_due_date   ON payments (due_date);
CREATE INDEX idx_expenses_property   ON expenses (property_id);
