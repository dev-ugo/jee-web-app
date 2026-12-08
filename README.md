# Gestion Scolarité — Projet Java EE (DEV9)

Application web **Java EE** complète de gestion d'un établissement scolaire : **Élèves**, **Chambres**, **Livres & historique d'emprunts**, **Unités de Valeur (UV)**, **Inscriptions & notes**, **Authentification par rôles (Session & Cookies)**, **Mode Cascade** et **Interface Administrateur**.

- Architecture détaillée : [ARCHITECTURE.md](ARCHITECTURE.md)
- Guide complet de mise en production : [DEPLOYMENT.md](DEPLOYMENT.md)

---

## Fonctionnalités principales

- **Élèves** : CRUD complet, recherche multicritères, filtre par chambre, tri, fiche complète (chambre, livres empruntés, UV suivies et moyenne générale calculée), renommage et suppression en cascade.
- **Chambres** : CRUD complet, gestion de la capacité et taux d'occupation, affectation / transfert / libération d'élèves sans dépassement de capacité ni double affectation, cascade `ON UPDATE CASCADE` / `ON DELETE SET NULL`.
- **Livres (Bibliothèque)** : CRUD complet, indicateur clair *Disponible* / *Emprunté*, emprunt atomique empêchant tout double emprunt simultané, retour, historique persistant des prêts (`livre_historique`).
- **Unités de Valeur (UV)** : CRUD complet (code, intitulé, volume horaire, crédits ECTS, capacité, responsable), liste des inscrits d'une UV et liens bidirectionnels avec les élèves.
- **Inscriptions (`Inscrit`)** : inscription élève-UV avec contrôle des doublons et de la capacité, saisie des notes /20, statuts (`INSCRIT`, `VALIDE`, `AJOURNE`, `ANNULE`), filtres combinés et annulation.
- **Sessions & Cookies** :
  - Connexion / inscription / déconnexion sécurisée (`HttpSession`, hachage PBKDF2-HMAC-SHA256, rotation d'ID de session, invalidation complète au logout, timeout 30 min).
  - Cookies `HttpOnly` + `SameSite=Strict` : mémorisation de l'identifiant (`ecole_remember_user`, 7 jours), date de dernière visite (`ecole_last_visit`, 30 jours) et préférence de densité d'affichage Standard / Compact (`ecole_density`, 30 jours).
- **Mode Cascade & Intégrité référentielle** :
  - Contraintes InnoDB `ON UPDATE CASCADE`, `ON DELETE CASCADE`, `ON DELETE SET NULL` combinées à la couche métier Java (`CascadeType`, `CascadeReport`).
  - Renommage de clé primaire propagé en cascade directement depuis l'interface, avec rapport détaillé du nombre d'entités impactées.
  - Page dédiée `/admin/cascade` affichant un audit d'intégrité en temps réel (0 orphelin, 0 surcapacité).
- **Interface Administrateur (`/admin`)** :
  - Tableau de bord généralisé sur l'ensemble des 6 tables, taux d'occupation, remplissage des UV, derniers mouvements de bibliothèque.
  - Gestion des comptes utilisateurs et des rôles (`ADMIN` / `USER`) avec protection du dernier administrateur actif.
  - Séparation stricte des droits (`AuthFilter` : redirection login pour anonymes, HTTP `403` pour les utilisateurs standards sur les routes admin).
  - Exports CSV protégés contre l'injection de formules pour toutes les entités.

---

## Démarrage rapide (Docker)

Prérequis : **Docker** et **Docker Compose** (ports `8080` et `8889` disponibles).

```bash
cp .env.example .env
# Renseigner DB_PASSWORD et DB_ROOT_PASSWORD dans .env
docker compose up -d --build --wait
```

Ouvrir **http://localhost:8080/student-web/** (démo Servlet : http://localhost:8080/servlet-demo/).

### Comptes de démonstration (environnement `dev`)

| Rôle | Identifiant | Mot de passe | Droits |
| --- | --- | --- | --- |
| **Administrateur** | `admin` | `Admin123!` | CRUD global, cascades, tableau de bord `/admin`, gestion des comptes, exports CSV |
| **Utilisateur standard** | `user` | `User123!` | Consultation, recherche, emprunt / retour de livres, préférences cookies (accès `/admin` interdit → 403) |

Pour arrêter sans perdre les données :
```bash
docker compose down
```

---

## Architecture & Organisation des sources

Dépendance stricte à sens unique : `student-web` → `student-core` (le cœur métier ne dépend d'aucune API Servlet).

- `student-core/src/main/java/com/s4m/jee/studentmanagement/`
  - `domain/` : `Student`, `Chambre`, `Livre`, `UV`, `Inscrit`, `EmpruntHistorique`, `User`, `Role`, `StudentDetail`, `DashboardStats`, `CascadeType`, `CascadeRule`, `CascadeReport`, `IntegrityAuditReport`.
  - `persistence/` : interfaces DAO (`GenericDao`, `StudentRepository`, `ChambreRepository`, `LivreRepository`, `UvRepository`, `InscritRepository`, `UserRepository`) et implémentations JDBC paramétrées (`Jdbc*Dao`, `StudentDao`, `IntegrityAuditDao`, `DatabaseConnection`, `DatabaseInitializer`).
  - `service/` : interfaces et implémentations métier (`StudentService`, `ChambreService`, `LivreService`, `UvService`, `InscritService`, `AuthService`, `DashboardService`, `ServiceRegistry`, `BusinessException`).
  - `security/` : `PasswordHasher` (PBKDF2WithHmacSHA256 + sel aléatoire + comparaison en temps constant).
  - `result/` : `OperationStatus`, `StudentResult`, `StudentListResult`.
- `student-web/src/main/java/com/s4m/jee/studentmanagement/web/`
  - `filter/` : `SecurityFilter` (CSP, en-têtes, CSRF, cookies) et `AuthFilter` (sessions, RBAC).
  - `controller/` : `AuthController`, `StudentController`, `ChambreController`, `LivreController`, `UvController`, `InscritController`, `AdminController`.
  - `listener/` : `AppBootstrapListener` (initialisation idempotente BDD + profil).
  - `util/` : `WebSupport` (PRG, flash, cookies, parsing).
- `student-web/src/main/webapp/` : pages JSP 100 % JSTL/EL (sans scriptlets ni JS inline), `WEB-INF/web.xml` avec pages d'erreurs `400/403/404/405/500`.
- `database/schema.sql` : schéma InnoDB complet avec clés étrangères cascade et jeu de données initial.

---

## Développement local, Packaging WAR, Javadoc et Tests

```bash
# Compiler les applications (JDK 17+)
bash scripts/app.sh build

# Générer les archives WAR déployables (.runtime/dist/student-web.war)
bash scripts/app.sh package

# Lancer Tomcat localement (avec .env configuré)
bash scripts/app.sh start

# Exécuter les tests unitaires (hors-ligne) + tests d'intégration JDBC & cascades
bash scripts/test.sh

# Générer la Javadoc complète sans avertissement
javadoc -quiet -Xdoclint:all -d .runtime/javadoc \
  -classpath Servers/apache-tomcat-9.0.123/lib/servlet-api.jar \
  @.runtime/sources.txt @.runtime/demo-sources.txt
```

Pour la mise en production (Docker `compose.prod.yaml`, WAR Tomcat, reverse proxy Nginx TLS, sauvegardes), consulter **[DEPLOYMENT.md](DEPLOYMENT.md)**.
