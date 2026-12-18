# AGENTS.md — l'API (apps/api)

> Ces règles complètent celles du [AGENTS.md racine](../../AGENTS.md). Elles s'appliquent dès que tu modifies quelque chose dans `apps/api/`.

---

## Contexte

`apps/api` est le backend d'EchoPrint : une **API REST qui ne renvoie que du JSON**. Elle ne produit aucune page HTML. L'affichage est entièrement fait par la page web de `apps/web`, qui appelle cette API.

| Élément | Choix |
|---|---|
| Langage | Java 17 |
| Framework | Spring Boot 3 (Spring Web, Spring Data JPA) |
| Base de données | PostgreSQL |
| Build | Maven, via le wrapper `./mvnw` |
| Prévu pour la Release 1 | Flyway (migrations), Spring Security avec JWT, springdoc (contrat OpenAPI) |

Le point d'entrée est `fr.echoprint.EchoPrintApplication`.

---

## Commandes

Toutes les commandes se lancent depuis `apps/api/`, avec la base locale démarrée (voir le AGENTS.md racine).

| Pour… | Commande |
|---|---|
| Lancer l'API en local | `DB_URL=jdbc:postgresql://localhost:5432/echoprint ./mvnw spring-boot:run` |
| Lancer les tests | `./mvnw test` |
| Construire le jar | `./mvnw clean package -DskipTests` (le jar arrive dans `target/`) |

Une fois l'API lancée, `http://localhost:8080/api/health` doit répondre `{"status":"UP"}`. C'est aussi ce qu'appelle Jenkins pour vérifier un déploiement.

---

## Conventions

### On range par fonctionnalité, puis par couche
Le code d'une même fonctionnalité vit dans un seul dossier. Quand tu travailles sur les machines, tout est dans `machine/`, et tu n'as pas besoin de parcourir le projet entier.

```
fr/echoprint/
├── machine/                  une fonctionnalité métier
│   ├── controller/           MachineController
│   ├── service/              MachineService
│   ├── repository/           MachineRepository
│   └── model/                Machine (entité), MachineDto (réponse JSON)
└── common/                   ce qui ne relève d'aucune fonctionnalité
    └── controller/           HealthController
```

Une nouvelle fonctionnalité (par exemple l'estimation) obtient son propre dossier, `estimation/`, avec les mêmes sous-dossiers. Le code partagé va dans `common/`, et seulement s'il sert vraiment à plusieurs fonctionnalités.

### Chaque couche a un seul rôle

| Couche | Son rôle | Ce qu'elle ne fait pas |
|---|---|---|
| **controller** | Reçoit la requête HTTP, vérifie le format des données reçues, renvoie la réponse | Pas de règle métier, pas d'accès direct à la base |
| **service** | Porte les règles métier et les transactions (`@Transactional`) | Ne connaît rien du HTTP |
| **repository** | Lit et écrit en base, via Spring Data JPA | Pas de règle métier |
| **model** | Les entités JPA (le reflet des tables) et les DTO (ce qui sort de l'API) | Pas de logique |

### Une requête descend, elle ne remonte jamais
L'ordre est toujours **controller → service → repository**. Un controller n'appelle jamais un repository directement, même pour une lecture toute simple : sinon, le jour où une règle métier apparaît, elle n'a pas d'endroit où vivre.
Un service peut en appeler un autre. Par exemple, l'estimation aura besoin de la liste des machines.

### L'API renvoie des DTO, jamais des entités
`Machine` est le reflet exact de la table. `MachineDto` est ce que voit le client. On les sépare pour que renommer une colonne en base ne casse pas le front, et pour ne jamais exposer un champ par accident.
Dans ce projet, **c'est le service qui convertit** l'entité en DTO (`MachineDto.from(machine)`). Le controller ne manipule que des DTO.

### Les règles métier vivent dans les services, et seulement là
Si une règle du lexique est codée ailleurs (dans un controller, dans le front, dans une requête SQL), elle finira dupliquée puis contradictoire. Une règle, un service, un test.

### Le schéma de la base appartient à Flyway
Hibernate ne crée ni ne modifie jamais les tables. Aujourd'hui, `spring.jpa.hibernate.ddl-auto=none` ; avec Flyway, on passera à `validate`, pour qu'Hibernate vérifie seulement que les entités correspondent aux tables.
Pour toute modification du schéma, on crée une migration dans `src/main/resources/db/migration/`, nommée `V<n>__<sujet>.sql` (deux tirets bas). Par exemple : `V2__ajoute_heures_par_jour.sql`.

### Ce qui doit être testé
- **Chaque règle métier** a un test unitaire du service, dont le nom décrit la règle. Par exemple : `une_machine_critique_tourne_365_jours()`.
- **Chaque route protégée** (une fois la sécurité en place) a un test qui vérifie qu'un appel sans jeton est refusé avec une 401.
- Un test doit pouvoir échouer. Avant de valider, casse volontairement la règle et vérifie que le test devient rouge.

### Nommage
Le code métier est écrit en français, avec le vocabulaire de `docs/lexique.md` : `Machine`, `listerMachines()`, `puissanceW`. Les termes techniques de Spring gardent leur nom anglais : `Controller`, `Service`, `Repository`, `Dto`.

---

## Limites

### Aucun secret dans la configuration
`application.properties` ne contient que des références à des variables d'environnement, de la forme `${DB_PASSWORD}`. Jamais de vraie valeur, même comme valeur par défaut.
Les vraies valeurs sont dans `.env` en local et dans `/etc/echoprint/back.env` sur les VM.

### Pas de structure de base dans le code Java
Pas de `ddl-auto=update` ou `create`, pas de `CREATE TABLE` exécuté depuis Java. Le schéma se modifie uniquement par une migration Flyway, versionnée et relue en PR.

### Les clés d'API externes restent dans l'API
Quand l'API appelle un service externe (par exemple pour l'intensité carbone de l'électricité), la clé est lue dans une variable d'environnement, côté serveur. Elle n'est jamais renvoyée au front : une clé envoyée au navigateur est une clé publique.

### On ne désactive pas la sécurité pour « que ça marche »
Une fois Spring Security en place, toute route est protégée par défaut. Rendre une route publique se justifie dans la PR. On ne commente jamais la configuration de sécurité pour contourner un problème.
