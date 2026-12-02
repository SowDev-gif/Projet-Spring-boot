-- Complément reproductible : ddl-auto=update ne corrige pas toujours les contraintes existantes
-- À exécuter avec tp_api : psql -U tp_api -d tp_rest -f scripts/schema-complement.sql (après un premier démarrage)
-- Unicité de l'email garantie par PostgreSQL (couvre les écritures concurrentes)
CREATE UNIQUE INDEX IF NOT EXISTS uk_users_email_idx ON users (email);
-- Supprime l'ancienne contrainte de prix si elle existe, pour pouvoir rejouer le script
ALTER TABLE products DROP CONSTRAINT IF EXISTS ck_products_price_positive;
-- Le prix doit être strictement positif
ALTER TABLE products ADD CONSTRAINT ck_products_price_positive CHECK (price > 0);
-- Supprime l'ancienne contrainte de rôle si elle existe
ALTER TABLE users DROP CONSTRAINT IF EXISTS ck_users_role;
-- Le rôle stocké est un libellé valide
ALTER TABLE users ADD CONSTRAINT ck_users_role CHECK (role IN ('USER', 'ADMIN'));
-- Supprime l'ancienne contrainte de normalisation si elle existe
ALTER TABLE users DROP CONSTRAINT IF EXISTS ck_users_email_normalized;
-- L'email stocké est déjà normalisé (minuscules, sans espaces périphériques)
ALTER TABLE users ADD CONSTRAINT ck_users_email_normalized CHECK (email = lower(btrim(email)));
