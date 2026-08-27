# Rapport de sécurité — Fonctionnalité "Dashboard entreprise"

**Date :** 2026-08-27
**Périmètre :** `GET /api/companies/{companyId}/dashboard` — contrôleur, DTOs, service applicatif, adaptateur de persistance JPA (requêtes natives), gestion des erreurs.
**Méthode :** revue statique manuelle du code listé ci-dessous, croisée avec les migrations Flyway (schéma/index) et la configuration Spring (`application*.yml`, `pom.xml`). Ce rapport complète [security-audit-2026-08-27.md](security-audit-2026-08-27.md) sans le dupliquer : seuls les constats spécifiques ou affinés pour le Dashboard sont détaillés ici.

## Statut

`SUCCES` — analyse statique réalisée, aucune modification de code effectuée.

## Résumé exécutif

Le point positif majeur : les requêtes SQL natives de `DashboardRepositoryAdapter` sont correctement paramétrées (`setParameter`), **aucune injection SQL n'a été identifiée**. En revanche, l'endpoint hérite de l'absence totale d'authentification/autorisation déjà documentée dans le rapport global — mais avec une aggravation propre au Dashboard : `companyId` est une clé entière **séquentielle** (`IDENTITY(1,1)`), ce qui rend l'énumération de toutes les entreprises et l'exfiltration de leurs données de consommation énergétique/carbone triviale pour un attaquant non authentifié (IDOR direct, sans même deviner un identifiant). C'est le constat prioritaire de ce rapport.

