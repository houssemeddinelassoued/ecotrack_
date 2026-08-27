# EcoTrack

EcoTrack est un MVP de suivi de la consommation energetique et des emissions carbone des actifs informatiques.

## Organisation

- `backend/` : API Java 25 avec Spring Boot, architecture hexagonale et Maven.
- `backend/src/main/resources/db/migration/` : migrations SQL Server gerees par Flyway.
- `ecotrack_schema.sql` : script SQL de conception initial.
- `ecotrack_model_viewer.html` : visualisation du modele relationnel.
- `docs/architecture/` : decisions et principes d'architecture.

## Demarrage local

Prerequis : Java 25, Maven 3.9+, Docker et Docker Compose.

1. Copier `.env.example` vers `.env` et changer le mot de passe.
2. Creer une base vide nommee `ecotrack` dans SQL Server.
3. Demarrer SQL Server avec `docker compose up -d sqlserver`.
4. Definir `ECOTRACK_DB_PASSWORD` dans le terminal.
5. Lancer `mvn spring-boot:run` depuis `backend/`.

L'API est exposee sur `http://localhost:8080`. Swagger UI est disponible sur
`http://localhost:8080/swagger-ui.html` et la sante sur `http://localhost:8080/actuator/health`.

## PostgreSQL local

PostgreSQL peut etre utilise comme alternative locale a SQL Server. Copier
`.env.example` vers `.env`, remplacer les mots de passe d'exemple, puis lancer :

```powershell
docker compose up -d postgres
```

Le conteneur cree la base `ecotrack`, le role applicatif limite `ecotrack_app` et le
schema `dbo` lors de sa premiere initialisation. Le volume `ecotrack-postgres` doit
etre vide pour rejouer ce bootstrap. Demarrer ensuite le backend depuis `backend/` :

```powershell
$env:SPRING_PROFILES_ACTIVE = "postgres"
$env:ECOTRACK_DB_USERNAME = "ecotrack_app"
$env:ECOTRACK_DB_PASSWORD = "<POSTGRES_APP_PASSWORD>"
mvn spring-boot:run
```

Le profil `postgres` execute les migrations dans `db/migration/postgresql`. Les
migrations SQL Server restent utilisees par defaut.

## Verification

Depuis `backend/` :

```powershell
mvn test
mvn package
```# EcoTrack

EcoTrack est une plateforme SaaS B2B dédiée au pilotage de l'empreinte carbone des infrastructures informatiques. Elle aide les DSI et les directions RSE à mesurer, analyser et réduire l'impact environnemental des équipements numériques dans une démarche de Green IT.

## Contexte métier

Les entreprises doivent répondre à des exigences croissantes en matière de reporting environnemental, notamment dans le cadre de la directive européenne CSRD. EcoTrack centralise les données nécessaires au suivi de la consommation énergétique et des émissions carbone des actifs IT afin de transformer ces données en indicateurs décisionnels et en pistes d'optimisation.

Le modèle actuel couvre les équipements suivants :

- ordinateurs portables ;
- serveurs physiques ou virtuels ;
- affectations des équipements aux collaborateurs ;
- consommation énergétique et carbone mesurée au niveau quotidien ;
- métriques d'utilisation CPU, mémoire et réseau.

## Fonctionnalités couvertes par le schéma actuel

- gérer plusieurs entreprises clientes dans une même base ;
- identifier les entreprises soumises à la CSRD ;
- gérer les collaborateurs et leurs départements ;
- inventorier les actifs IT et leur cycle de vie ;
- suivre l'historique d'affectation d'un actif à un collaborateur ;
- enregistrer une mesure de consommation par actif et par jour ;
- alimenter des tableaux de bord par entreprise, type d'actif et période ;
- conserver la source et la date d'enregistrement des mesures.

## Modèle de données

La base relationnelle est composée de cinq tables SQL Server.

| Table | Responsabilité |
| --- | --- |
| `Company` | Entreprises clientes, pays, secteur et statut CSRD |
| `Employee` | Collaborateurs rattachés à une entreprise |
| `ITAsset` | Inventaire des ordinateurs portables et serveurs |
| `AssetAssignment` | Historique des affectations entre actifs et collaborateurs |
| `DailyAssetConsumption` | Mesures quotidiennes d'énergie, de carbone, d'utilisation et de réseau |

### Relations principales

```text
Company 1 ──── N Employee
Company 1 ──── N ITAsset
ITAsset 1 ──── N AssetAssignment N ──── 0..1 Employee
ITAsset 1 ──── N DailyAssetConsumption
```

- Une entreprise possède plusieurs employés et plusieurs actifs.
- Un actif peut avoir plusieurs affectations successives.
- Une affectation peut être associée à un employé ou rester sans employé, par exemple pour un serveur.
- Un actif peut disposer d'une mesure de consommation pour chaque date.

## Indicateurs disponibles

Les données enregistrées permettent notamment de calculer :

