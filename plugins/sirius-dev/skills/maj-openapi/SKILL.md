---
name: maj-openapi
description: Met à jour le contrat d'API apps/api/openapi.json d'EchoPrint. À utiliser après toute modification d'un controller, d'un DTO, d'une route ou d'un code de réponse.
---

# Mettre à jour le contrat OpenAPI

`apps/api/openapi.json` est le **contrat** entre l'API et la page web : la liste des routes, les données attendues, les réponses possibles et les routes protégées. Il est généré à partir du code par springdoc, puis commité. Ainsi, tout changement de l'API se voit dans le diff de la pull request, et le front sait exactement ce qu'il peut appeler.

**Prérequis :** la dépendance `springdoc-openapi-starter-webmvc-ui` est présente dans `apps/api/pom.xml`. Si elle ne l'est pas encore, signale-le au lieu de continuer.

## Les étapes

1. **Documenter chaque route modifiée** dans son controller :
   - `@Operation(summary = "…")` : ce que fait la route, en une phrase ;
   - un `@ApiResponse` par code de réponse possible : 200, 201 ou 204 en cas de succès, et chaque erreur (400, 401, 403, 404, 409…) ;
   - `@SecurityRequirement(name = "bearer")` si la route exige un jeton.

2. **Lancer l'API en local**, depuis `apps/api/`, avec la base démarrée :
   ```bash
   DB_URL=jdbc:postgresql://localhost:5432/echoprint ./mvnw spring-boot:run
   ```

3. **Exporter le contrat**, dans un autre terminal, depuis `apps/api/` :
   ```bash
   curl -s http://localhost:8080/v3/api-docs | python3 -m json.tool > openapi.json
   ```
   `json.tool` remet le fichier en forme. Sans cela, il tiendrait sur une seule ligne et son diff serait illisible.

4. **Relire le diff** : `git diff apps/api/openapi.json`.
   Seules les routes et les schémas concernés par la story doivent avoir changé. Si autre chose bouge, comprends pourquoi avant de commiter.

5. **Vérifier dans Swagger UI** (`http://localhost:8080/swagger-ui.html`) que les routes s'affichent correctement et qu'on peut les appeler.

6. **Commiter `openapi.json` avec le code** qui l'a fait changer, dans la même pull request.

7. **Prévenir en cas de rupture.** Si un champ est supprimé ou renommé, ou si une route change de chemin, le front risque de casser. Écris-le clairement dans la description de la pull request.
