# EchoPrint

**Mesurer, surveiller et réduire l'empreinte énergétique d'un parc informatique.**

## Le problème
Les entreprises ne savent pas précisément combien consomme et émet leur parc informatique, ni quels événements ou comportements font dériver cette consommation. Sans cette visibilité, elles ne peuvent ni réduire leurs coûts, ni sensibiliser leurs équipes, ni produire un bilan environnemental fiable.

## Le scope
| Scope | Objectif |
|---|---|
| **1 – Estimer** | Modéliser la consommation théorique du parc, machine par machine, et les événements qui la font varier |
| **2 – Surveiller** | Détecter les écarts à la normale, traiter les alertes, identifier leur origine |
| **3 – Mesurer l'impact, prévoir et agir** | Établir le bilan réel (kWh, CO₂, €) et gérer les situations énergétiques extrêmes (canicule, alerte EcoWatt…) |

Le détail sera enrichi au fil des releases.

## Stack
- **Back** : Java 17 / Spring Boot (`apps/api/`)
- **Front** : HTML / JavaScript servi par nginx (`apps/web/`)
- **BDD** : PostgreSQL
- **CI/CD** : Jenkins (`Jenkinsfile`)
- **Infra** : 6 VM Ubuntu sur VMware vSphere → voir [docs/infrastructure.md](docs/infrastructure.md)

## Organisation du dépôt
```
apps/api/   backend Spring Boot, rangé par fonctionnalité puis par couche :
            fr/echoprint/<fonctionnalité>/{controller,service,repository,model}
            ex. machine/ (liste du parc), common/ (health check)
apps/web/   frontend
deploy/     fichiers d'installation des VM (systemd, nginx, SQL)
docs/       documentation (infrastructure, setup)
```

## Proto R0
Front → back → BDD : la page `index.html` appelle `/api/machines`, le back lit la table `machine` dans PostgreSQL et le front l'affiche.

## Lancer en local
Prérequis : Java 17 et Docker. Maven n'est pas nécessaire (Maven Wrapper fourni).

```bash
# 1. Base PostgreSQL locale (1re fois : cp .env.example .env et choisir un mot de passe)
docker compose up -d --wait

# 2. Backend
cd apps/api
DB_URL=jdbc:postgresql://localhost:5432/echoprint ./mvnw spring-boot:run
```

Sous Windows (PowerShell) : `$env:DB_URL="jdbc:postgresql://localhost:5432/echoprint"` puis `.\mvnw.cmd spring-boot:run`.

- Port 5432 déjà pris : changer `POSTGRES_PORT` dans `.env` et le port de `DB_URL`.
- Base incomplète ou `init.sql` modifié : `docker compose down -v` puis relancer (efface les données locales).
- Compiler seulement : `./mvnw clean package -DskipTests` (jar dans `apps/api/target/`).

## Équipe
Volvo Tchokogoue Deutchoua · Meissa Chaoui · Djibril Ramdani