- l'énergie consommée en kWh ;
- les émissions en kgCO2e ;
- les émissions moyennes par actif, employé ou entreprise ;
- la répartition de l'empreinte entre ordinateurs portables et serveurs ;
- l'évolution de la consommation au fil du temps ;
- le taux moyen d'utilisation CPU et mémoire ;
- les volumes de données entrantes et sortantes sur le réseau ;
- les actifs peu utilisés pouvant faire l'objet d'une optimisation ou d'un renouvellement.

## Contraintes métier importantes

Le schéma applique plusieurs règles d'intégrité :

- le code pays doit comporter deux lettres majuscules ;
- l'adresse e-mail d'un employé est unique au sein de son entreprise ;
- le tag d'un actif est unique au sein de son entreprise ;
- le type d'actif est limité à `Laptop` ou `Server` ;
- la mémoire et le stockage ne peuvent pas être négatifs ;
- une date de désaffectation ne peut pas précéder la date de mise en service ;
- les périodes d'affectation doivent être cohérentes ;
- un actif ne peut avoir qu'une affectation ouverte (`AssignedToDate IS NULL`) ;
- l'énergie, le carbone et les volumes réseau doivent être positifs ou nuls ;
- les taux d'utilisation CPU et mémoire sont compris entre 0 et 100 ;
- un actif ne peut avoir qu'une seule mesure quotidienne pour une date donnée.

## Prérequis

- Microsoft SQL Server compatible avec `DATETIME2`, les index filtrés et `SYSUTCDATETIME()` ;
- un outil d'exécution SQL, par exemple SQL Server Management Studio ou Azure Data Studio ;
- une base de données cible créée au préalable.

## Installation du schéma

1. Créer ou sélectionner la base de données cible.
2. Ouvrir `ecotrack_schema.sql` dans l'outil SQL Server.
3. Ajouter au besoin la commande suivante au début du script :

```sql
USE NomDeLaBaseEcoTrack;
GO
```

4. Exécuter le script.
5. Vérifier la présence des tables et des index dans le schéma `dbo`.

> **Attention :** le script supprime les tables EcoTrack existantes avant de les recréer. Il est adapté à l'initialisation ou à la réinitialisation d'un environnement de développement, mais doit être utilisé avec précaution en production.

## Exemple de requête de synthèse

La requête suivante calcule la consommation énergétique et les émissions par type d'actif et par mois pour une entreprise donnée :

```sql
DECLARE @CompanyID INT = 1;

SELECT
    a.AssetType,
    DATEFROMPARTS(YEAR(c.ConsumptionDate), MONTH(c.ConsumptionDate), 1) AS ConsumptionMonth,
    SUM(c.EnergyKwh) AS TotalEnergyKwh,
    SUM(c.CarbonKgCo2e) AS TotalCarbonKgCo2e
FROM dbo.DailyAssetConsumption AS c
INNER JOIN dbo.ITAsset AS a
    ON a.AssetID = c.AssetID
WHERE a.CompanyID = @CompanyID
GROUP BY
    a.AssetType,
    DATEFROMPARTS(YEAR(c.ConsumptionDate), MONTH(c.ConsumptionDate), 1)
ORDER BY
    ConsumptionMonth,
    a.AssetType;
```

## Alimentation des données

Les mesures de `DailyAssetConsumption` peuvent provenir de systèmes de supervision, d'outils de gestion de parc, de compteurs cloud ou d'estimations documentées. Le champ `DataSource` doit permettre de tracer l'origine de chaque mesure.

Pour garantir la qualité des indicateurs :

- utiliser UTC pour les horodatages techniques ;
- conserver une granularité journalière cohérente ;
- renseigner systématiquement `EnergyKwh`, `CarbonKgCo2e` et `DataSource` lorsque la source est connue ;
- documenter la méthode de calcul du facteur d'émission utilisé pour produire `CarbonKgCo2e` ;
- éviter de remplacer une mesure existante sans conserver une trace du traitement effectué.

## Évolutions envisagées

Le modèle pourra être enrichi avec :

- les équipements réseau et les centres de données ;
- les fournisseurs cloud et les régions d'hébergement ;
- les facteurs d'émission versionnés par pays ou fournisseur d'énergie ;
- des objectifs de réduction et des plans d'action ;
- des alertes de surconsommation ;
- des rôles, utilisateurs et organisations pour l'accès SaaS ;
- des exports et rapports compatibles avec les besoins CSRD ;
- une table d'audit pour historiser les corrections et importations.

## Structure du projet

```text
ecotrack_schema.sql   Script de création du modèle relationnel SQL Server
ReadMe.md             Documentation du projet et du schéma
```

## Statut

Le dépôt contient actuellement le schéma relationnel du MVP EcoTrack. Les services applicatifs, les interfaces de tableaux de bord, les pipelines d'import et l'authentification restent à construire autour de cette base de données.
