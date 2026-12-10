# Mise en place du staging (à faire une seule fois)

Prérequis : la BDD et la CICD ont temporairement une carte **ING2_WAN** (pour `apt install`). Back-stagging aussi le temps d'installer Java, puis on peut la retirer.

## 1. BDD — PostgreSQL
```bash
sudo apt update && sudo apt install -y postgresql
```
Écouter sur les réseaux des backends : dans `/etc/postgresql/16/main/postgresql.conf`
```
listen_addresses = 'localhost,192.168.1.1,192.168.2.1'
```
Autoriser uniquement les backends : ajouter à la fin de `/etc/postgresql/16/main/pg_hba.conf`
```
host  echoprint  echoprint  192.168.1.2/32  scram-sha-256   # back-stagging
host  echoprint  echoprint  192.168.2.2/32  scram-sha-256   # back-prod
```
Créer la base et les données de test (copier `deploy/init.sql` sur la VM) :
```bash
sudo -u postgres psql -f init.sql
sudo systemctl restart postgresql
```

## 2. back-stagging — Java + service
```bash
sudo apt update && sudo apt install -y openjdk-17-jre-headless
sudo mkdir -p /opt/echoprint /etc/echoprint
sudo chown echoprintback /opt/echoprint
echo "DB_PASSWORD=changeme" | sudo tee /etc/echoprint/back.env
```
Copier `deploy/echoprint-back.service` dans `/etc/systemd/system/`, puis :
```bash
sudo systemctl daemon-reload && sudo systemctl enable echoprint-back
```
Autoriser Jenkins à redémarrer le service sans mot de passe (`sudo visudo`) :
```
echoprintback ALL=(ALL) NOPASSWD: /usr/bin/systemctl restart echoprint-back
```

## 3. RP-stagging — nginx
```bash
sudo apt update && sudo apt install -y nginx
sudo mkdir -p /var/www/echoprint && sudo chown echoprintrp /var/www/echoprint
```
Copier `deploy/nginx-echoprint.conf` dans `/etc/nginx/sites-available/echoprint`, puis :
```bash
sudo ln -s /etc/nginx/sites-available/echoprint /etc/nginx/sites-enabled/
sudo rm /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx
```

## 4. CICD — Jenkins
```bash
sudo apt update && sudo apt install -y openjdk-17-jdk maven
sudo wget -O /etc/apt/keyrings/jenkins-keyring.asc https://pkg.jenkins.io/debian-stable/jenkins.io-2023.key
echo "deb [signed-by=/etc/apt/keyrings/jenkins-keyring.asc] https://pkg.jenkins.io/debian-stable binary/" | sudo tee /etc/apt/sources.list.d/jenkins.list
sudo apt update && sudo apt install -y jenkins
sudo cat /var/lib/jenkins/secrets/initialAdminPassword
```
Ouvrir `http://<IP WAN de la CICD>:8080`, coller le mot de passe, installer les plugins suggérés.

Clé SSH pour que Jenkins se connecte aux VM de staging :
```bash
sudo -u jenkins ssh-keygen -t ed25519 -N "" -f /var/lib/jenkins/.ssh/id_ed25519
sudo -u jenkins ssh-copy-id echoprintback@192.168.0.5
sudo -u jenkins ssh-copy-id echoprintrp@192.168.0.6
```

Créer le job : *Nouvel item → Pipeline* → *Pipeline script from SCM* → Git → URL du dépôt (+ identifiants GitHub : token) → branche `main` → Script Path `Jenkinsfile`. Lancer *Build Now*.

## 5. Vérifier
Depuis un navigateur sur le réseau de l'école : `http://<IP WAN de RP-stagging>` → la page affiche le tableau des machines de la BDD.
