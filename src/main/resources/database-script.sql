-- Finance tracker schema. Requires PostgreSQL 13+ (built-in gen_random_uuid()).
-- Run once on an EMPTY database, as the migration/owner role:  psql -d <db> -f database-script.sql
-- The app must connect with a non-owner role (RLS is bypassed by owners/superusers). This script creates
-- the group role finance_user with its grants; create the login user afterwards (see the end of the file).
-- Every transaction must first run: SELECT set_config('app.user_id', '<keycloak sub>', true);

-- Admin-managed lookup (the app only needs SELECT, if anything). Keep in sync with the Java ItemType enum.
CREATE TABLE item_type (
    name varchar(10) PRIMARY KEY CHECK (name = upper(name))
);
INSERT INTO item_type (name) VALUES ('EXPENSE'), ('INCOME');

CREATE TABLE category (
                          id         uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                          user_id    uuid NOT NULL,
                          item_type  varchar(10) NOT NULL REFERENCES item_type(name) ON UPDATE CASCADE,
                          name       varchar(50) NOT NULL,
                          created_at timestamptz NOT NULL DEFAULT now(),
                          deleted_at timestamptz,
                          UNIQUE (user_id, name, item_type)
);

CREATE TABLE finance_item (
                              id                   uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                              user_id              uuid NOT NULL,
                              item_type            varchar(10) NOT NULL,
                              category_id          uuid REFERENCES category(id) ON DELETE SET NULL,
                              item_value           numeric(14,2) NOT NULL,
                              currency             char(3) NOT NULL DEFAULT 'BRL',
                              due_date             date NOT NULL,
                              paid_at              timestamptz,
                              is_fixed             boolean NOT NULL DEFAULT false,
                              installment_group_id uuid,
                              installment_number   smallint NOT NULL DEFAULT 1,
                              installment_total    smallint NOT NULL DEFAULT 1,
                              custom_properties    jsonb NOT NULL DEFAULT '{}'::jsonb,
                              created_at           timestamptz NOT NULL DEFAULT now(),
                              updated_at           timestamptz NOT NULL DEFAULT now(),
                              deleted_at           timestamptz,

                              CONSTRAINT item_type_valid        CHECK (item_type IN ('EXPENSE', 'INCOME')),
                              CONSTRAINT item_value_positive    CHECK (item_value > 0),
                              CONSTRAINT installment_number_pos CHECK (installment_number > 0),
                              CONSTRAINT installment_total_pos  CHECK (installment_total > 0),
                              CONSTRAINT installment_order      CHECK (installment_number <= installment_total),
                              CONSTRAINT currency_upper         CHECK (currency = upper(currency)),
                              CONSTRAINT custom_props_is_object CHECK (jsonb_typeof(custom_properties) = 'object')
);

CREATE INDEX finance_item_user_due_idx
    ON finance_item (user_id, due_date DESC) WHERE deleted_at IS NULL;
CREATE INDEX finance_item_user_category_idx
    ON finance_item (user_id, category_id) WHERE deleted_at IS NULL;

-- Siblings of one purchase; partial so soft-deleted installments don't block re-creating the same number.
CREATE UNIQUE INDEX finance_item_installment_uq
    ON finance_item (installment_group_id, installment_number)
    WHERE installment_group_id IS NOT NULL AND deleted_at IS NULL;
CREATE INDEX finance_item_group_idx
    ON finance_item (installment_group_id) WHERE installment_group_id IS NOT NULL;

CREATE FUNCTION set_updated_at() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN NEW.updated_at = now(); RETURN NEW; END $$;

CREATE TRIGGER finance_item_set_updated_at
    BEFORE UPDATE ON finance_item
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- Always stamp created_at on insert (ignores NULL/explicit values from the app) and keep it immutable.
CREATE FUNCTION set_created_at() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        NEW.created_at = now();
    ELSE
        NEW.created_at = OLD.created_at;
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER category_set_created_at
    BEFORE INSERT OR UPDATE ON category
    FOR EACH ROW EXECUTE FUNCTION set_created_at();

CREATE TRIGGER finance_item_set_created_at
    BEFORE INSERT OR UPDATE ON finance_item
    FOR EACH ROW EXECUTE FUNCTION set_created_at();

ALTER TABLE finance_item ENABLE ROW LEVEL SECURITY;
ALTER TABLE finance_item FORCE ROW LEVEL SECURITY;
CREATE POLICY finance_item_owner ON finance_item
    USING (user_id = current_setting('app.user_id', true)::uuid)
    WITH CHECK (user_id = current_setting('app.user_id', true)::uuid);

ALTER TABLE category ENABLE ROW LEVEL SECURITY;
ALTER TABLE category FORCE ROW LEVEL SECURITY;
CREATE POLICY category_owner ON category
    USING (user_id = current_setting('app.user_id', true)::uuid)
    WITH CHECK (user_id = current_setting('app.user_id', true)::uuid);

-- Permissions -----------------------------------------------------------------
-- Roles are shared by the whole Postgres server, so only create it if missing.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'finance_user') THEN
        CREATE ROLE finance_user NOLOGIN;
    END IF;
    EXECUTE format('REVOKE ALL ON DATABASE %I FROM PUBLIC', current_database());
    EXECUTE format('GRANT CONNECT ON DATABASE %I TO finance_user', current_database());
END $$;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO finance_user;

GRANT SELECT ON item_type TO finance_user;                           -- admin-managed, read only
GRANT SELECT, INSERT, UPDATE ON category TO finance_user;            -- soft delete only
GRANT SELECT, INSERT, UPDATE, DELETE ON finance_item TO finance_user;

-- Login user: run once per server, by hand, so no password is stored in this file.
--   CREATE ROLE app_user LOGIN PASSWORD '<strong password>'
--       NOSUPERUSER NOBYPASSRLS NOCREATEDB NOCREATEROLE CONNECTION LIMIT 20;
--   GRANT finance_user TO app_user;
