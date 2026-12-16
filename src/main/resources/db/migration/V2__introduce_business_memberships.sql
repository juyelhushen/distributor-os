-- Stop before changing any data when legacy emails cannot be safely normalized.
LOCK TABLE users IN ACCESS EXCLUSIVE MODE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM users
        WHERE btrim(email, ' ') = ''
           OR btrim(email, ' ') COLLATE "C" !~ '^[!-~]+$'
    ) THEN
        RAISE EXCEPTION 'Cannot migrate identity: user emails must contain printable ASCII characters';
    END IF;
    IF EXISTS (
        SELECT 1 FROM users
        GROUP BY lower(btrim(email, ' ') COLLATE "C")
        HAVING count(*) > 1
    ) THEN
        RAISE EXCEPTION 'Cannot migrate identity: duplicate normalized user emails; resolve duplicates before retrying';
    END IF;
END $$;

CREATE TABLE business_memberships
(
    id          UUID PRIMARY KEY,
    user_id     UUID                     NOT NULL,
    business_id UUID                     NOT NULL,
    role        VARCHAR(30)              NOT NULL DEFAULT 'EMPLOYEE',
    status      VARCHAR(20)              NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_business_memberships_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_business_memberships_business FOREIGN KEY (business_id) REFERENCES businesses (id),
    CONSTRAINT uq_business_memberships_user_business UNIQUE (user_id, business_id),
    CONSTRAINT chk_business_memberships_role CHECK (role IN ('OWNER', 'ADMIN', 'EMPLOYEE')),
    CONSTRAINT chk_business_memberships_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

INSERT INTO business_memberships (id, user_id, business_id, role, status, created_at, updated_at)
SELECT gen_random_uuid(), id, business_id, role, status, created_at, updated_at FROM users;

UPDATE users SET email = lower(btrim(email, ' ') COLLATE "C");
ALTER TABLE users
    DROP CONSTRAINT uq_users_business_email,
    DROP CONSTRAINT chk_user_role,
    DROP CONSTRAINT fk_users_business,
    DROP COLUMN business_id,
    DROP COLUMN role,
    ADD CONSTRAINT uq_users_email UNIQUE (email),
    ADD CONSTRAINT chk_users_email_normalized
        CHECK (email = lower(btrim(email, ' ') COLLATE "C") AND email COLLATE "C" ~ '^[!-~]+$');

CREATE INDEX idx_business_memberships_business_id ON business_memberships (business_id);
