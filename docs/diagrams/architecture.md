# Architecture actuelle

Le trajet d'une requête, depuis la page web jusqu'à la base, avec l'organisation en couches de l'API.

```mermaid
flowchart LR
    NAV["Navigateur<br/>apps/web/index.html"]
    NGINX["nginx<br/>reverse proxy"]

    subgraph API["apps/api — Spring Boot"]
        direction TB
        C["MachineController<br/>reçoit la requête HTTP"]
        S["MachineService<br/>règles métier, conversion en DTO"]
        R["MachineRepository<br/>Spring Data JPA"]
        C --> S --> R
    end

    DB[("PostgreSQL<br/>table machine")]

    NAV -- "GET /api/machines" --> NGINX
    NGINX -- "transmet /api/" --> C
    R -- SQL --> DB
```

Le diagramme sera mis à jour à chaque nouvelle fonctionnalité : estimation, sécurité JWT, appel à une API externe.
