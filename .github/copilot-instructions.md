# EcoTrack — Copilot Instructions

EcoTrack est une plateforme SaaS B2B de suivi de la consommation énergétique et des émissions
carbone des actifs informatiques (ordinateurs portables, serveurs), utilisée pour du reporting
Green IT / CSRD.

## Stack

- Backend : Java 25, Spring Boot 3.5.7, Maven (`backend/pom.xml`).
- Persistance : Spring Data JPA + SQL Server, migrations gérées par Flyway
  (`backend/src/main/resources/db/migration/`).
- Mapping DTO ↔ domaine : MapStruct.
- Doc API : springdoc-openapi (Swagger UI sur `/swagger-ui.html`).
- Tests : JUnit 5, Spring Boot Test, Testcontainers (mssqlserver), H2 pour les tests rapides.

## Architecture

Le backend suit une architecture hexagonale sous `backend/src/main/java/com/ecotrack/`,
organisée par sous-domaine (`company`, `employee`, `asset`, `consumption`, `dashboard`) :

- `domain/<sousdomaine>` : modèles métier et ports (interfaces) de persistance, **sans**
  dépendance à Spring ou JPA.
- `application/<sousdomaine>` : cas d'utilisation, orchestration, gestion des transactions.
- `infrastructure/persistence` : adaptateurs Spring Data JPA / SQL Server implémentant les ports.
- `infrastructure/web` : contrôleurs REST et DTO validés.
- `common` : comportements techniques transverses (exceptions, etc.).
- `config` : configuration Spring centralisée.

Seule la verticale `company` est actuellement implémentée de bout en bout ; les autres
sous-domaines n'ont que domaine/ports pour l'instant. Respecter ce découpage lors de l'ajout de
nouvelles fonctionnalités : ne jamais faire dépendre `domain` de Spring/JPA/Web.

Les migrations Flyway sont la source exécutable du schéma. Le fichier `ecotrack_schema.sql` à la
racine est un document de conception (il contient des `DROP TABLE`) : ne jamais l'exécuter
automatiquement, et le maintenir en cohérence avec les migrations si le schéma évolue.

## Conventions

- Langue du code (noms de variables/classes) : anglais. Documentation et commentaires métier :
  peuvent être en français, cohérent avec l'existant.
- Respecter les contraintes d'intégrité définies dans le schéma (voir [ReadMe.md](../ReadMe.md)),
  par ex. : `AssetType` limité à `Laptop`/`Server`, unicité de l'email par entreprise, une seule
  affectation ouverte par actif, valeurs d'énergie/carbone positives ou nulles, taux CPU/mémoire
  entre 0 et 100.
- Utiliser UTC pour les horodatages techniques.
- Appliquer les principes SOLID et les bonnes pratiques de conception orientée objet.
- Favoriser l'injection de dépendances et l'utilisation d'interfaces pour faciliter les tests et la maintenabilité.


## Règles métier

- Ne jamais faire dépendre le domaine de l'infrastructure (Spring, JPA, Web).
- Respecter les contraintes d'intégrité définies dans le schéma.
- Utiliser les cas d'utilisation de l'application pour orchestrer les opérations métier.
- Favoriser les objets immuables pour les entités et les valeurs.

## Build & tests

Depuis `backend/` :

```powershell
mvn test
mvn package
```

Démarrage local : `docker compose up -d sqlserver` puis `mvn spring-boot:run` (voir
[ReadMe.md](../ReadMe.md) pour les prérequis et variables d'environnement).