Les autres points (validation des entrées, fuite d'information dans les erreurs, DoS par plage de dates) présentent un risque résiduel Faible à Moyen, en grande partie atténué par les index existants et les comportements par défaut de Spring Boot — mais reposent sur des defaults implicites plutôt que sur une configuration explicite, ce qui constitue une fragilité en soi.

## Constats

### 1. [Élevée] IDOR / Broken Access Control — énumération multi-tenant via clé séquentielle
- **Catégorie :** OWASP A01 Broken Access Control, CWE-639 (Authorization Bypass Through User-Controlled Key), CWE-284
- **Preuve :** [DashboardController.java](../backend/src/main/java/com/ecotrack/infrastructure/web/controller/DashboardController.java#L23-L24) — `@PathVariable Integer companyId` utilisé directement pour interroger et retourner les données, sans aucune vérification que l'appelant est autorisé pour cette entreprise. Aucune annotation `@PreAuthorize`/`@Secured`, aucun `SecurityFilterChain` dans le projet (confirmé par absence de dépendance `spring-boot-starter-security` dans [pom.xml](../backend/pom.xml)). `CompanyID` est déclaré `INT IDENTITY(1,1)` dans la migration ([V1__create_ecotrack_schema.sql L3](../backend/src/main/resources/db/migration/V1__create_ecotrack_schema.sql#L3)).
- **Statut :** hérité du constat global "Endpoints API sans authentification" du rapport [security-audit-2026-08-27.md](security-audit-2026-08-27.md), mais **aggravé** ici : ce n'est pas seulement un défaut d'auth générique, c'est une exposition directe et énumérable (1, 2, 3, …) de données métier sensibles (consommation énergétique/carbone, inventaire d'actifs) de **toutes** les entreprises clientes du SaaS — un scénario multi-tenant qui n'existait pas encore avec `CompanyController` (création/lecture de la fiche société uniquement).
- **Impact :** un client non authentifié peut itérer `companyId=1..N` et reconstituer l'intégralité des données de reporting Green IT/CSRD de tous les tenants (confidentialité, potentiellement sensible dans un contexte de conformité réglementaire).
- **Remédiation proposée :** (1) mettre en œuvre l'authentification (Spring Security / OAuth2 resource server ou JWT) comme déjà recommandé au niveau global ; (2) ajouter une vérification d'autorisation au niveau du cas d'utilisation (`DashboardService`) qui compare le `companyId` de la ressource au tenant de l'appelant authentifié, indépendamment du contrôleur, pour éviter tout contournement ; (3) envisager à terme des identifiants non séquentiels (UUID) pour les ressources exposées publiquement, en défense en profondeur (n'élimine pas le besoin d'autorisation mais réduit l'énumération triviale).
- **Vérification :** test d'intégration vérifiant qu'une requête avec un token du tenant A sur `companyId` du tenant B renvoie `403`.

### 2. [Information / Bonne pratique confirmée] Requêtes SQL natives correctement paramétrées
- **Catégorie :** OWASP A03 Injection, CWE-89 — **non applicable, contrôle en place**
- **Preuve :** [DashboardRepositoryAdapter.java](../backend/src/main/java/com/ecotrack/infrastructure/persistence/jpa/DashboardRepositoryAdapter.java#L74-L80) — `entityManager.createNativeQuery(sql).setParameter("companyId", companyId).setParameter("fromDate", ...).setParameter("toDate", ...)`. Aucune concaténation de chaînes n'est utilisée pour construire les requêtes `BREAKDOWN_QUERY` / `MONTHLY_TREND_QUERY` (constantes statiques, `companyId`/`from`/`to` uniquement injectés via `setParameter` typé `Integer`/`java.sql.Date`).
- **Impact :** aucun. Constat documenté pour mémoire (preuve de contrôle appliqué).
- **Remédiation :** aucune action requise. Maintenir cette pratique lors de l'ajout de futures requêtes natives (proscrire `String.format`/concaténation pour construire du SQL avec des entrées utilisateur).

### 3. [Faible] Fuite d'information potentielle sur exceptions non gérées explicitement
- **Catégorie :** OWASP A05 Security Misconfiguration / CWE-209 (Information Exposure Through an Error Message)
- **Preuve :** `parseAssetType` dans [DashboardRepositoryAdapter.java](../backend/src/main/java/com/ecotrack/infrastructure/persistence/jpa/DashboardRepositoryAdapter.java#L86-L91) lève une `IllegalStateException` non catchée par [ApiExceptionHandler.java](../backend/src/main/java/com/ecotrack/common/exception/ApiExceptionHandler.java) (seuls `MethodArgumentNotValidException`, `DataIntegrityViolationException`, `CompanyNotFoundException`, `IllegalArgumentException` sont gérés). De même, un `companyId` non numérique dans le path ou un `from`/`to` malformé produit une `MethodArgumentTypeMismatchException`/erreur de binding non gérée explicitement. Ces cas retombent sur le comportement par défaut de Spring Boot (`BasicErrorController`), dont les propriétés `server.error.include-message` / `include-stacktrace` **ne sont pas définies explicitement** dans [application.yml](../backend/src/main/resources/application.yml), [application-dev.yml](../backend/src/main/resources/application-dev.yml) ou [application-prod.yml](../backend/src/main/resources/application-prod.yml) — le comportement sûr (`never`) n'est donc obtenu que par défaut implicite, pas par une configuration explicite et auditable.
- **Impact :** actuellement limité (les defaults Spring Boot masquent message/stacktrace), mais fragile : toute modification future de configuration (ou changement de version de Spring Boot modifiant les defaults) pourrait réintroduire une fuite de détails internes (nom de classe, structure de données, valeurs rejetées) sans que cela soit visible dans une revue de code applicative.
- **Remédiation proposée :** (1) ajouter un `@ExceptionHandler(Exception.class)` générique dans `ApiExceptionHandler` retournant un `ProblemDetail` 500 générique (et loggant l'exception côté serveur) plutôt que de compter sur le comportement par défaut ; (2) fixer explicitement `server.error.include-message: never` et `server.error.include-stacktrace: never` dans `application.yml` ; (3) traiter le cas d'un `AssetType` inconnu en base comme une erreur serveur journalisée plutôt qu'une `IllegalStateException` remontant jusqu'au client.
- **Vérification :** requête avec `companyId=abc` ou `from=not-a-date` → réponse 400 sans nom de classe/paquet Java ni valeur brute rejetée dans le corps.

### 4. [Faible] `CompanyNotFoundException` : exposition de l'identifiant interne dans le message
- **Catégorie :** CWE-200 (Exposure of Sensitive Information)
- **Preuve :** [CompanyNotFoundException.java](../backend/src/main/java/com/ecotrack/common/exception/CompanyNotFoundException.java#L5) — `"Aucune entreprise trouvee avec l'identifiant " + companyId`, propagé tel quel dans le `ProblemDetail` par [ApiExceptionHandler.java](../backend/src/main/java/com/ecotrack/common/exception/ApiExceptionHandler.java#L34-L37).
- **Impact :** faible — l'identifiant est déjà fourni par l'appelant lui-même dans l'URL (pas de nouvelle information divulguée). Combiné au constat n°1 (absence d'auth), ce message confirme cependant sans ambiguïté à un attaquant en train d'énumérer les `companyId` lesquels existent réellement (oracle "entreprise existe / n'existe pas"), facilitant la reconnaissance avant exploitation de l'IDOR.
- **Remédiation proposée :** une fois l'authentification en place, envisager de retourner un `403` générique plutôt qu'un `404` détaillé pour les ressources hors périmètre du tenant, afin de ne pas confirmer l'existence de ressources appartenant à d'autres clients.

### 5. [Faible] Plage de dates non bornée (`from`/`to`) — risque de déni de service limité
- **Catégorie :** OWASP A04 Insecure Design / CWE-770 (Allocation of Resources Without Limits)
- **Preuve :** [DashboardController.java](../backend/src/main/java/com/ecotrack/infrastructure/web/controller/DashboardController.java#L26-L29) accepte tout `LocalDate` pour `from`/`to` sans borne min/max. [DashboardService.java](../backend/src/main/java/com/ecotrack/application/dashboard/DashboardService.java) ne vérifie que `from.isAfter(to)`, pas l'amplitude de la période.
- **Facteurs atténuants constatés :** les requêtes natives sont des agrégations (`GROUP BY AssetType` / `GROUP BY yyyy-MM`) dont la taille du résultat reste bornée (nombre de types d'actifs, nombre de mois) même sur une très large période ; des index couvrants existent sur `DailyAssetConsumption` (`IX_DailyAssetConsumption_Date_Asset`, `IX_DailyAssetConsumption_Asset_DateDesc`, migration [V1__create_ecotrack_schema.sql L122-L127](../backend/src/main/resources/db/migration/V1__create_ecotrack_schema.sql#L122-L127)) et sur `ITAsset(CompanyID, AssetType, IsActive)`, ce qui limite le coût du scan pour un volume de données MVP.
- **Impact réel estimé :** Faible à Moyen — le risque de DoS par une seule requête isolée est limité par les index, mais combiné au constat n°1 (aucune authentification, donc aucun rate-limiting par tenant/utilisateur), un acteur non authentifié pourrait envoyer un grand nombre de requêtes concurrentes avec des plages larges (ex. 50 ans) sur des `companyId` variés, amplifiant la charge cumulée sur SQL Server à mesure que le volume de données de production croît au-delà du MVP.
- **Remédiation proposée :** ajouter une validation explicite de l'amplitude maximale (ex. rejeter toute plage > 36 mois avec un `400`), et appliquer un rate-limiting / quota par appelant une fois l'authentification en place.

## Fichiers analysés

- [DashboardController.java](../backend/src/main/java/com/ecotrack/infrastructure/web/controller/DashboardController.java)
- [CompanyDashboardResponse.java](../backend/src/main/java/com/ecotrack/infrastructure/web/dto/CompanyDashboardResponse.java)
- [AssetTypeBreakdownResponse.java](../backend/src/main/java/com/ecotrack/infrastructure/web/dto/AssetTypeBreakdownResponse.java)
- [MonthlyTrendResponse.java](../backend/src/main/java/com/ecotrack/infrastructure/web/dto/MonthlyTrendResponse.java)
- [DashboardService.java](../backend/src/main/java/com/ecotrack/application/dashboard/DashboardService.java)
- [DashboardRepositoryAdapter.java](../backend/src/main/java/com/ecotrack/infrastructure/persistence/jpa/DashboardRepositoryAdapter.java)
- [ApiExceptionHandler.java](../backend/src/main/java/com/ecotrack/common/exception/ApiExceptionHandler.java)
- [CompanyNotFoundException.java](../backend/src/main/java/com/ecotrack/common/exception/CompanyNotFoundException.java)
- [pom.xml](../backend/pom.xml) (vérification absence `spring-boot-starter-security`)
- [application.yml](../backend/src/main/resources/application.yml), [application-dev.yml](../backend/src/main/resources/application-dev.yml), [application-prod.yml](../backend/src/main/resources/application-prod.yml)
- [V1__create_ecotrack_schema.sql](../backend/src/main/resources/db/migration/V1__create_ecotrack_schema.sql) (index et contraintes)
- [security-audit-2026-08-27.md](security-audit-2026-08-27.md) (contexte global, non dupliqué)

## Risques résiduels (synthèse priorisée)

1. **P1 — IDOR multi-tenant sur `/api/companies/{companyId}/dashboard`** (constat n°1) : priorité absolue, à traiter avec la mise en place globale de l'authentification déjà recommandée dans le rapport global, en y ajoutant explicitement une vérification d'autorisation par tenant au niveau du cas d'utilisation.
2. **P2 — Gestion des erreurs reposant sur des defaults implicites** (constat n°3) : ajouter un handler générique + configuration explicite pour ne pas dépendre du comportement par défaut de Spring Boot.
3. **P3 — Oracle d'existence via `CompanyNotFoundException`** (constat n°4) : à corriger une fois l'autorisation en place (403 générique plutôt que 404 détaillé hors tenant).
4. **P3 — Absence de borne sur la plage `from`/`to`** (constat n°5) : ajouter une validation de l'amplitude maximale ; risque actuel limité par les index existants, mais à surveiller si le volume de données ou le nombre de tenants augmente.
5. **Point positif à conserver** : paramétrage correct des requêtes natives (constat n°2) — à rappeler dans les guidelines de code review pour toute nouvelle requête native.

**Rappel :** cette analyse est une revue statique ciblée, pas un test d'intrusion complet. Aucune garantie de sécurité à 100 % n'est apportée ; une revue manuelle complémentaire est recommandée avant mise en production, en particulier sur l'implémentation effective de l'authentification/autorisation multi-tenant.
