# Rapport complet — Fonctionnalité "Dashboard entreprise" (EcoTrack)

**Date :** 2026-08-27
**Demande initiale :** implémenter un dashboard destiné à l'entreprise pour gérer et visualiser les différentes données (consommation énergétique, émissions carbone, actifs IT).
**Décision finale :** VALIDEE

---

## 1. Cadrage

Le dépôt EcoTrack ne contenait, avant cette tâche, qu'un backend Spring Boot avec une verticale
`Company` complète (domain / application / infrastructure / web) et des domaines `ITAsset`,
`DailyAssetConsumption`, `Employee` limités à leur modèle métier et à une interface de port, sans
implémentation. Aucun frontend n'existe dans le dépôt.

Le périmètre a donc été défini comme suit :

- Livrable : une API REST de dashboard exposant des données agrégées (énergie, carbone, répartition
  par type d'actif, tendance mensuelle) par entreprise et par période, destinée à alimenter un futur
  tableau de bord graphique (le frontend proprement dit reste hors périmètre, aucune techno frontend
  n'étant présente dans le dépôt).
- Endpoint cible : `GET /api/companies/{companyId}/dashboard?from=&to=`.
- Contraintes : respecter l'architecture hexagonale existante, ne pas modifier le schéma SQL
  (Flyway `V1__create_ecotrack_schema.sql`), ne pas toucher aux modules hors périmètre
  (`Employee`, `AssetAssignment`).

## 2. Développement (DevExpertJava25)

### Conception
- Nouveau package domain `com.ecotrack.domain.dashboard` : records `CompanyDashboard`,
  `AssetTypeBreakdown`, `MonthlyEnergyCarbon` + port `DashboardRepository`.
- Nouveau package application `com.ecotrack.application.dashboard` : `GetCompanyDashboardUseCase`
  + `DashboardService` (`@Transactional(readOnly = true)`) qui vérifie l'existence de l'entreprise
  via `CompanyRepository.findById` (ajouté à cette occasion) et valide `from <= to`.
- Nouvelle exception `CompanyNotFoundException` + handlers 404/400 ajoutés dans
  `ApiExceptionHandler` (`CompanyNotFoundException` → 404, `IllegalArgumentException` → 400).
- `DashboardRepositoryAdapter` : agrégation via deux requêtes SQL natives paramétrées
  (`EntityManager.createNativeQuery` + `setParameter`), joignant `dbo.ITAsset` et
  `dbo.DailyAssetConsumption`, groupées par `AssetType` puis par mois (`FORMAT(..., 'yyyy-MM')`).
- `DashboardController` : résolution des valeurs par défaut de `from`/`to` (12 derniers mois
  glissants si absents) + DTOs `CompanyDashboardResponse`, `AssetTypeBreakdownResponse`,
  `MonthlyTrendResponse`.

### Fichiers créés
- `backend/src/main/java/com/ecotrack/domain/dashboard/CompanyDashboard.java`
- `backend/src/main/java/com/ecotrack/domain/dashboard/AssetTypeBreakdown.java`
- `backend/src/main/java/com/ecotrack/domain/dashboard/MonthlyEnergyCarbon.java`
- `backend/src/main/java/com/ecotrack/domain/dashboard/DashboardRepository.java`
- `backend/src/main/java/com/ecotrack/application/dashboard/GetCompanyDashboardUseCase.java`
- `backend/src/main/java/com/ecotrack/application/dashboard/DashboardService.java`
- `backend/src/main/java/com/ecotrack/common/exception/CompanyNotFoundException.java`
- `backend/src/main/java/com/ecotrack/infrastructure/persistence/jpa/DashboardRepositoryAdapter.java`
- `backend/src/main/java/com/ecotrack/infrastructure/web/controller/DashboardController.java`
- `backend/src/main/java/com/ecotrack/infrastructure/web/dto/CompanyDashboardResponse.java`
- `backend/src/main/java/com/ecotrack/infrastructure/web/dto/AssetTypeBreakdownResponse.java`
- `backend/src/main/java/com/ecotrack/infrastructure/web/dto/MonthlyTrendResponse.java`

### Fichiers modifiés
- `backend/src/main/java/com/ecotrack/domain/company/CompanyRepository.java` (ajout `findById`)
- `backend/src/main/java/com/ecotrack/infrastructure/persistence/jpa/CompanyRepositoryAdapter.java`
  (implémentation `findById`)
- `backend/src/main/java/com/ecotrack/common/exception/ApiExceptionHandler.java`
  (handlers 404/400)

### Validation
`mvn -DskipTests compile` depuis `backend/` : succès, aucune erreur de compilation.

## 3. Tests (Unit-Tester)

9 tests créés, tous passants (`BUILD SUCCESS`) :

| Fichier | Tests | Résultat |
| --- | --- | --- |
| `DashboardServiceTest.java` | 5 | 0 échec |
| `DashboardControllerTest.java` | 4 | 0 échec |

Cas couverts :
- Entreprise inexistante → `CompanyNotFoundException` (pas d'appel au repository d'agrégation).
- `from > to` → `IllegalArgumentException`.
- Cas nominal : délégation correcte avec les bons paramètres, résultat inchangé.
- Période sans données : totaux à zéro, listes vides, retour tel quel.
- Valeurs par défaut de `from`/`to` (12 derniers mois glissants) au niveau du contrôleur.
- Mapping DTO correct, propagation des exceptions du use case au contrôleur.

Limite documentée : les tests contrôleur sont des tests unitaires purs (pas de `@WebMvcTest`,
absent du projet) ; les codes HTTP 404/400 réels produits par `ApiExceptionHandler` ne sont donc
pas vérifiés bout-en-bout, seule la propagation de l'exception l'est.

## 4. Refactoring (Refactoring & Clean Code Agent 2)

Revue des 13 fichiers du périmètre : code jugé globalement propre et conforme aux conventions du
projet. Seul changement appliqué : extraction d'une méthode privée commune
`executeCompanyPeriodQuery` dans `DashboardRepositoryAdapter` pour supprimer la duplication des
trois `setParameter` répétés entre les deux requêtes natives. Aucun changement de comportement,
de signature publique ni de format JSON.

Non-régression revérifiée après refactoring : 9/9 tests toujours passants.

## 5. Sécurité (Security-Review-Agent)

Rapport dédié : [security-audit-dashboard-2026-08-27.md](security-audit-dashboard-2026-08-27.md).

| # | Gravité | Constat | Statut |
| --- | --- | --- | --- |
| 1 | Élevée | IDOR / Broken Access Control — `companyId` séquentiel énumérable, aucune authentification dans tout le projet | Hérité et aggravé (multi-tenant), non corrigé dans cette tâche |
| 2 | Info | Requêtes SQL natives correctement paramétrées, aucune injection SQL | Bonne pratique confirmée |
| 3 | Faible | Gestion d'erreurs reposant sur des defaults implicites de Spring Boot (pas de config explicite `include-message`/`include-stacktrace`) | Résiduel |
| 4 | Faible | `CompanyNotFoundException` : oracle d'existence facilitant la reconnaissance avant exploitation de l'IDOR | Résiduel |
| 5 | Faible | Plage `from`/`to` non bornée, risque de DoS jugé faible grâce aux index existants | Résiduel |

Aucune faille critique ou élevée n'a été introduite spécifiquement par cette fonctionnalité :
le constat n°1 est une aggravation d'un risque architectural global déjà documenté dans
[security-audit-2026-08-27.md](security-audit-2026-08-27.md) (absence totale d'authentification
dans le projet), dont la correction nécessite une initiative transversale (Spring Security) hors
périmètre de cette tâche.

## 6. Décision finale

**VALIDEE**

Critères vérifiés :
- Critères d'acceptation fonctionnels satisfaits (totaux, répartition par type, tendance
  mensuelle, gestion 404/400, valeurs par défaut de période).
- Compilation réussie à chaque étape.
- Tests pertinents (9/9) réussis après la dernière modification (refactoring).
- Aucune faille critique ou élevée **confirmée comme introduite par cette tâche** ne reste
  ouverte ; le risque IDOR est hérité de l'absence d'authentification globale du projet.
- Fichiers modifiés et risques résiduels connus et documentés ci-dessus.

## 7. Risques résiduels et suites recommandées

1. **Prioritaire :** mettre en place une authentification/autorisation (Spring Security) au
   niveau de toute l'application, avec vérification explicite du tenant pour l'endpoint
   dashboard.
2. Ajouter un handler d'exception générique + configuration explicite
   (`server.error.include-message: never`, `include-stacktrace: never`).
3. Reclasser `CompanyNotFoundException` en 403 générique une fois l'autorisation en place.
4. Ajouter une borne maximale sur l'amplitude `from`/`to`.
5. Aucun frontend graphique n'a été livré : cette tâche fournit uniquement l'API consommable
   par un futur tableau de bord (aucune techno frontend présente dans le dépôt actuel).
