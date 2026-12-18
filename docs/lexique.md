# Lexique EchoPrint

Ce fichier est le **dictionnaire commun du projet**. Il fixe les mots qu'on emploie (dans le code, l'API, l'interface et nos discussions) et les règles que le PO rattache à chacun.

Deux principes :
- **Un concept, un mot.** Si le lexique dit « machine », personne n'écrit « device », « équipement » ou « poste » à la place.
- **Une règle n'existe que si elle est écrite ici, codée dans un service et couverte par un test.** Chaque règle porte un identifiant (M1, E1…) pour qu'on puisse la citer dans une PR ou un test.

Le lexique grandit avec les releases : on l'enrichit dans la même PR que le code qui introduit un nouveau terme ou une nouvelle règle.

---

## Machine

Un équipement du parc informatique qui consomme de l'électricité : poste fixe, portable, écran, serveur, imprimante.

| Champ | Ce qu'il signifie |
|---|---|
| `nom` | L'identifiant lisible de la machine, par exemple `PC-DEV-01` |
| `type` | Sa catégorie : poste fixe, portable, écran, serveur, imprimante… |
| `site` | Le lieu où elle se trouve : bâtiment, étage, salle |
| `puissanceW` | Sa puissance moyenne en fonctionnement, en watts |
| `critique` | Vrai si la machine doit fonctionner en permanence, comme un serveur de production |

**Règles**
- *Aucune règle validée pour l'instant.* Les premières arriveront avec la story d'estimation.

## Parc

L'ensemble des machines suivies par EchoPrint pour une entreprise.

---

## Termes à définir

Ces termes apparaissent dans le README et les futures stories. Leur définition et leurs règles seront ajoutées quand le PO les aura validées.

- **Estimation** : la consommation théorique d'une machine ou du parc, calculée à partir de ses caractéristiques (scope 1).
- **Consommation réelle** : la consommation mesurée, par opposition à l'estimation (scope 3).
- **Écart** : la différence entre consommation estimée et réelle, qui peut déclencher une alerte (scope 2).
- **Alerte** : le signalement d'un écart anormal, à traiter (scope 2).
- **Intensité carbone** : la quantité de CO₂ émise pour produire 1 kWh d'électricité.
- **Utilisateur** et ses **rôles** : qui peut consulter, qui peut modifier le parc.
