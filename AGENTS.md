# AGENTS.md — les règles communes du projet

> Ce fichier s'adresse à toute personne qui modifie le dépôt : un agent IA (Claude Code, Codex, Copilot…), un membre de l'équipe ou un nouvel arrivant.
> Il est volontairement court. Lis-le en entier avant ta première modification.

---

## Contexte

**EchoPrint** aide une entreprise à mesurer, surveiller et réduire la consommation énergétique de son parc informatique : postes fixes, portables, écrans, serveurs, imprimantes.
On commence par **estimer** ce que consomme chaque machine. Viendront ensuite la surveillance et le bilan réel (kWh, CO₂, €). Pour le détail, voir le [README](README.md).

### Qui fait quoi dans le dépôt

| Dossier | Ce qu'on y trouve |
|---|---|
| `apps/api/` | L'API Java / Spring Boot. Ses règles propres : [apps/api/AGENTS.md](apps/api/AGENTS.md) |
| `apps/web/` | La page web (HTML + JavaScript) servie par nginx. Ses règles propres : [apps/web/AGENTS.md](apps/web/AGENTS.md) |
| `deploy/` | La configuration des VM : nginx, service systemd, base de données |
| `docs/` | Tout ce qui explique le projet : infrastructure, décisions, vocabulaire, diagrammes |
| `plugins/` | Nos agents IA et leurs procédures (skills) |

### Avant de commencer une story

Prends cinq minutes pour lire deux fichiers :
- **[docs/lexique.md](docs/lexique.md)** : le vocabulaire du métier et les règles du PO. Tout le monde parle la même langue : si le lexique dit « machine », on n'écrit ni « device » ni « équipement » dans le code.
- **[docs/adr.md](docs/adr.md)** : les décisions déjà prises. Ça évite de rouvrir un débat déjà tranché, ou de casser un choix sans le savoir.

---

## Commandes

Prérequis : **Java 17** et **Docker**. Inutile d'installer Maven : le *Maven Wrapper* (`./mvnw`) est fourni dans `apps/api/`.

**La première fois seulement**, crée ton fichier de mot de passe local. Il est ignoré par Git et ne sera jamais commité :
```bash
cp .env.example .env      # puis ouvre .env et choisis un mot de passe
```

**Démarrer la base PostgreSQL locale**, depuis la racine. La commande rend la main quand la base est prête :
```bash
docker compose up -d --wait
```

**Lancer le backend** :
```bash
cd apps/api
DB_URL=jdbc:postgresql://localhost:5432/echoprint ./mvnw spring-boot:run
```

**Lancer les tests**, avant chaque push, sans exception :
```bash
cd apps/api && ./mvnw test
```

**Repartir d'une base propre** (efface tes données locales) :
```bash
docker compose down -v
```

---

## Conventions

### Git : on ne touche jamais `main` directement
`main` est ce qui part en staging, elle doit donc toujours fonctionner. GitHub refuse d'ailleurs tout push direct dessus.

1. Une tâche, une branche, créée depuis un `main` à jour :
   `feature/<sujet>` pour une nouveauté, `fix/<sujet>` pour une correction.
   Par exemple : `feature/estimation-co2`, `fix/login-401`.
2. On pousse la branche et on ouvre une **pull request**.
3. **Un coéquipier relit et approuve.** Personne ne fusionne sa propre PR sans relecture.
4. On fusionne en *Squash and merge*, puis on supprime la branche.

### Commits : petits et parlants
Un commit porte une seule idée. Le message est **en français, au présent**, et dit ce que fait le commit.

Bons exemples :
- `Ajoute le calcul du CO₂ par machine`
- `Corrige la 404 quand la machine n'existe pas`

À éviter : `update`, `fix`, `wip`, `ça marche enfin`.

### Une règle métier vit à trois endroits
Quand le PO dit « un serveur critique tourne 365 jours par an », cette règle doit apparaître :
1. dans **`docs/lexique.md`**, pour que tout le monde la connaisse ;
2. dans un **service** de l'API, et seulement là, pour qu'elle soit codée une seule fois ;
3. dans un **test** qui porte son nom, pour prouver qu'elle fonctionne aujourd'hui et qu'elle fonctionnera encore demain.

S'il manque l'un des trois, la règle n'est pas terminée.

### Une décision importante s'écrit
Choisir une technologie, un découpage, une règle de sécurité ou d'infrastructure : on l'explique dans **`docs/adr.md`** (contexte, décision, alternatives, conséquences). Dans six mois, quelqu'un se demandera pourquoi on a fait ce choix. La réponse sera là.

### Les schémas sont du code
Les diagrammes sont écrits en **Mermaid**, dans des fichiers Markdown sous **`docs/diagrams/`**. Ils se versionnent et se relisent en PR comme le reste. Pas d'image exportée depuis un outil en ligne : personne ne pourrait la mettre à jour.

---

## Limites : ce qu'on ne fait jamais

### Aucun secret dans le dépôt
Pas de mot de passe, de clé RSA, de clé d'API, de token, ni de fichier `.env` ou `back.env`. Pas même « juste pour tester », pas même dans un commentaire, pas même dans un prompt envoyé à une IA.
Un secret commité reste public pour toujours : le supprimer ensuite ne l'efface pas de l'historique.

**À la place :** des variables d'environnement. Le fichier `.env` en local, `/etc/echoprint/back.env` sur les VM, les identifiants Jenkins pour la CI.

### On ne modifie pas une migration déjà fusionnée
Une migration `V1__…sql` arrivée dans `main` a peut-être déjà été appliquée sur le staging. La modifier casserait les bases existantes, et Flyway le refuse de toute façon.

**À la place :** on ajoute une nouvelle migration `V<n+1>__…sql`.

### On ne touche pas à l'infrastructure en passant
`Jenkinsfile`, `deploy/`, les droits PostgreSQL : une erreur à cet endroit casse le déploiement de toute l'équipe.

**À la place :** ces fichiers ne se modifient qu'accompagnés d'une ADR qui explique pourquoi.

### On reste dans le scope de la story
Pas de « tant que j'y suis, je renomme ça » ni de « je refais ce fichier, il est moche ». La PR devient impossible à relire et les sujets se mélangent.

**À la place :** note l'amélioration et traite-la dans une autre branche.

### Ce que l'IA écrit, tu le signes
Un agent peut écrire du code, il ne peut pas en être responsable. Celui qui ouvre la PR a relu chaque ligne, l'a comprise, et a vu les tests passer.

**En pratique :** si tu ne sais pas expliquer une ligne en relecture, c'est qu'elle n'est pas prête.
