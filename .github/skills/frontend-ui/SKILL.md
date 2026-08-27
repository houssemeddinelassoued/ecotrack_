---
name: frontend-ui
description: "Générer ou modifier des interfaces UI/UX frontend pour EcoTrack avec Tailwind CSS exclusivement. Utiliser ce skill pour les dashboards, vues SaaS B2B, composants responsives, états interactifs et améliorations d'accessibilité."
argument-hint: "Décris l'écran, le composant ou le parcours UI à construire dans EcoTrack."
user-invocable: true
---

# EcoTrack Frontend UI

## Objectif

Concevoir des interfaces de suivi énergétique et carbone pour les utilisateurs B2B d'EcoTrack. Produire une UI claire, dense et exploitable pour le reporting Green IT / CSRD, en respectant le design system et les contraintes d'accessibilité.

Le point d'entrée Tailwind minimal est disponible dans [`assets/tailwind-template.css`](./assets/tailwind-template.css). Les composants doivent continuer à porter leur présentation avec des classes utilitaires Tailwind.

## Quand utiliser ce skill

- Créer ou modifier un dashboard, une page métier ou un composant frontend EcoTrack.
- Améliorer la hiérarchie visuelle, la lisibilité ou le responsive d'une vue existante.
- Ajouter un formulaire, un tableau, un filtre, une navigation ou un état de chargement/vide/erreur.
- Vérifier l'accessibilité et la cohérence Tailwind d'une interface.

## Règles non négociables

1. Utiliser exclusivement Tailwind CSS pour la présentation.
2. Ne jamais écrire de CSS inline (`style="..."`, attribut `style`, ou style calculé).
3. Ne pas ajouter de feuille CSS, de balise `<style>` ou de styles personnalisés lorsque des utilitaires Tailwind conviennent.
4. Utiliser la palette EcoTrack :
   - primaire et actions : `emerald` (`bg-emerald-500`, `text-emerald-700`, et nuances Tailwind cohérentes) ;
   - neutres et surfaces : `slate` (`bg-slate-50`, `text-slate-800`, et nuances Tailwind cohérentes).
5. Ajouter systématiquement les attributs ARIA pertinents : nom accessible, rôle, état, relation et description lorsque nécessaire. Ne pas ajouter d'ARIA redondant ou incorrect.
6. Rendre chaque vue responsive avec des variantes Tailwind `sm:`, `md:` et `lg:` lorsque la mise en page ou la densité le justifie.
7. Préserver les conventions, le framework et les composants déjà présents dans le dépôt. Ne pas réécrire une vue existante sans nécessité.

## Procédure

### 1. Cadrer la demande

- Identifier l'écran ou le composant propriétaire et lire son voisinage immédiat.
- Déterminer l'action principale, les données affichées et les états nécessaires : chargement, vide, erreur, succès et interaction désactivée.
- Reprendre les composants, icônes, conventions de routage et patterns de formulaires existants.
- Si le framework ou le pipeline Tailwind n'est pas établi, confirmer la configuration locale avant d'ajouter une dépendance.

### 2. Construire la structure

- Organiser la page selon une hiérarchie de lecture nette : navigation, contexte, action principale, contenu et feedback.
- Utiliser des layouts Tailwind (`flex`, `grid`, `gap`, `max-w-*`, `overflow-*`) avec des dimensions stables pour les tableaux, tuiles, contrôles et graphiques.
- Prévoir la réduction de densité sur mobile et les variantes `sm:`, `md:`, `lg:`; éviter les largeurs fixes qui provoquent un débordement.
- Pour les données de reporting, privilégier la comparaison et le scan : titres courts, unités explicites, valeurs alignées et états visuels non dépendants de la couleur seule.

### 3. Appliquer le design system

- Utiliser des surfaces `slate` et des accents `emerald` avec un contraste suffisant.
- Réserver les couleurs primaires aux actions et signaux importants; ne pas transformer chaque élément en bouton accentué.
- Utiliser les rayons, ombres, espacements et tailles de texte déjà employés dans la vue voisine.
- Utiliser les icônes de la bibliothèque déjà installée lorsque disponible; fournir un tooltip pour une icône seule dont le sens n'est pas évident.
- Ne pas remplacer un contrôle familier par un élément décoratif : bouton pour agir, lien pour naviguer, checkbox ou switch pour une option booléenne, select/menu pour un choix.

### 4. Garantir l'accessibilité

- Donner à chaque contrôle un nom accessible associé à un label visible ou via `aria-label` lorsque l'icône est le seul contenu.
- Employer `aria-expanded`, `aria-controls`, `aria-selected`, `aria-current`, `aria-pressed` et `aria-invalid` uniquement lorsqu'ils reflètent l'état réel.
- Préserver le focus clavier avec des classes Tailwind `focus-visible:*`; ne jamais supprimer l'indicateur de focus sans alternative visible.
- Utiliser une structure sémantique (`main`, `nav`, titres hiérarchisés, `table`, `thead`, `th`, `caption`) adaptée au contenu.
- Ajouter des textes d'état compréhensibles et, pour les graphiques, une alternative textuelle ou un résumé accessible.

### 5. Implémenter les interactions

- Connecter les boutons, filtres, formulaires, onglets et menus à une logique réelle ou à un état local cohérent.
- Représenter visuellement et sémantiquement les états hover, focus, actif, désactivé, chargement, vide et erreur.
- Éviter les changements de dimension au survol ou lors de l'apparition d'un texte; réserver l'espace nécessaire à l'avance.
- Ne pas masquer une information essentielle derrière une interaction uniquement disponible à la souris.

### 6. Vérifier avant de conclure

- Rechercher toute occurrence de `style=`, `<style>` ou classe hors Tailwind introduite par la modification.
- Vérifier que les classes `sm:`, `md:` et `lg:` couvrent les changements de mise en page pertinents.
- Tester le parcours principal au clavier et vérifier les noms accessibles des contrôles.
- Lancer le test, lint, typecheck ou build frontend le plus ciblé disponible.
- Vérifier au minimum les largeurs mobile et desktop; corriger les débordements, textes tronqués, contrastes insuffisants et chevauchements.
- Pour une modification visuelle, démarrer le serveur local si nécessaire et inspecter la vue rendue avant de la considérer terminée.

## Critères de sortie

La tâche est terminée seulement si :

- la vue répond au besoin métier et ses états principaux sont représentés ;
- la présentation repose exclusivement sur Tailwind CSS et respecte la palette Emerald/Slate ;
- les contrôles sont utilisables au clavier et correctement exposés aux technologies d'assistance ;
- le layout reste lisible sur mobile, tablette et desktop ;
- une validation exécutable adaptée a été lancée, ou son absence est explicitement signalée.
