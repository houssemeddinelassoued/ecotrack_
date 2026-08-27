# Rapport d'audit de securite - EcoTrack

**Date :** 2026-08-27  
**Perimetre :** backend Spring Boot, configuration, Compose, manifest Maven et dependances d'execution resolues.  
**Methode :** revue statique des sources et configurations, recherche de patterns sensibles et scan OWASP Dependency-Check 12.1.3 (donnees NVD verifiees le 2026-08-27).

## Resume executif

L'API exposee fournit actuellement la creation et la lecture de societes sous `/api/companies`. Aucun mecanisme d'authentification ou d'autorisation n'a ete trouve : les deux operations sont accessibles sans identite si l'application est joignable par un client non fiable. Le controle d'acces est donc le risque applicatif prioritaire.

Le scan des dependances a detecte des CVE sur dix artefacts d'execution, notamment Spring Framework/Boot, Jackson, Tomcat, Log4j, Apache Commons Lang et Swagger UI. Elles doivent etre traitees en mettant a jour le parent Spring Boot et `springdoc-openapi` apres qualification en environnement de recette. Les correspondances de scanner doivent etre revalidees avec les avis editeur avant priorisation definitive, car l'exploitabilite depend des fonctionnalites actives.

**Totaux :** 0 critique, 2 eleves, 2 moyens, 1 faible, 1 information.  
**Actions immediates :**

1. Imposer l'authentification et des autorisations explicites sur les endpoints API et les surfaces de gestion.
2. Mettre a jour les dependances vulnerables identifiees par OWASP Dependency-Check et rejouer les tests/regression scans.
3. Retirer `trustServerCertificate=true` de la connexion SQL Server en production et fournir la chaine de confiance appropriee.

## Constats

