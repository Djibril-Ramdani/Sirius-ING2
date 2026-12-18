# Décisions d'architecture (ADR)

Ce fichier garde la trace des **choix importants** du projet et de leurs raisons. Quand quelqu'un se demande « pourquoi on a fait comme ça ? », la réponse doit se trouver ici.

**Comment écrire une ADR**
- Une section par décision, numérotée dans l'ordre : `ADR-001`, `ADR-002`…
- Quatre parties : **Contexte** (le problème), **Décision** (ce qu'on fait), **Alternatives** (ce qu'on a écarté, et pourquoi), **Conséquences** (ce que ça implique, y compris les inconvénients).
- **On n'efface jamais une ADR.** Si une décision change, on en écrit une nouvelle, et on passe l'ancienne au statut « remplacée par ADR-xxx ».

---

## ADR-001 — Un monorepo, avec le code rangé par fonctionnalité
*Statut : acceptée*

**Contexte.** Le proto R0 avait un dossier `backend/` et un dossier `frontend/` à la racine, et tout le code Java tenait dans un seul contrôleur qui faisait aussi le SQL. Le projet va grossir (estimer, surveiller, mesurer) et accueillir des agents IA qui doivent trouver facilement où travailler.

**Décision.**
- Un seul dépôt, avec les applications sous `apps/` : `apps/api` pour le backend, `apps/web` pour le front.
- Dans l'API, le code est rangé **par fonctionnalité, puis par couche** : `fr.echoprint.<fonctionnalité>.{controller, service, repository, model}`. Le code partagé va dans `common/`.
- Une requête suit toujours l'ordre controller → service → repository. L'API renvoie des DTO, jamais des entités.

**Alternatives.**
- Un rangement par couche à la racine (`controllers/`, `services/`…) : simple au début, mais une même fonctionnalité se retrouve éparpillée dans tout le projet.
- Deux dépôts séparés pour le back et le front : plus lourd à synchroniser pour une équipe de trois.

**Conséquences.** Une story touche en général un seul dossier, ce qui rend les PR plus faciles à relire. Le Jenkinsfile et le README pointent vers `apps/api` et `apps/web`.

---

## ADR-002 — Une base PostgreSQL locale avec Docker
*Statut : acceptée*

**Contexte.** Pour développer, chacun avait besoin d'une base. Travailler sur la base de staging, partagée, est risqué : une erreur casse l'environnement de toute l'équipe.

**Décision.** Chaque développeur lance sa propre base avec `docker compose up -d --wait`. Le mot de passe est lu dans un fichier `.env`, ignoré par Git, créé à partir de `.env.example`. La base n'est accessible que depuis la machine locale (`127.0.0.1`).

**Alternatives.** Installer PostgreSQL directement sur chaque poste : versions différentes d'un poste à l'autre, et difficile à remettre à zéro.

**Conséquences.** Chacun peut casser et recréer sa base en quelques secondes (`docker compose down -v`). Docker devient un prérequis pour développer.

---

## ADR-003 — `main` protégée, fusion uniquement par pull request
*Statut : acceptée*

**Contexte.** Jenkins déploie depuis `main`. Un push direct non relu peut casser le staging, et rien n'empêchait techniquement de le faire.

**Décision.** Une règle GitHub protège `main` : pas de push direct, pas de force push, pas de suppression. Tout changement passe par une pull request approuvée par au moins un coéquipier. Le dépôt est public pour que GitHub applique cette règle sans abonnement payant.

**Alternatives.** Une simple règle d'équipe, sans protection technique : rien n'empêche l'erreur. Un abonnement GitHub Team : payant.

**Conséquences.** Chaque changement est relu par au moins une autre personne. Comme le dépôt est public, aucun secret ne doit jamais y être commité, historique compris.
