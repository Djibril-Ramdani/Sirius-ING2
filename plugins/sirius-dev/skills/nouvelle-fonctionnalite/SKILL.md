---
name: nouvelle-fonctionnalite
description: Mène une user story EchoPrint de bout en bout, de la story au code testé et à la pull request, en enchaînant les sous-agents planificateur, developpeur et relecteur. À utiliser dès qu'on demande d'implémenter une story, une fonctionnalité ou une correction.
---

# Nouvelle fonctionnalité : de la story à la pull request

Ce skill organise le travail des trois sous-agents. Chacun a son rôle : le planificateur réfléchit, le développeur code, le relecteur contrôle. Ton rôle est de les enchaîner dans le bon ordre et de garder l'utilisateur informé.

## Avant de commencer

Il te faut une story claire : « En tant que…, je veux…, afin de… », avec ses critères d'acceptance. S'il manque les critères, demande-les à l'utilisateur avant d'aller plus loin. Sans critères, personne ne peut dire quand la story est terminée.

## Les étapes

1. **Partir d'une base à jour.**
   ```bash
   git checkout main
   git pull
   git checkout -b feature/<sujet-court>
   ```
   Pour une correction, nomme la branche `fix/<sujet-court>`.

2. **Planifier.** Confie la story et ses critères au sous-agent `planificateur`.
   Montre son plan à l'utilisateur. S'il contient des questions ouvertes, ou s'il touche plus d'une fonctionnalité, attends sa validation avant de continuer.

3. **Développer.** Confie le plan validé au sous-agent `developpeur`.

4. **Relire.** Confie la branche au sous-agent `relecteur`.

5. **Boucler jusqu'à une relecture propre.**
   Tant que le relecteur ne répond pas `RELECTURE OK`, renvoie ses remarques au `developpeur`, puis relance le `relecteur`.
   Au bout de cinq allers-retours sans relecture propre, arrête-toi et explique la situation à l'utilisateur : le problème est sans doute dans la story ou dans le plan, pas dans le code.

6. **Vérifier soi-même.**
   - `./mvnw test`, depuis `apps/api/`, est vert.
   - `git status` ne montre que les fichiers prévus par le plan.
   - Si un controller ou un DTO a changé, le contrat a été mis à jour (skill `maj-openapi`).

7. **Commiter et pousser.**
   Des commits petits, en français, au présent. Puis :
   ```bash
   git push -u origin feature/<sujet-court>
   ```

8. **Préparer la pull request** vers `main`. La description contient :
   - la story ;
   - les règles métier couvertes, avec le nom de leurs tests ;
   - les ADR ajoutées, s'il y en a ;
   - ce qui est volontairement hors scope.

   **Ne fusionne jamais la PR toi-même.** Un membre de l'équipe la relit, l'approuve et la fusionne.
