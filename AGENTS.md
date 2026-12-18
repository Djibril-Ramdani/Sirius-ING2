# AGENTS.md — les règles communes du projet

> Ce fichier s'adresse à un agent IA (Claude Code, Codex, Copilot…).

---

## Contexte

**EchoPrint** aide une entreprise à mesurer, surveiller et réduire la consommation énergétique de son parc informatique (PC,serveurs, etc…).
On commence par **estimer** ce que consomme chaque machine ; viendront ensuite la surveillance et le bilan réel (kWh, CO₂, €). Si tu veux plus de détail va dans le [README](README.md).

### Qui fait quoi dans le dépôt

| Dossier | Ce qu'on y trouve |
|---|---|
| `backend/` | L'API Java / Spring Boot. Ses règles à elle : [backend/AGENTS.md](backend/AGENTS.md) |
| `frontend/` | La page web (HTML + JavaScript) servie par nginx. Ses règles : [frontend/AGENTS.md](frontend/AGENTS.md) |
| `deploy/` | Les fichiers de configuration des VM : nginx, service systemd, base de données |
| `docs/` | Tout ce qui explique le projet : infrastructure, décisions, vocabulaire, diagrammes |
| `plugins/` | Nos agents IA et leurs procédures (skills) |

### Avant de commencer une story

Prends 5 minutes pour lire :
- **`docs/lexique.md`** — le vocabulaire du métier et les règles du PO. On parle tous la même langue : si le lexique dit « machine », on n'écrit pas « device » ou « équipement » dans le code.
- **`docs/adr.md`** — les décisions déjà prises. Ça évite de refaire un débat déjà tranché, ou de casser un choix sans le savoir.

---

## Commandes

Tout se lance depuis la racine du dépôt. Prérequis : **Java 17** et **Docker**. Pas besoin d'installer Maven, le *Maven Wrapper* (`./mvnw`) est fourni.

**La première fois seulement**, crée ton fichier de mot de passe local (il ne sera jamais commité) :
```bash
cp .env.example .env      # puis ouvre .env et choisis un mot de passe
```

**Démarrer la base PostgreSQL locale** (rend la main quand la base est prête) :
```bash
docker compose up -d --wait
```

**Lancer le backend** :
```bash
cd backend
DB_URL=jdbc:postgresql://localhost:5432/echoprint ./mvnw spring-boot:run
```

**Lancer les tests** — à faire avant chaque push, sans exception :
```bash
cd backend && ./mvnw test
```

**Repartir d'une base propre** (efface tes données locales) :
```bash
docker compose down -v
```

---

## Conventions

### Git : on ne touche jamais `main` directement
`main` est ce qui part en staging. Elle doit **toujours** marcher. GitHub refuse d'ailleurs tout push direct dessus.

1. Une tâche = une branche, créée depuis un `main` à jour :
   `feature/<sujet>` pour une nouveauté, `fix/<sujet>` pour une correction.
   Exemple : `feature/estimation-co2`, `fix/login-401`.
2. On pousse la branche et on ouvre une **pull request**.
3. **Un coéquipier relit et approuve.** On ne fusionne jamais sa propre PR sans relecture.
4. Fusion en *Squash and merge*, puis on supprime la branche.

### Commits : petits et parlants
Un commit = une idée. Message **en français, au présent**, qui dit *ce que fait* le commit :
- ✅ `Ajoute le calcul du CO₂ par machine`
- ✅ `Corrige la 404 quand la machine n'existe pas`
- ❌ `update`, `fix`, `wip`, `ça marche enfin`

### Une règle métier vit à trois endroits
Quand le PO dit « un serveur critique tourne 365 jours par an », cette règle doit apparaître :
1. dans **`docs/lexique.md`** — pour que tout le monde la connaisse ;
2. dans un **service** du backend — c'est là, et seulement là, qu'elle est codée ;
3. dans un **test** qui porte son nom — pour prouver qu'elle marche, et qu'elle marchera encore demain.

S'il en manque un des trois, la règle n'est pas finie.

### Une décision importante s'écrit
Choisir une techno, un découpage, une règle de sécurité ou d'infra : on l'explique dans **`docs/adr.md`** (contexte, décision, alternatives, conséquences). Dans six mois, quelqu'un se demandera « pourquoi on a fait ça ? » — la réponse sera là.

### Les schémas sont du code
Diagrammes en **Mermaid**, dans des fichiers Markdown sous **`docs/diagrams/`**. Ils se versionnent et se relisent en PR comme le reste. Pas d'image exportée d'un outil en ligne.

---

## Limites — ce qu'on ne fait jamais

### 🔒 Aucun secret dans le dépôt
Pas de mot de passe, de clé RSA, de clé d'API, de token, de fichier `.env` ou `back.env` — **même « juste pour tester », même dans un commentaire, même dans un prompt envoyé à une IA**.
Un secret commité est public pour toujours : le supprimer ensuite ne l'efface pas de l'historique.
👉 On passe par des **variables d'environnement** (`.env` en local, `/etc/echoprint/back.env` sur les VM, les identifiants Jenkins pour la CI).

### 🗄️ On ne modifie pas une migration déjà fusionnée
Un fichier `V1__…sql` qui est arrivé dans `main` a peut-être déjà été appliqué sur le staging. Le modifier casserait les bases existantes (Flyway le refuse d'ailleurs).
👉 Pour changer le schéma, on ajoute une **nouvelle** migration `V<n+1>__…sql`.

### ⚙️ On ne touche pas à l'infra en passant
`Jenkinsfile`, `deploy/`, les droits PostgreSQL : une erreur ici casse le déploiement de tout le monde.
👉 Ces fichiers se modifient **uniquement avec une ADR** qui explique pourquoi.

### 🎯 On reste dans le scope de la story
Pas de « tant que j'y suis, je renomme ça » ou « je refais ce fichier, il est moche ». Ça rend la PR impossible à relire et mélange les sujets.
👉 Tu vois quelque chose à améliorer ? Note-le, et fais-en une autre branche.

### ✍️ Ce que l'IA écrit, tu le signes
Un agent peut écrire du code, il ne peut pas en être responsable. Celui qui ouvre la PR a **relu chaque ligne**, l'a comprise, et a vu les tests passer.
👉 Si tu ne sais pas expliquer une ligne en relecture, c'est qu'elle n'est pas prête.
