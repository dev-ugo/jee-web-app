# Guide de mise en production — Gestion Scolarité (Java EE)

Ce document décrit les procédures complètes pour construire, configurer et déployer l'application en conditions réelles, hors IDE, via **Docker Compose** ou via une archive **WAR** sur un serveur **Apache Tomcat 9**.

---

## 1. Prérequis système

| Mode de déploiement | Composants requis |
| --- | --- |
| **Docker Compose (recommandé)** | Docker Engine 24+, Docker Compose v2, 1 Go de RAM disponible, reverse proxy TLS (Nginx / Caddy / Traefik) |
| **Serveur Tomcat autonome (WAR)** | JDK 17+ (pour la génération du WAR), JRE 17+, Apache Tomcat 9.x, MariaDB 10.11+ ou MySQL 8+ |

---

## 2. Variables d'environnement et profils

Copier `.env.example` vers `.env` (permissions `chmod 600 .env`, exclu de Git) et configurer les paramètres suivants :

| Variable | Obligatoire | Valeur par défaut | Rôle |
| --- | --- | --- | --- |
| `DB_URL` | Oui | `jdbc:mysql://db:3306/ecole?useUnicode=true&characterEncoding=UTF-8` | URL JDBC de la base externe ou conteneurisée |
| `DB_USER` | Oui | `ecole` | Compte SQL applicatif |
| `DB_PASSWORD` | Oui | — | Mot de passe du compte SQL applicatif |
| `DB_ROOT_PASSWORD` | Docker DB | — | Mot de passe root MariaDB (initialisation) |
| `APP_PROFILE` | Non | `dev` | Profil d'exécution : `prod` masque l'encart des identifiants de démo sur la page de connexion |
| `COOKIE_SECURE` | Non | `false` (`true` en prod) | Active l'attribut `Secure` sur les cookies applicatifs derrière HTTPS |
| `APP_BIND_ADDRESS` | Non | `127.0.0.1` | Adresse d'écoute locale (recommandé `127.0.0.1` derrière un reverse proxy) |
| `APP_PORT` | Non | `8080` | Port HTTP exposé sur l'hôte |
| `ADMIN_INITIAL_PASSWORD` | Prod | `Admin123!` | Mot de passe initial du compte `admin` lors de la première initialisation |
| `USER_INITIAL_PASSWORD` | Prod | `User123!` | Mot de passe initial du compte `user` lors de la première initialisation |

---

## 3. Option A — Déploiement production avec Docker Compose

1. Préparer le fichier `.env` sur le serveur cible avec des mots de passe robustes :
   ```bash
   cp .env.example .env
   chmod 600 .env
   # Renseigner DB_PASSWORD, DB_ROOT_PASSWORD, ADMIN_INITIAL_PASSWORD, USER_INITIAL_PASSWORD
   ```
2. Construire l'image et démarrer la pile en mode production (`APP_PROFILE=prod`, redémarrage automatique `unless-stopped`, limite mémoire, port BDD non exposé à l'extérieur) :
   ```bash
   docker compose -f compose.prod.yaml up -d --build --wait
   ```
3. Vérifier l'état de santé des conteneurs :
   ```bash
   docker compose -f compose.prod.yaml ps
   curl --fail --silent --head http://127.0.0.1:8080/student-web/
   ```
4. Consulter les journaux en continu :
   ```bash
   docker compose -f compose.prod.yaml logs -f app
   ```

---

## 4. Option B — Packaging et déploiement WAR sur Apache Tomcat 9

1. Générer les archives WAR prêtes à déployer :
   ```bash
   bash scripts/app.sh package
   ```
   Les archives sont produites dans `.runtime/dist/student-web.war` et `.runtime/dist/servlet-demo.war`.

2. Initialiser la base MariaDB / MySQL externe :
   ```bash
   mariadb -h <DB_HOST> -u root -p -e "CREATE DATABASE IF NOT EXISTS ecole CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
   mariadb -h <DB_HOST> -u root -p ecole < database/schema.sql
   ```

3. Configurer les variables d'environnement de Tomcat dans `$CATALINA_BASE/bin/setenv.sh` :
   ```bash
   export DB_URL="jdbc:mysql://<DB_HOST>:3306/ecole?useUnicode=true&characterEncoding=UTF-8"
   export DB_USER="ecole"
   export DB_PASSWORD="<MOT_DE_PASSE_FORT>"
   export APP_PROFILE="prod"
   export COOKIE_SECURE="true"
   export ADMIN_INITIAL_PASSWORD="<MOT_DE_PASSE_ADMIN>"
   export USER_INITIAL_PASSWORD="<MOT_DE_PASSE_USER>"
   ```

4. Copier le WAR dans Tomcat et démarrer :
   ```bash
   cp .runtime/dist/student-web.war "$CATALINA_BASE/webapps/"
   "$CATALINA_HOME/bin/startup.sh"
   ```

---

## 5. Terminaison HTTPS avec Reverse Proxy Nginx

L'application écoute en HTTP sur `127.0.0.1:8080`. En production publique, placer Nginx avec TLS (Let's Encrypt) devant Tomcat :

```nginx
server {
    listen 443 ssl http2;
    server_name scolarite.exemple.fr;

    ssl_certificate     /etc/letsencrypt/live/scolarite.exemple.fr/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/scolarite.exemple.fr/privkey.pem;

    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;

    location /student-web/ {
        proxy_pass http://127.0.0.1:8080/student-web/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

---

## 6. Sauvegarde et restauration de la base de données

**Sauvegarde à chaud (Docker) :**
```bash
docker compose -f compose.prod.yaml exec -T db \
  mariadb-dump -u root -p"$DB_ROOT_PASSWORD" --single-transaction ecole > backup-ecole-$(date +%F).sql
```

**Restauration :**
```bash
docker compose -f compose.prod.yaml exec -T db \
  mariadb -u root -p"$DB_ROOT_PASSWORD" ecole < backup-ecole-AAAA-MM-JJ.sql
```

---

## 7. Checklist de vérification post-déploiement

- [ ] `http://<host>/student-web/` répond **HTTP 200**.
- [ ] L'accès anonyme à `/student-web/students` redirige vers `/student-web/login`.
- [ ] La connexion en tant que `user` bloque `/student-web/admin` avec une page **HTTP 403**.
- [ ] La connexion en tant que `admin` affiche le tableau de bord global et l'audit d'intégrité (`0 orphelin`).
- [ ] Les cookies sont configurés avec `HttpOnly` et `SameSite=Strict` (et `Secure` en HTTPS).
- [ ] Le profil affiché dans le pied de page indique `prod`.
