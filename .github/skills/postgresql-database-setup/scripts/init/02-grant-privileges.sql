-- Accorde les privilèges minimaux nécessaires au rôle applicatif sur le schéma public.
-- Adapter le nom de base/rôle si modifiés dans 01-create-role.sql.
GRANT CONNECT ON DATABASE ecotrack_db TO ecotrack_app;

GRANT USAGE ON SCHEMA public TO ecotrack_app;
GRANT CREATE ON SCHEMA public TO ecotrack_app; -- requis si Flyway/Liquibase gère les migrations via ce rôle

-- Applique les mêmes privilèges aux tables/séquences créées ultérieurement.
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO ecotrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT USAGE, SELECT ON SEQUENCES TO ecotrack_app;

-- Privilèges sur les objets déjà existants (no-op sur une base vide).
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO ecotrack_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO ecotrack_app;
