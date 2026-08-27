-- Exécuté automatiquement au premier démarrage du conteneur (docker-entrypoint-initdb.d).
-- Adapter le nom du rôle et le mot de passe avant le premier `docker compose up` (volume vide).
-- Ne pas committer de mot de passe réel : ce fichier reste un gabarit versionné,
-- à copier/adapter localement ou à injecter via un script de déploiement.
DO
$$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'ecotrack_app') THEN
        CREATE ROLE ecotrack_app WITH LOGIN PASSWORD 'change-me-app-password';
    END IF;
END
$$;
