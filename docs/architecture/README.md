# Architecture

Le backend suit une architecture hexagonale organisee par responsabilite :

- `domain` contient les modeles metier et les ports de persistence sans dependance technique.
- `application` orchestre les cas d'utilisation et les transactions.
- `infrastructure.persistence` adapte les ports vers Spring Data JPA et SQL Server.
- `infrastructure.web` expose les cas d'utilisation via une API REST et des DTO valides.
- `common` porte les comportements techniques transverses.
- `config` centralise la configuration Spring.

La verticale `company` est implementee de bout en bout. Les domaines `employee`, `asset` et
`consumption` possedent leurs modeles et ports; leurs cas d'utilisation et adaptateurs peuvent
etre ajoutes progressivement selon les parcours MVP prioritaires.

Les migrations Flyway sont la source executable du schema. Le fichier `ecotrack_schema.sql` a la
racine reste le document de conception; il contient des suppressions de tables et ne doit pas etre
execute automatiquement en production.