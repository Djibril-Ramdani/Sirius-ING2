---
name: ecrire-migration
description: Écrit un script de migration Flyway versionné pour la base PostgreSQL d'EchoPrint. À utiliser dès qu'on crée ou modifie une table, une colonne, un index ou une contrainte.
---

# Écrire une migration Flyway

Le schéma de la base n'évolue que par des migrations : des fichiers SQL numérotés, versionnés avec le code. Flyway retient lesquels ont déjà été appliqués sur chaque base, et n'exécute que les nouveaux. C'est ce qui garantit que la base locale, celle de la CI et celle du staging ont exactement la même structure.

## Où et comment

Les migrations vivent dans `apps/api/src/main/resources/db/migration/`.

Le nom suit le format `V<numéro>__<sujet>.sql`, avec **deux** tirets bas :
- `V1__create_machine.sql`
- `V2__ajoute_heures_par_jour.sql`

## Les étapes

1. **Trouver le prochain numéro.** Liste le dossier et relève le plus grand `V<n>`. Ta migration sera `V<n+1>`.
   S'il n'existe encore aucune migration, la première (`V1`) doit reprendre la structure actuelle décrite dans `deploy/init.sql`.

2. **Ne jamais modifier une migration existante.** Si elle est déjà dans `main`, elle a peut-être été appliquée sur le staging : la modifier casserait cette base, et Flyway refuserait de démarrer. Pour corriger, on écrit une nouvelle migration.

3. **Écrire le SQL de structure** (DDL : `CREATE`, `ALTER`, `DROP`), en SQL PostgreSQL.
   - Noms de tables et de colonnes en français, en `snake_case`, avec le vocabulaire de `docs/lexique.md`.
   - Les règles simples deviennent des contraintes : `NOT NULL`, `UNIQUE`, `CHECK (puissance_w > 0)`. La base refuse ainsi les données incohérentes, même si un bug passe côté Java.
   - Pas de `GRANT` ni de création d'utilisateur : les droits relèvent de l'administrateur, pas des migrations.
   - Des données uniquement si la story l'exige (par exemple des données de référence), dans une migration séparée.

4. **Mettre à jour l'entité JPA** correspondante dans `apps/api/src/main/java/fr/echoprint/<fonctionnalité>/model/`, pour qu'elle corresponde exactement à la nouvelle table.

5. **Tester sur une base neuve.** Depuis la racine :
   ```bash
   docker compose down -v
   docker compose up -d --wait
   ```
   Puis lance l'API et les tests depuis `apps/api/` (`./mvnw test`). Toutes les migrations doivent s'appliquer dans l'ordre, sans erreur.

6. **Documenter si le choix est structurant.** Nouvelle table centrale, suppression de données, changement de type d'une colonne existante : rédige une ADR (skill `rediger-adr`).
