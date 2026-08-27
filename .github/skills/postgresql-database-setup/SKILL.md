---
name: postgresql-database-setup
description: 'Provisionne et configure une base de données PostgreSQL via Docker Compose : création de la base, des rôles/utilisateurs, des extensions, scripts d''initialisation SQL, connexion applicative (variables d''environnement, datasource Spring Boot/Node), et scripts de backup/restore. Use when: setting up PostgreSQL, configuring a Postgres database, docker-compose postgres, psql scripts, connection string, datasource configuration, database backup or restore.'
argument-hint: 'nom de la base, ex: ecotrack_db'
---

# Configuration d'une base de données PostgreSQL

## Quand utiliser ce skill
- Ajouter/provisionner une instance PostgreSQL (locale ou projet) via Docker.
- Créer une base, un rôle applicatif dédié et des privilèges restreints.
- Générer les scripts d'initialisation SQL (schéma minimal, extensions).
- Configurer la connexion applicative (`.env`, `application.yml` Spring Boot, `DATABASE_URL`).
- Mettre en place des scripts de sauvegarde/restauration (`pg_dump` / `pg_restore`).

## Procédure

### 1. Provisionner PostgreSQL via Docker Compose
Ajouter le service au `compose.yml` du projet (voir [docker-compose snippet](./assets/docker-compose.postgres.yml)).
Adapter : nom du service, `POSTGRES_DB`, `POSTGRES_USER`, port exposé, volume de données.

Démarrer uniquement ce service :
```powershell
docker compose up -d postgres
```

### 2. Initialiser la base (rôle applicatif + privilèges)
Les scripts dans `scripts/init/` sont montés dans `/docker-entrypoint-initdb.d/` et exécutés
automatiquement au premier démarrage du conteneur (volume vide uniquement) :
- [01-create-role.sql](./scripts/init/01-create-role.sql) : crée un rôle applicatif avec mot de passe, sans droit `SUPERUSER`.
- [02-grant-privileges.sql](./scripts/init/02-grant-privileges.sql) : accorde les privilèges minimaux nécessaires sur le schéma `public`.
- [03-extensions.sql](./scripts/init/03-extensions.sql) : active les extensions courantes (`pgcrypto`, `uuid-ossp`).

Si le volume existe déjà, exécuter manuellement :
```powershell
Get-Content .\.github\skills\postgresql-database-setup\scripts\init\01-create-role.sql | docker compose exec -T postgres psql -U postgres -d postgres
```

### 3. Configurer la connexion applicative
- Variables d'environnement : copier [.env.postgres.example](./assets/.env.postgres.example) vers `.env` et renseigner les secrets (ne jamais committer `.env`).
- Spring Boot : fusionner [application-postgres.yml](./assets/application-postgres.yml) dans le profil applicatif concerné (adapter `spring.datasource.url`, driver `org.postgresql.Driver`, dialect Hibernate `PostgreSQLDialect`).
- Chaîne de connexion générique : `postgresql://<user>:<password>@<host>:<port>/<database>`.

Vérifier la dépendance Maven/Gradle du driver JDBC PostgreSQL est présente (`org.postgresql:postgresql`).

### 4. Vérifier la connexion
```powershell
docker compose exec postgres psql -U <app_user> -d <database> -c "\dt"
```

### 5. Backup / Restore
- [backup.ps1](./scripts/backup.ps1) : `pg_dump` au format custom (`-Fc`), horodaté, vers `./backups/`.
- [restore.ps1](./scripts/restore.ps1) : `pg_restore` depuis un fichier `.dump`, avec confirmation avant écrasement.

```powershell
.\.github\skills\postgresql-database-setup\scripts\backup.ps1 -Database ecotrack_db
.\.github\skills\postgresql-database-setup\scripts\restore.ps1 -Database ecotrack_db -DumpFile .\backups\ecotrack_db_2026-08-27.dump
```

## Bonnes pratiques
- Ne jamais utiliser le rôle `postgres` (superuser) pour la connexion applicative : créer un rôle dédié avec privilèges minimaux (principe du moindre privilège, cf. OWASP).
- Stocker les secrets (mots de passe, `DATABASE_URL`) dans des variables d'environnement ou un gestionnaire de secrets, jamais en clair dans le code ou committés dans `.env`.
- Toujours définir un volume Docker nommé pour la persistance des données (`postgres_data`).
- Activer SSL (`sslmode=require`) pour toute connexion vers un PostgreSQL managé en production.
- Versionner le schéma via un outil de migration (Flyway/Liquibase) plutôt que d'appliquer des `.sql` ad hoc en production ; les scripts `init/` de ce skill sont prévus pour le bootstrap local uniquement.
