---
name: rediger-adr
description: Ajoute une décision d'architecture (ADR) dans docs/adr.md. À utiliser quand on choisit une technologie, un découpage, une règle de sécurité ou d'infrastructure, ou quand on remplace une décision déjà prise.
---

# Rédiger une ADR

Une ADR (*Architecture Decision Record*) explique **pourquoi** on a fait un choix. Le code montre ce qu'on a fait, l'ADR garde la raison. Dans six mois, c'est elle qui évitera de rouvrir un débat déjà tranché, ou de défaire un choix sans en mesurer les conséquences.

## Quand en écrire une

- On adopte une technologie : Flyway, JWT, une bibliothèque, un service externe.
- On décide d'une organisation : rangement du code, découpage en fonctionnalités.
- On fixe une règle de sécurité ou d'infrastructure : comptes de la base, gestion des secrets, déploiement.
- On revient sur une décision existante.

Une simple correction de bug ou un renommage n'en ont pas besoin.

## Les étapes

1. **Lire `docs/adr.md`** et relever le dernier numéro, `ADR-<nnn>`.

2. **Ajouter une nouvelle section à la fin du fichier**, sans toucher aux précédentes :

   ```markdown
   ## ADR-<nnn+1> — <titre court qui résume la décision>
   *Statut : acceptée*

   **Contexte.** Le problème à résoudre et les contraintes : délais, équipe, infrastructure, sécurité.

   **Décision.** Ce qu'on fait, concrètement : quels outils, quels fichiers, quelles règles.

   **Alternatives.** Les autres options envisagées, et pourquoi on les a écartées.

   **Conséquences.** Ce que la décision implique, y compris ses inconvénients et ce qu'elle rend plus difficile.
   ```

   Utilise le statut `proposée` si l'équipe n'a pas encore validé.

3. **Être honnête sur les conséquences.** Une décision sans inconvénient n'existe pas. Une ADR qui n'en cite aucun n'aide pas la personne qui devra un jour la remettre en question.

4. **Ne jamais effacer ni réécrire une ADR.** Si la décision change :
   - écris une nouvelle ADR qui explique le changement ;
   - dans l'ancienne, ne modifie que le statut : `*Statut : remplacée par ADR-<nnn+1>*`.

5. **Mettre à jour les consignes.** Si la décision change une règle de travail, modifie le `AGENTS.md` concerné dans la même pull request. Sinon, les agents et l'équipe continueront d'appliquer l'ancienne règle.
