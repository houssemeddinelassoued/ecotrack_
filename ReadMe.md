# EcoTrack

[![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-Not%20specified-lightgrey)](#license)

**EcoTrack** est une plateforme SaaS B2B de pilotage de la consommation énergétique et de l'empreinte carbone des actifs IT. Elle aide les DSI et équipes RSE à construire des indicateurs Green IT et à préparer les reportings environnementaux, notamment CSRD.

> **Statut :** MVP en développement actif. La verticale `company` est implémentée de bout en bout ; les autres sous-domaines sont en cours de construction.

## Sommaire

- [Architecture](#architecture)
- [Get Ready](#get-ready)
- [Démarrage local](#démarrage-local)
- [API et dashboard](#api-et-dashboard)
- [Base de données et migrations](#base-de-données-et-migrations)
- [Tests et qualité](#tests-et-qualité)
- [Structure du projet](#structure-du-projet)
- [Règles métier](#règles-métier)
- [Contribuer](#contribuer)
- [Licence](#licence)

## Fonctionnalités

- Gérer les entreprises clientes et leur statut de reporting CSRD.
- Suivre les actifs IT, les affectations et les mesures quotidiennes de consommation.
- Exposer les données entreprise et les indicateurs de synthèse via une API REST documentée.
- Servir une interface de tableau de bord légère avec Spring Boot.
- Migrer automatiquement le schéma avec Flyway.
- Utiliser SQL Server par défaut ou PostgreSQL pour le développement local.

## Architecture

Le backend adopte une architecture hexagonale : le métier ne dépend ni de Spring, ni de JPA, ni de la base de données, ni du protocole HTTP.

```mermaid
flowchart LR
    Client[Dashboard ou client API] --> Web[Adaptateurs web\nREST et DTO]
    Web --> Application[Application\nCas d'utilisation]
    Application --> Domain[Domaine\nModèles et ports]
    Application --> Persistence[Adaptateurs de persistance\nSpring Data JPA]
    Persistence --> Database[(SQL Server ou PostgreSQL)]
    Flyway[Flyway] --> Database
```

| Couche | Responsabilité |
| --- | --- |
| `domain/` | Modèles métier et ports de persistance, indépendants des frameworks. |
| `application/` | Cas d'utilisation, orchestration et transactions. |
| `infrastructure/persistence/` | Adaptateurs Spring Data JPA qui implémentent les ports. |
| `infrastructure/web/` | Contrôleurs REST et DTO validés. |
| `config/` et `common/` | Configuration Spring et préoccupations transverses. |

Consultez également [docs/architecture/README.md](docs/architecture/README.md).

## Get Ready

| Outil | Version requise | Utilisation |
| --- | --- | --- |
| Java | 25 | Exécution et compilation du backend. |
| Maven | 3.9+ | Build, tests et lancement local. |
| Docker Desktop | Version récente | Base SQL Server ou PostgreSQL locale. |
| Docker Compose | v2+ | Orchestration des services de base de données. |

Clonez le dépôt, puis préparez votre environnement local :

```powershell
git clone https://github.com/houssemeddinelassoued/ecotrack_.git
Set-Location ecotrack_
Copy-Item .env.example .env
```

Remplacez les mots de passe d'exemple dans `.env` avant le démarrage d'une base. Ce fichier est volontairement ignoré par Git et Copilot.

## Démarrage local

Choisissez une option de base de données. SQL Server est le profil Spring par défaut ; PostgreSQL est une alternative locale.

### Option A : SQL Server par défaut

```powershell
docker compose up -d sqlserver
docker compose ps
Set-Location backend
$env:ECOTRACK_DB_USERNAME = "sa"
$env:ECOTRACK_DB_PASSWORD = "<MSSQL_SA_PASSWORD>"
mvn spring-boot:run
```

`<MSSQL_SA_PASSWORD>` doit correspondre à `MSSQL_SA_PASSWORD` dans `.env`. Flyway crée ou met à jour le schéma au démarrage.

### Option B : PostgreSQL

Le conteneur crée au premier démarrage la base `ecotrack`, le rôle applicatif limité `ecotrack_app` et le schéma `dbo`.

```powershell
docker compose up -d postgres
docker compose ps
Set-Location backend
$env:SPRING_PROFILES_ACTIVE = "postgres"
$env:ECOTRACK_DB_USERNAME = "ecotrack_app"
$env:ECOTRACK_DB_PASSWORD = "<POSTGRES_APP_PASSWORD>"
mvn spring-boot:run
```

`<POSTGRES_APP_PASSWORD>` doit correspondre à `POSTGRES_APP_PASSWORD` dans `.env`.

### Arrêter les services

```powershell
docker compose down
```

Pour réinitialiser les bases locales, supprimez les volumes Docker. Cette commande efface définitivement les données locales :

```powershell
docker compose down -v
```

## API et dashboard

Une fois le backend démarré :

| Ressource | URL |
| --- | --- |
| Swagger UI | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| Santé | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) |
| Métriques | [http://localhost:8080/actuator/metrics](http://localhost:8080/actuator/metrics) |
| Dashboard | [http://localhost:8080/dashboard/](http://localhost:8080/dashboard/) |

### Endpoints disponibles

| Méthode | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/companies` | Crée une entreprise. |
| `GET` | `/api/companies` | Liste les entreprises. |
| `GET` | `/api/companies/{companyId}/dashboard` | Retourne le dashboard. Paramètres ISO facultatifs : `from` et `to`. |

Créer une entreprise :

```powershell
$body = @{
    name = "EcoTrack Demo"
    registrationNumber = "FR-DEMO-001"
    countryCode = "FR"
    industry = "Technology"
    csrdReportingRequired = $true
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8080/api/companies" `
    -ContentType "application/json" `
    -Body $body
```

Consulter le dashboard d'une période :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8080/api/companies/1/dashboard?from=2026-01-01&to=2026-12-31"
```

## Base de données et migrations

Flyway est la source exécutable de vérité pour le schéma :

- Migrations SQL Server : `backend/src/main/resources/db/migration/`
- Migrations PostgreSQL : `backend/src/main/resources/db/migration/postgresql/`
- Initialisation PostgreSQL : `docker/postgres/init/`

Le fichier `ecotrack_schema.sql` à la racine est un document de conception. Il contient des instructions `DROP TABLE` : ne l'exécutez pas automatiquement ni sur un environnement partagé. Maintenez-le cohérent avec les migrations Flyway si le schéma évolue.

## Tests et qualité

Depuis le dossier `backend/`, lancez la suite de tests :

```powershell
mvn test
```

Construisez l'artefact exécutable :

```powershell
mvn package
```

Les tests utilisent JUnit 5, Spring Boot Test, H2 pour les tests rapides et Testcontainers pour la couverture d'intégration SQL Server.

## Structure du projet

```text
.
|-- backend/
|   |-- src/main/java/com/ecotrack/
|   |   |-- domain/                 Modèles métier et ports
|   |   |-- application/            Cas d'utilisation
|   |   |-- infrastructure/         Adaptateurs web et persistance
|   |   |-- common/                 Préoccupations transverses
|   |   `-- config/                 Configuration Spring
|   |-- src/main/resources/
|   |   |-- db/migration/           Migrations Flyway
|   |   `-- static/dashboard/       Interface dashboard
|   `-- src/test/                   Tests automatisés
|-- docker/postgres/init/           Scripts d'initialisation PostgreSQL
|-- docs/architecture/              Documentation d'architecture
|-- compose.yml                     Services locaux
`-- ecotrack_schema.sql             Script de conception, hors migrations
```

## Règles métier

- Le type d'actif est limité à `Laptop` ou `Server`.
- L'e-mail d'un employé et le tag d'un actif sont uniques au sein d'une entreprise.
- Un actif ne peut avoir qu'une affectation ouverte.
- Les valeurs d'énergie, carbone et réseau sont positives ou nulles.
- Les taux CPU et mémoire sont compris entre `0` et `100`.
- Un actif ne possède qu'une mesure de consommation par jour.
- Les horodatages techniques utilisent UTC.

## Contribuer

1. Créez une branche ciblée depuis `main`.
2. Gardez le domaine indépendant de Spring, JPA et de la couche web.
3. Ajoutez ou adaptez des tests ciblés pour tout changement de comportement.
4. Lancez `mvn test` depuis `backend/` avant d'ouvrir une pull request.
5. Créez une migration Flyway pour chaque évolution du schéma ; ne modifiez pas une migration déjà appliquée.

## Licence

Ce dépôt ne précise actuellement aucune licence. Tous droits réservés jusqu'à l'ajout d'une licence explicite.
