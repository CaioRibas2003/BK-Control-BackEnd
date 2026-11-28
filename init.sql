CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    barcode VARCHAR(255) NOT NULL UNIQUE,
    price NUMERIC(6, 2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
);

ALTER TABLE products
    ADD COLUMN IF NOT EXISTS active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

ALTER TABLE products
    DROP COLUMN IF EXISTS url_imagem;

ALTER TABLE products
    DROP CONSTRAINT IF EXISTS products_barcode_numeric;

ALTER TABLE products
    ADD CONSTRAINT products_barcode_numeric CHECK (barcode ~ '^[0-9]+$');

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    first_access BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    CONSTRAINT users_cpf_numeric CHECK (cpf ~ '^[0-9]{11}$'),
    CONSTRAINT users_role_valid CHECK (role IN ('ADMINISTRADOR', 'COLABORADOR'))
);

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS first_access BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

ALTER TABLE users
    DROP CONSTRAINT IF EXISTS users_cpf_numeric,
    DROP CONSTRAINT IF EXISTS users_role_valid;

ALTER TABLE users
    ADD CONSTRAINT users_cpf_numeric CHECK (cpf ~ '^[0-9]{11}$'),
    ADD CONSTRAINT users_role_valid CHECK (role IN ('ADMINISTRADOR', 'COLABORADOR'));

DELETE FROM users
WHERE email = 'admin@bkcontrol.com';

INSERT INTO users (name, email, cpf, password, role, first_access)
VALUES (
    'Master',
    'master@bkcontrol.com',
    '12345678909',
    '$2a$10$NyfpbEieff2JbqzVuKTpheLxm3B6UTZtAm12rDjfNoUg.RhfZfDKi',
    'ADMINISTRADOR',
    FALSE
)
ON CONFLICT (email) DO NOTHING;

-- Contagens: registros compartilhados, sem exclusao ou movimentacao de estoque.
CREATE TABLE IF NOT EXISTS counts (
 id BIGSERIAL PRIMARY KEY,
 creator_id BIGINT NOT NULL REFERENCES users(id),
 created_at TIMESTAMPTZ NOT NULL,
 updated_at TIMESTAMPTZ NOT NULL,
 version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS count_items (
 id BIGSERIAL PRIMARY KEY,
 count_id BIGINT NOT NULL REFERENCES counts(id),
 product_id BIGINT NOT NULL REFERENCES products(id),
 expiration_date DATE NOT NULL,
 store_quantity INTEGER NOT NULL CHECK (store_quantity >= 0),
 cold_room_quantity INTEGER NOT NULL CHECK (cold_room_quantity >= 0)
);
CREATE INDEX IF NOT EXISTS counts_creation_idx ON counts(created_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS count_items_count_idx ON count_items(count_id);

-- Reposicoes: listas compartilhadas, sem controle ou movimentacao de estoque.
CREATE TABLE IF NOT EXISTS replenishments (
 id BIGSERIAL PRIMARY KEY,
 creator_id BIGINT NOT NULL REFERENCES users(id),
 created_at TIMESTAMPTZ NOT NULL,
 observation TEXT,
 version BIGINT NOT NULL DEFAULT 0,
 revision BIGINT NOT NULL DEFAULT 0,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 deleted_at TIMESTAMP
);
ALTER TABLE replenishments
 ADD COLUMN IF NOT EXISTS active BOOLEAN NOT NULL DEFAULT TRUE,
 ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
CREATE TABLE IF NOT EXISTS replenishment_items (
 id BIGSERIAL PRIMARY KEY,
 replenishment_id BIGINT NOT NULL REFERENCES replenishments(id),
 product_id BIGINT NOT NULL REFERENCES products(id),
 quantity DOUBLE PRECISION CHECK (quantity > 0),
 replenished BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX IF NOT EXISTS replenishments_creation_idx ON replenishments(created_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS replenishment_items_list_idx ON replenishment_items(replenishment_id);
