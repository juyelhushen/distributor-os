-- V1: Create business and user tables

CREATE TABLE businesses
(
    id         UUID PRIMARY KEY,
    name       VARCHAR(150)             NOT NULL,
    legal_name VARCHAR(200),
    gstin      VARCHAR(15) UNIQUE,
    email      VARCHAR(150),
    phone      VARCHAR(20),
    address    TEXT,
    status     VARCHAR(20)              NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_business_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);

CREATE TABLE users
(
    id            UUID PRIMARY KEY,
    business_id   UUID                     NOT NULL,
    full_name     VARCHAR(150)             NOT NULL,
    email         VARCHAR(150)             NOT NULL,
    password_hash VARCHAR(255)             NOT NULL,
    role          VARCHAR(30)              NOT NULL DEFAULT 'EMPLOYEE',
    status        VARCHAR(20)              NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_users_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT uq_users_business_email
        UNIQUE (business_id, email),

    CONSTRAINT chk_user_role
        CHECK (role IN ('OWNER', 'ADMIN', 'EMPLOYEE')),

    CONSTRAINT chk_user_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_users_business_id
    ON users (business_id);

CREATE INDEX idx_users_email
    ON users (email);