### [High] Endpoints API sans authentification ni autorisation
- **Priorite :** `P1`
- **Categorie :** OWASP A01:2025 Broken Access Control, CWE-306 (Missing Authentication for Critical Function)
- **Statut :** Confirme
- **Emplacement :** [CompanyController.java](../backend/src/main/java/com/ecotrack/infrastructure/web/controller/CompanyController.java#L19), endpoint `POST /api/companies` [ligne 31](../backend/src/main/java/com/ecotrack/infrastructure/web/controller/CompanyController.java#L31) et endpoint `GET /api/companies` [ligne 42](../backend/src/main/java/com/ecotrack/infrastructure/web/controller/CompanyController.java#L42). Le manifeste ne declare pas Spring Security : [pom.xml](../backend/pom.xml#L26).
- **Preuve :** le controleur expose les routes sans annotation de securite. Aucune `SecurityFilterChain`, dependance `spring-boot-starter-security` ou annotation `@PreAuthorize` n'a ete detectee dans le perimetre source.
- **Impact :** tout client ayant acces au service peut creer des societes et lire l'inventaire complet des societes. Cette faiblesse deviendra plus grave lorsque les autres ressources du domaine seront exposees.
- **Prerequis d'attaque :** connectivite HTTP vers le service ; aucune credentielle n'est requise.
- **Mitigation :** ajouter Spring Security, desactiver l'acces anonyme par defaut et definir une `SecurityFilterChain` qui impose l'authentification sur `/api/**`. Appliquer ensuite les autorisations minimales par operation, par exemple un droit d'ecriture pour `POST` et un droit de lecture pour `GET`. Proteger egalement Swagger UI et les endpoints Actuator non destines au public.
- **Verification :** tests d'integration : requetes anonymes vers les deux routes recusent `401` ou `403`, un principal lecture ne peut pas creer, et un principal ecriture ne peut agir que dans son perimetre de tenant/organisation.

### [High] Dependances runtime avec CVE signalees
- **Priorite :** `P1`
- **Categorie :** OWASP A06:2025 Vulnerable and Outdated Components, CWE-1104
- **Statut :** Probable
- **Emplacement :** [pom.xml](../backend/pom.xml#L7) fixe le parent `spring-boot-starter-parent` a `3.5.7`; `springdoc-openapi-starter-webmvc-ui` est fixe a `2.8.14` [ligne 61](../backend/pom.xml#L61).
- **Preuve :** OWASP Dependency-Check 12.1.3 a produit `backend/target/dependency-check-report.json` le 2026-08-27 et signale des CVE sur dix artefacts resolus : `commons-lang3-3.17.0` (CVE-2025-48924), `jackson-databind-2.19.2` (dont CVE-2026-54512 et CVE-2026-54513), `log4j-api-2.24.3`, `spring-core-6.2.12`, `spring-web-6.2.12`, `tomcat-embed-core-10.1.48`, les starters Spring Boot associes et les bundles Swagger UI 5.30.1.
- **Impact :** selon la CVE et les fonctions actives, un attaquant peut exploiter un composant serveur ou une dependance d'interface pour affecter confidentialite, integrite ou disponibilite.
- **Prerequis d'attaque :** variables selon la CVE ; exposition du composant concerne et chemin vulnerable actif.
- **Mitigation :** mettre a jour vers la derniere version corrigee du parent Spring Boot compatible avec le projet, puis vers une version corrigee de `springdoc-openapi`. Utiliser `mvn versions:display-dependency-updates`, consulter les avis Spring, Apache, FasterXML et springdoc pour chaque CVE, et appliquer les upgrades regroupes par BOM plutot que de surcharger des transitives isolees.
- **Verification :** executer a nouveau `mvn org.owasp:dependency-check-maven:12.1.3:check -Dformat=JSON -DfailBuildOnCVSS=11`, examiner les CVE restantes et lancer les tests Maven.

### [Medium] Verification TLS SQL Server contournee
- **Priorite :** `P2`
- **Categorie :** OWASP A02:2025 Security Misconfiguration, CWE-295 (Improper Certificate Validation)
- **Statut :** Confirme
- **Emplacement :** [application.yml](../backend/src/main/resources/application.yml#L5)
- **Preuve :** la chaine JDBC active le chiffrement mais configure `trustServerCertificate=true`, ce qui accepte un certificat serveur non verifie.
- **Impact :** sur un reseau compromis ou mal segmente, un attaquant capable de se placer entre l'application et SQL Server pourrait intercepter ou rediriger la connexion TLS.
- **Prerequis d'attaque :** acces au chemin reseau entre l'application et la base de donnees, ou controle/detournement DNS ou routage.
- **Mitigation :** en production, utiliser `encrypt=true;trustServerCertificate=false` et configurer SQL Server avec un certificat dont la chaine est approuvee par le runtime Java. Conserver une exception documentee et limitee au profil local de developpement si necessaire.
- **Verification :** demarrer l'application avec le profil production et un certificat SQL Server valide ; verifier que la connexion echoue pour un certificat auto-signe/non approuve et reussit pour le certificat attendu.

### [Medium] Port SQL Server publie sur toutes les interfaces Docker
- **Priorite :** `P2`
- **Categorie :** OWASP A05:2025 Security Misconfiguration, CWE-668 (Exposure of Resource to Wrong Sphere)
- **Statut :** Confirme
- **Emplacement :** [compose.yml](../compose.yml#L8)
- **Preuve :** le mapping `1433:1433` publie SQL Server sur toutes les interfaces de l'hote par defaut.
- **Impact :** tout client pouvant atteindre l'hote peut tenter une authentification SQL Server, augmentant l'exposition aux attaques de mot de passe et aux vulnerabilites serveur.
- **Prerequis d'attaque :** connectivite reseau vers l'hote Docker sur le port 1433.
- **Mitigation :** supprimer `ports` lorsque seule la communication inter-conteneurs est requise. Pour le developpement local, publier exclusivement sur `127.0.0.1:1433:1433`; pour un environnement partage, appliquer pare-feu, reseau prive et identifiants non administrateur.
- **Verification :** verifier que le port ne repond plus depuis un poste distant et que l'application conserve son acces a SQL Server via le reseau Compose.

### [Low] Journalisation SQL et DEBUG activees dans le profil de developpement
- **Priorite :** `P3`
- **Categorie :** OWASP A09:2025 Security Logging and Alerting Failures, CWE-532 (Insertion of Sensitive Information into Log File)
- **Statut :** Confirme
- **Emplacement :** [application-dev.yml](../backend/src/main/resources/application-dev.yml#L3)
- **Preuve :** `spring.jpa.show-sql: true` et le logger `com.ecotrack: DEBUG` sont actifs. Les valeurs liees ne sont pas necessairement affichees par cette seule configuration, mais les requetes, structures et potentiellement des donnees applicatives peuvent etre ecrites dans les journaux selon les bibliotheques ajoutees ensuite.
- **Impact :** exposition de metadonnees ou de donnees sensibles aux personnes ayant acces aux logs de developpement.
- **Prerequis d'attaque :** acces aux journaux de developpement ou promotion accidentelle du profil developpement.
- **Mitigation :** reserver ce profil a la machine locale, ne jamais le deployer, configurer une retention courte et ajouter une verification CI qui refuse un profil production avec `show-sql` ou niveaux DEBUG. Redacter les champs sensibles dans les logs applicatifs.
- **Verification :** test de configuration/CI garantissant que le package de production n'active ni SQL logging ni DEBUG applicatif.

### [Info] Protections existantes contre injection SQL et fuite de secrets
- **Priorite :** `P3`
- **Categorie :** OWASP A03:2025 Injection / A02:2025 Security Misconfiguration
- **Statut :** Confirme dans le perimetre revu
- **Emplacement :** la creation valide la requete dans [CompanyController.java](../backend/src/main/java/com/ecotrack/infrastructure/web/controller/CompanyController.java#L33), les contraintes de format sont definies dans [CreateCompanyRequest.java](../backend/src/main/java/com/ecotrack/infrastructure/web/dto/CreateCompanyRequest.java#L7), et la persistence passe par Spring Data JPA [SpringDataCompanyRepository.java](../backend/src/main/java/com/ecotrack/infrastructure/persistence/jpa/repository/SpringDataCompanyRepository.java#L6).
- **Preuve :** aucun `JdbcTemplate`, SQL natif, construction de requete SQL par concatenation, appel de commande systeme ou secret applicatif en clair n'a ete detecte. Les mots de passe de base sont injectes depuis `ECOTRACK_DB_PASSWORD` [application.yml](../backend/src/main/resources/application.yml#L7) et `.env` est ignore par Git.
- **Impact :** aucun probleme exploitable confirme sur ces controles dans le flux analyse.
- **Prerequis d'attaque :** sans objet.
- **Mitigation :** conserver les requetes parametrees/JPA, interdire les requetes natives concatenees par convention et scanner les secrets en pre-commit/CI. Utiliser un gestionnaire de secrets pour les environnements partages.
- **Verification :** ajouter un scan de secrets (par exemple Gitleaks) et Dependency-Check a la CI ; reviser toute future requete native ou integration externe.

## Plan de remediation priorise

| Priorite | Action | Responsable suggere | Cible |
|---|---|---|---|
| P1 | Ajouter authentification et autorisations par endpoint, y compris surfaces Swagger/Actuator | Backend/AppSec | Avant toute exposition hors local |
| P1 | Mettre a jour le BOM Spring Boot et springdoc, puis reexecuter le scan CVE | Backend/DevSecOps | Prochain sprint |
| P2 | Activer la validation de certificat SQL Server en production | Platform/Backend | Prochain deploiement production |
| P2 | Restreindre l'exposition Docker de SQL Server | Platform | Avant environnement partage |
| P3 | Cloisonner le profil `dev` et controler la journalisation | Backend/DevOps | Prochain sprint |
| P3 | Ajouter scans secrets et dependances a la CI | DevSecOps | Prochain sprint |

## Lacunes de couverture et hypotheses

- Aucun environnement en cours d'execution, proxy inverse, pare-feu, IAM, secrets manager ni pipeline CI/CD n'a ete examine.
- L'exposition reelle de l'API et de SQL Server hors de l'hote local n'a pas ete testee ; la gravite du controle d'acces suppose une exposition a des clients non fiables.
- Les CVE de Dependency-Check sont des correspondances automatiques : leurs avis editeur, vecteurs d'attaque et versions correctives doivent etre verifies avant acceptation du risque ou cloture.
- Ce rapport est une revue statique et de dependances ; il ne remplace pas un test d'intrusion, un test d'API authentifie ou une revue d'architecture complete.