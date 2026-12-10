# Infrastructure EchoPrint

## 1. Vue d'ensemble

Le projet tourne sur l'hyperviseur VMware vSphere de l'école (`vcenter.inside.esipe-creteil.info`, hôte `esx3`), dans le dossier `SIRIUS > Promo 2025-2028 > ECHOPRINT > Sirius 2`.

Nous avons créé **6 machines virtuelles Ubuntu 24.04**, réparties en 3 environnements :

| Environnement | VM | Rôle |
|---|---|---|
| CI/CD | EchoPrint-CICD | Jenkins : build et déploiement |
| Base de données | EchoPrint-BDD | Base de données partagée prod / staging |
| Production | ECHOPRINT-BACK-PROD | Backend (API) de production |
| Production | ECHOPRINT-RP-PROD | Reverse proxy + front de production, exposé sur le WAN |
| Staging | EchoPrint-back-stagging | Backend (API) de staging |
| Staging | EchoPrint-RP-stagging | Reverse proxy + front de staging, exposé sur le WAN |

## 2. Réseaux (vSwitch)

Un vSwitch dédié, **sans adaptateur physique** (réseau purement interne), contient 5 groupes de ports isolés par VLAN. Seuls les reverse proxies sortent vers l'extérieur via le réseau de l'école `ING2_WAN`.

| Groupe de ports | VLAN | Sous-réseau | Rôle |
|---|---|---|---|
| echoprint cicd | 300 | 192.168.0.0/24 | Administration / déploiement : relie la CI/CD à toutes les VM |
| echoprint stagging | 301 | 192.168.4.0/24 | Back staging ↔ RP staging |
| echoprint prod | 302 | 192.168.3.0/24 | Back prod ↔ RP prod |
| echoprint prod-bdd | 303 | 192.168.2.0/24 | Back prod ↔ BDD |
| echoprint stagging-bdd | 304 | 192.168.1.0/24 | Back staging ↔ BDD |
| ING2_WAN | — | DHCP école (172.31.x.x) | Accès externe des reverse proxies |

**Principe de cloisonnement :**
- la BDD n'est joignable que par les backends ;
- chaque reverse proxy ne parle qu'à son backend ;
- la CI/CD voit toutes les VM pour pouvoir déployer ;
- prod et staging sont isolés l'un de l'autre.

## 3. Plan d'adressage

| VM | cicd (0.x) | stagging-bdd (1.x) | prod-bdd (2.x) | prod (3.x) | stagging (4.x) | WAN |
|---|---|---|---|---|---|---|
| EchoPrint-BDD | ens224 → .1 | ens160 → .1 | ens192 → .1 | | | |
| EchoPrint-CICD | ens160 → .2 | | | | | |
| ECHOPRINT-BACK-PROD | ens192 → .3 | | ens256 → .2 | ens224 → .2 | | |
| ECHOPRINT-RP-PROD | ens192 → .4 | | | ens224 → .3 | | ens256 (DHCP) |
| EchoPrint-back-stagging | ens192 → .5 | ens224 → .2 | | | ens160 → .2 | |
| EchoPrint-RP-stagging | ens192 → .6 | | | | ens160 → .3 | ens224 (DHCP) |

> ⚠️ Les noms d'interface (`ens160`, `ens192`…) dépendent de l'ordre des cartes dans chaque VM : ils **ne sont pas les mêmes** d'une VM à l'autre. La correspondance a été établie grâce aux adresses MAC (vSphere → *Modifier les paramètres* ↔ `ip -br link` dans la VM).

## 4. Diagramme réseau

```mermaid
flowchart LR
    WAN((ING2_WAN<br/>réseau école))

    subgraph CICD_NET["echoprint cicd — VLAN 300 — 192.168.0.0/24"]
        CICD["EchoPrint-CICD<br/>Jenkins<br/>.0.2"]
    end

    subgraph PROD["Environnement PROD"]
        RPP["RP-PROD<br/>.0.4 / .3.3"]
        BP["BACK-PROD<br/>.0.3 / .3.2 / .2.2"]
    end

    subgraph STAG["Environnement STAGING"]
        RPS["RP-stagging<br/>.0.6 / .4.3"]
        BS["back-stagging<br/>.0.5 / .4.2 / .1.2"]
    end

    BDD[("EchoPrint-BDD<br/>.0.1 / .1.1 / .2.1")]

    WAN --- RPP
    WAN --- RPS
    RPP ---|"prod VLAN 302<br/>192.168.3.0/24"| BP
    RPS ---|"stagging VLAN 301<br/>192.168.4.0/24"| BS
    BP ---|"prod-bdd VLAN 303<br/>192.168.2.0/24"| BDD
    BS ---|"stagging-bdd VLAN 304<br/>192.168.1.0/24"| BDD

    CICD -.->|deploy| BP
    CICD -.->|deploy| RPP
    CICD -.->|deploy| BS
    CICD -.->|deploy| RPS
    CICD -.-> BDD
```

## 5. Configuration réseau des VM

L'adressage est statique, défini dans `/etc/netplan/50-cloud-init.yaml` sur chaque VM. Exemple pour la BDD :

```yaml
network:
  version: 2
  ethernets:
    ens224:
      addresses: [192.168.0.1/24]   # cicd
    ens160:
      addresses: [192.168.1.1/24]   # stagging-bdd
    ens192:
      addresses: [192.168.2.1/24]   # prod-bdd
```

Les interfaces WAN des reverse proxies sont en DHCP (`dhcp4: true`).

Pour que cloud-init n'écrase pas cette configuration au redémarrage :

```bash
echo "network: {config: disabled}" | sudo tee /etc/cloud/cloud.cfg.d/99-disable-network-config.cfg
```

Application et vérification :

```bash
sudo netplan apply
ip -br a
ping -c 3 <IP de la VM voisine>
```

## 6. Problèmes rencontrés

| Problème | Cause | Solution |
|---|---|---|
| Interfaces `DOWN`, aucune IP | Le netplan configurait une interface inexistante (`ens32`) ou une seule interface en DHCP sur un réseau sans serveur DHCP | Réécriture du netplan avec des IP statiques sur les bonnes interfaces |
| Le réseau cicd ne fonctionnait pas sur certaines VM | Les noms d'interface diffèrent d'une VM à l'autre (ordre et type des cartes : E1000E / VMXNET3) | Association interface ↔ réseau par adresse MAC |
| Conflit d'IP | 192.168.2.2 attribuée à deux VM | Plan d'adressage revu, une plage par groupe de ports |

## 7. Accès internet des VM internes

Seuls les reverse proxies sont sur `ING2_WAN`. RP-stagging (`192.168.0.6`) sert de passerelle NAT pour les VM du réseau cicd qui ont besoin d'internet (installation de paquets, `git pull` de Jenkins). Sur ces VM, on ajoute une route par défaut vers RP-stagging dans le netplan, par exemple pour la BDD :

```yaml
    ens224:
      addresses: [192.168.0.1/24]
      routes:
        - to: default
          via: 192.168.0.6
      nameservers:
        addresses: [8.8.8.8, 1.1.1.1]
```

## 8. Base de données

PostgreSQL est installé sur EchoPrint-BDD (base `echoprint`, utilisateur `echoprint`, table `machine` avec des données de test). Il écoute uniquement sur les réseaux des backends (`192.168.1.1:5432` et `192.168.2.1:5432`), et `pg_hba.conf` n'autorise que back-stagging (`192.168.1.2`) et back-prod (`192.168.2.2`).
