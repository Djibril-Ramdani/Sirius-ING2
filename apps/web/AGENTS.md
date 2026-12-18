# AGENTS.md — la page web (apps/web)

---

## Contexte

Le front d'EchoPrint tient en **une seule page, `index.html`** : du HTML, un peu de CSS et du JavaScript, sans framework ni étape de build.

Elle est servie par **nginx**, sur la VM du reverse proxy. Quand la page appelle `/api/...`, c'est nginx qui transmet la requête à l'API (`apps/api`). La page n'a donc jamais besoin de connaître l'adresse du backend : elle appelle toujours des **chemins relatifs**, comme `fetch('/api/machines')`.

---

## Commandes

Il n'y a rien à compiler.

- **En local** : ouvrir la page directement dans le navigateur ne suffit pas, car les appels à `/api/...` n'arriveraient nulle part. Il faut la servir derrière un proxy qui transmet `/api` à `http://localhost:8080`. Pour tester seulement l'API, utilise plutôt Swagger UI une fois qu'il sera en place.
- **Déploiement** : Jenkins copie `apps/web/index.html` sur la VM du reverse proxy, dans `/var/www/echoprint/`. Il n'y a rien à faire à la main.

---

## Conventions

### Le contrat de l'API fait foi
La page ne consomme que les routes et les champs décrits par le contrat de l'API (`apps/api/openapi.json`, une fois en place). Si un champ manque, on le demande côté API : on ne le reconstruit pas dans le front.
Les noms des champs sont ceux que renvoie l'API, par exemple `puissanceW` et non `puissance_w`.

### L'authentification (une fois le JWT en place)
- Le jeton reçu de `POST /api/auth/login` est gardé dans `sessionStorage`, pour qu'il disparaisse à la fermeture de l'onglet.
- Il est envoyé à chaque appel dans l'en-tête `Authorization: Bearer <jeton>`.
- Si l'API répond **401**, le jeton a expiré ou n'est plus valide : on revient à l'écran de connexion.

### Afficher des données sans risque
Toute donnée venant de l'API s'affiche avec **`textContent`**, jamais avec `innerHTML`. Avec `innerHTML`, un nom de machine contenant du code HTML ou JavaScript serait exécuté dans le navigateur de l'utilisateur. C'est une faille d'injection classique.

### Le vocabulaire de l'interface
Les libellés affichés à l'écran reprennent les mots de `docs/lexique.md`. Si le lexique dit « machine critique », l'interface ne dit pas « équipement prioritaire ».

### Garder la page lisible
Une seule page, c'est simple tant qu'elle reste rangée : les styles dans le `<style>` en haut, le script en bas, des fonctions courtes avec des noms en français qui disent ce qu'elles font (`chargerParc()`, `afficherErreur()`).

---

## Limites

### Aucune clé d'API dans le front
Tout ce qui est dans `index.html` est lisible par n'importe quel visiteur, il suffit d'ouvrir les outils du navigateur. Une clé placée ici est une clé publique.
Si la page a besoin d'un service externe, c'est l'API qui l'appelle à sa place, avec la clé gardée côté serveur.

### Pas d'appel direct à un service externe
La page ne parle qu'à notre API, via `/api/...`. Aucun `fetch` vers un autre domaine.

### Aucun secret, même pour tester
Pas de mot de passe, de jeton ou d'identifiant écrit en dur dans la page, même temporairement. Ils finiraient dans l'historique Git et sur le serveur.

### Pas de règle métier dans le front
Le front affiche, il ne calcule pas. Une consommation, un coût ou un seuil se calculent dans un service de l'API, testé. Si le front refait un calcul, on se retrouve avec deux résultats qui finissent par diverger.
