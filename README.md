# Notavis

Application Spring Boot de **collecte et de suivi des retours utilisateurs** (feedbacks) sur des bibliothèques et leur documentation.

Les applications consommatrices envoient un avis via une API REST publique (note des composants, note de la documentation, commentaire, ticket Jira). Le dossier [`front/`](front/README.md) fournit un formulaire d'avis Angular prêt à intégrer pour cela. Une interface web d'administration (Thymeleaf), protégée par authentification, présente un tableau de bord statistique, la liste des avis, des exports CSV/JSON et la gestion des comptes utilisateurs.

> Application déployée : https://notavis-laureline-dev.apps.rm2.thpm.p1.openshiftapps.com/notavis/login (Red Hat Developer Sandbox, mise à jour par la CI à chaque push sur `main`, voir [CI/CD](#cicd)).

> Anciennement **Outil Feedback**. Le préfixe d'URL `/feedback` est devenu `/notavis`, sauf pour les deux endpoints REST des feedbacks, `POST /feedback/addFeedback` et `GET /feedback/all`, qui ne changent pas : les applications consommatrices n'ont rien à modifier.

---

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Stack technique](#stack-technique)
- [Structure du projet](#structure-du-projet)
- [Modèle de données](#modèle-de-données)
- [Prérequis](#prérequis)
- [Configuration et profils](#configuration-et-profils)
- [Build et lancement](#build-et-lancement)
- [Formulaire d'avis (front Angular)](#formulaire-davis-front-angular)
- [Endpoints](#endpoints)
- [Sécurité](#sécurité)
- [Tests](#tests)
- [Logs](#logs)
- [CI/CD](#cicd)

---

## Fonctionnalités

- **Dépôt d'un feedback** (endpoint public, sans session) : bibliothèque, note composants (1–5), note documentation (1–5), commentaire (1000 caractères max), application utilisatrice (optionnelle), identifiant de ticket Jira.
- **Tableau de bord** : moyennes mensuelles des notes composants et documentation, nombre d'avis par mois et par bibliothèque, derniers commentaires.
- **Liste des avis** avec **export** CSV ou JSON, et export complet du tableau de bord (CSV / JSON).
- **Gestion des utilisateurs** : création de comptes, rôles `ADMIN` / `USER`, changement de mot de passe, changement forcé par un administrateur.
- **Changement de mot de passe obligatoire à la première connexion** (et après un changement forcé).
- **Migration automatique au démarrage** des mots de passe stockés en clair vers BCrypt, et attribution du rôle `USER` aux comptes sans rôle.
- **Documentation OpenAPI / Swagger UI** générée par springdoc.

## Stack technique

| Domaine | Technologie |
|---|---|
| Langage | Java 25 |
| Framework | Spring Boot 4.2.0 (`spring-boot-starter-parent`) |
| Web | Spring MVC, Thymeleaf (+ `thymeleaf-extras-springsecurity6`), Bootstrap |
| Sécurité | Spring Security (form login, BCrypt, CSRF par cookie), JWT (`java-jwt`, `jjwt`) |
| Persistance | Spring Data JPA / Hibernate, MySQL (`mysql-connector-j`), H2 (profil test) |
| Mapping / validation | ModelMapper, Lombok, Bean Validation |
| Export | Apache Commons CSV, Jackson 2 |
| Documentation API | springdoc-openapi (Swagger UI) |
| Tests | JUnit 6, Mockito, Spring Boot Test, Spring Security Test, Karate 1.5.2 |
| Qualité | JaCoCo, SonarQube Cloud, Semgrep, Trivy |
| Logs | Logback, `logstash-logback-encoder` |

## Structure du projet

```
notavis/
├── pom.xml                         # POM parent (packaging pom, dépendances communes, plugins)
├── mvnw, mvnw.cmd                  # Maven Wrapper (Linux/macOS, Windows)
├── .mvn/wrapper/                   # version de Maven utilisée par le wrapper
├── .github/workflows/              # ci-cd.yml (pipeline) et migrations.yml (bot de migrations), voir CI/CD
├── .java-version                   # JDK de build et de test des workflows
├── Dockerfile                      # image d'exécution de l'API (déploiement OpenShift)
├── openshift/                      # manifestes OpenShift (MySQL, ConfigMap, Deployment, Service, Route)
├── front/                          # Formulaire d'avis Angular (voir front/README.md), hors build Maven
└── rest/                           # Module applicatif (artifactId notavis-rest)
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/fr/digital/notavis/      # package Java : fr.digital.notavis
        │   │   ├── FeedbackApplication.java        # point d'entrée Spring Boot
        │   │   ├── api/          # interfaces REST annotées OpenAPI (FeedbackApi, UtilisateurApi, ExportApi)
        │   │   ├── controller/   # contrôleurs REST et vues Thymeleaf (ViewController)
        │   │   ├── service/      # logique métier (feedbacks, utilisateurs, rôles, migration des mots de passe)
        │   │   ├── dao/          # repositories Spring Data JPA
        │   │   ├── model/        # entités JPA (Feedback, Utilisateur, Role, UtilisateurRole, RoleName)
        │   │   ├── dto/          # objets d'échange (création, affichage, statistiques, changement de mot de passe)
        │   │   ├── config/       # configuration Spring, sécurité, CSRF, H2, filtre de sécurité du profil test
        │   │   │   └── security/ # handler de succès d'authentification, filtres (mot de passe obligatoire, en-têtes)
        │   │   ├── exception/    # exceptions métier et GlobalExceptionHandler
        │   │   └── logger/       # LoggerWrapper
        │   └── resources/
        │       ├── application-dev.properties
        │       ├── application-test.properties
        │       ├── logback-spring.xml, logback-dev.xml, logback-container.xml
        │       ├── templates/    # pages Thymeleaf (login, dashboard, avis, utilisateurs, changement de code…)
        │       └── static/       # CSS, JS (Bootstrap), images
        └── test/
            ├── java/fr/digital/notavis/
            │   ├── unit/         # tests unitaires (model, dto, dao, service, controller, config, exception, logger)
            │   ├── integration/  # ApiTestRunner : lance les scénarios Karate sur l'application démarrée
            │   └── utils/        # JwtTestForge (génération de JWT de test)
            └── resources/
                ├── features/     # scénarios Karate (auth, feedback, utilisateurs, rôles, sécurité, CORS)
                ├── data.sql      # jeu de données H2 du profil test (comptes et feedbacks de démonstration)
                ├── karate-config.js
                └── logback-test.xml
```

## Modèle de données

| Table | Description | Champs principaux |
|---|---|---|
| `Feedback` | Un avis déposé | `idFeedback`, `librairie`, `noteComposants` (1–5), `noteDocumentation` (1–5), `commentaire`, `applicationUtilisatrice`, `idTicketJira`, `dateAjout` (renseignée par le serveur) |
| `Utilisateur` | Compte d'accès à l'interface | `idUtilisateur`, `username`, `code` (hash BCrypt), `must_change_password` |
| `Role` | Rôles disponibles | `idRole`, `name` (`ADMIN` / `USER`), `description` |
| `Utilisateur_role` | Association utilisateur ↔ rôle | `id_utilisateur`, `id_role` |

Les rôles `ADMIN` et `USER` sont créés automatiquement au démarrage (`RoleService`). Le schéma est géré par Hibernate (`ddl-auto=update` en dev, `create-drop` en test).

## Prérequis

- **JDK 25** (la CI lit cette version dans [`.java-version`](.java-version))
- **Maven** : inutile de l'installer, le Maven Wrapper du dépôt télécharge Maven 3.10.2 au premier lancement (voir [Build et lancement](#build-et-lancement)).
- **MySQL** pour le profil `dev` uniquement, installé sur le poste ou lancé avec Docker (voir [Base MySQL avec Docker](#base-mysql-avec-docker)). Le profil `test` utilise une base H2 en mémoire et ne demande aucune installation.
- **Node.js** (22 à partir de 22.22.3, 24 à partir de 24.15.0, ou 26 et ultérieur) et npm, pour le formulaire d'avis Angular (`front/`) uniquement.

Toutes les dépendances viennent de Maven Central (et du registre npm pour `front/`) : aucun dépôt privé n'est nécessaire.

## Configuration et profils

Il n'y a pas de `application.properties` commun : le profil Spring doit être activé explicitement.

| Profil Spring | Fichier | Base de données | Port | Particularités |
|---|---|---|---|---|
| `dev` | `application-dev.properties` | MySQL (`ddl-auto=update`) | `8081` | Connexion MySQL réglable par variables d'environnement, JSON encapsulé dans une clé racine (`wrap-root-value`) |
| `test` | `application-test.properties` | H2 en mémoire `testdb` (`create-drop`) | `8080` par défaut | Console H2 sur `/h2-console`, CSRF désactivé, HTTP Basic activé, contexte utilisateur simulé par `DevSecurityFilter` |

Chaque profil importe en option un fichier `security-dev.properties` / `security-test.properties`, s'il est présent sur le classpath. Il sert à surcharger localement des valeurs sensibles et est ignoré par Git.

Variables d'environnement reconnues :

| Variable | Défaut | Rôle |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/notavis?createDatabaseIfNotExist=true` | URL JDBC du profil `dev` |
| `DB_USERNAME` | `feedback` | Utilisateur de la base du profil `dev` |
| `DB_PASSWORD` | *(vide)* | Mot de passe de la base du profil `dev` |
| `LOGGING_PATH` | `/tmp/logs` | Dossier des fichiers de logs de `logback-container.xml` |

Les profils Maven `dev`, `test` et `container` (actif par défaut) du module `rest` pilotent le filtrage des ressources. Le profil `container` exclut du livrable les fichiers `application-*.properties`, `logback-*.xml` et `security*.properties` : la configuration est alors fournie au lancement, par exemple avec `--spring.config.additional-location` et `--logging.config`.

Propriété applicative :

| Propriété | Rôle |
|---|---|
| `app.utilisateur.change-code-first-login-path` | Chemin de la page de changement de mot de passe à la première connexion |

## Build et lancement

Le build passe par le **Maven Wrapper** : `./mvnw` sous Linux et macOS, `mvnw.cmd` sous Windows. Il télécharge la version de Maven fixée dans `.mvn/wrapper/maven-wrapper.properties` (3.10.2) dans `~/.m2/wrapper`, puis l'utilise. Les exemples ci-dessous utilisent `./mvnw` ; sous Windows, remplacez-le par `mvnw.cmd` (ou `..\mvnw.cmd` depuis `rest/`). Un Maven installé sur le poste (`mvn`) fonctionne aussi.

> **Erreur `PKIX path building failed`** : un antivirus ou un proxy d'entreprise qui inspecte le trafic HTTPS remplace les certificats des dépôts Maven par le sien, inconnu de Java. Sous Windows, faites utiliser à Java le magasin de certificats du système en définissant la variable d'environnement `MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT`.

Depuis la racine du dépôt :

```bash
# Compilation, tests unitaires et tests d'intégration Karate
./mvnw clean verify
```

Pour lancer l'application, placez-vous dans le module `rest/`. Faites un `clean` quand vous changez de profil Maven : des fichiers d'un profil précédent peuvent rester dans `target/classes`, par exemple `logback-test.xml`, que Logback charge en priorité.

```bash
cd rest

# Profil test : H2 en mémoire, port 8080, comptes de démonstration (voir ci-dessous)
../mvnw clean spring-boot:test-run -P test -Dspring-boot.run.profiles=test

# Profil dev : MySQL, port 8081
DB_URL='jdbc:mysql://localhost:3306/notavis' DB_USERNAME=feedback DB_PASSWORD=secret \
  ../mvnw clean spring-boot:run -P dev -Dspring-boot.run.profiles=dev
```

`spring-boot:test-run` lance l'application avec le classpath de test, ce qui charge `src/test/resources/data.sql`. Avec `spring-boot:run`, la base H2 du profil `test` démarre vide.

### Base MySQL avec Docker

Le profil `dev` a besoin d'un serveur MySQL sur `localhost:3306`. Sans lui, le démarrage échoue avec `Unable to determine Dialect without JDBC metadata` : Hibernate n'arrive pas à se connecter à la base. Si MySQL n'est pas installé sur le poste, lancez-le dans un conteneur (Docker Desktop doit être démarré) :

```bash
docker run -d --name notavis-mysql -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=notavis \
  -e MYSQL_USER=feedback \
  -e MYSQL_PASSWORD=secret \
  mysql:8
```

Le conteneur crée la base `notavis` et l'utilisateur `feedback` / `secret` utilisés par la commande du profil `dev` ci-dessus. MySQL met une dizaine de secondes à être prêt après le premier lancement. Ensuite :

```bash
docker start notavis-mysql   # redémarrer la base (les données sont conservées)
docker stop notavis-mysql    # l'arrêter
```

Les données restent dans le conteneur tant qu'il n'est pas supprimé (`docker rm`).

Le plugin Spring Boot produit un JAR exécutable avec le classifier `exec`. Construisez-le avec le profil Maven `dev` pour y inclure `application-dev.properties` :

```bash
./mvnw clean package -P dev -DskipTests
java -jar rest/target/notavis-rest-1.4.0-SNAPSHOT-exec.jar --spring.profiles.active=dev
```

Pour un déploiement dans un Tomcat externe, il faut configurer le module `rest` pour produire un WAR et utiliser Tomcat 11 (Jakarta Servlet 6.1). Voir le [guide de déploiement de Spring Boot](https://docs.spring.io/spring-boot/4.2/how-to/deployment/traditional-deployment.html).

Une fois l'application démarrée (port 8080 en profil `test`, 8081 en profil `dev`) :

- Connexion : `http://localhost:8081/notavis/login`
- Swagger UI : `http://localhost:8081/swagger-ui.html` (authentification requise)
- Console H2 (profil `test`) : `http://localhost:8080/h2-console`

## Formulaire d'avis (front Angular)

Le dossier `front/` contient un formulaire « Laissez votre avis » en Angular 22, à intégrer dans les applications consommatrices. C'est une fenêtre modale avec deux notes en étoiles (composants → `noteComposants`, site → `noteDocumentation`) et un commentaire, envoyés à `POST /feedback/addFeedback`. Il ne fait pas partie du build Maven.

```bash
# API en profil test (port 8080), depuis rest/
../mvnw clean spring-boot:test-run -P test -Dspring-boot.run.profiles=test

# Front (port 4200), depuis front/
npm install
npm start           # http://localhost:4200, API en profil test (port 8080)
npm run start:dev   # http://localhost:4200, API en profil dev (port 8081)
npm test            # tests unitaires (Vitest)
npm run e2e         # tests d'intégration (Playwright), voir ci-dessous
```

En développement, le serveur Angular relaie les appels `/feedback/**` vers l'API : `npm start` vise `http://localhost:8080` (`front/proxy.conf.json`), `npm run start:dev` vise `http://localhost:8081` (`front/proxy.conf.dev.json`). Si l'API ne tourne pas sur le port visé, l'envoi d'un avis échoue avec `502 Bad Gateway`. Le front peut aussi appeler l'API directement : l'origine `http://localhost:4200` est autorisée en CORS (voir [Sécurité](#sécurité)).

Intégration du composant, entrées et sorties, comportement : voir [`front/README.md`](front/README.md).

### Comptes utilisateurs

**Profil `test`** : `data.sql` crée deux comptes de démonstration et deux feedbacks.

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `password` | `ADMIN` |
| `user1` | `password` | `USER` |

**Profil `dev`** : aucun compte n'est fourni, et la création de compte via l'API nécessite d'être authentifié. Pour initialiser un premier compte, insérez-le directement en base avec un mot de passe en clair et `must_change_password = true`. Au démarrage, `PasswordMigrationService` le hache en BCrypt, et l'utilisateur devra le changer à sa première connexion. `RoleService` lui attribue le rôle `USER`. Le rôle `ADMIN` s'ajoute dans la table `Utilisateur_role`.

## Endpoints

Les endpoints applicatifs sont préfixés par `/notavis`, sauf les deux endpoints REST des feedbacks, conservés sous `/feedback` : `POST /feedback/addFeedback` et `GET /feedback/all`.

### Feedbacks

| Méthode | Chemin | Accès | Description |
|---|---|---|---|
| `POST` | `/feedback/addFeedback` | **Public** (sans session ni CSRF) | Enregistre un feedback → `201 Created` |
| `GET` | `/feedback/all` | `ADMIN`, `USER` | Liste de tous les feedbacks (JSON) |

Exemple de dépôt d'un avis :

```bash
curl -X POST http://localhost:8081/feedback/addFeedback \
  -H "Content-Type: application/json" \
  -d '{
        "librairie": "ma-librairie",
        "noteComposants": 4,
        "noteDocumentation": 3,
        "commentaire": "Documentation à compléter sur la configuration",
        "applicationUtilisatrice": "mon-application",
        "idTicketJira": "PROJ-123"
      }'
```

Règles de validation : `librairie` et `commentaire` obligatoires, `commentaire` ≤ 1000 caractères, notes entre 1 et 5, `applicationUtilisatrice` optionnelle mais non composée uniquement d'espaces. Une violation renvoie `400 Bad Request`.

### Utilisateurs (`/notavis/utilisateurs`)

| Méthode | Chemin | Accès | Description |
|---|---|---|---|
| `GET` | `/all` | `ADMIN`, `USER` | Liste des utilisateurs |
| `POST` | `/save` | Authentifié | Crée un utilisateur (`username` de 3 à 50 caractères, `code`) |
| `POST` | `/authenticate` | Authentifié | Vérifie des identifiants |
| `PUT` | `/{userId}/code` | Authentifié | Met à jour le mot de passe d'un utilisateur |
| `PUT` | `/change-code` | Authentifié | Change le mot de passe de l'utilisateur courant (`oldCode`, `newCode`) |
| `GET` | `/current/must-change-code` | Authentifié | Indique si l'utilisateur courant doit changer son mot de passe |
| `PUT` | `/{userId}/force-code-change` | `ADMIN` | Oblige un utilisateur à changer son mot de passe |
| `POST` | `/{userId}/change-code` | Authentifié | Soumission du formulaire de changement de mot de passe |
| `GET` / `POST` | `/change-code-first-login` | Authentifié | Page et formulaire de changement de mot de passe à la première connexion |

### Exports

| Méthode | Chemin | Description |
|---|---|---|
| `GET` | `/notavis/export/csv` | Feedbacks au format CSV |
| `GET` | `/notavis/export/json` | Feedbacks au format JSON |
| `GET` | `/notavis/export/dashboard/csv` | Tableau de bord complet (feedbacks, moyennes, comptages) en CSV |
| `GET` | `/notavis/export/dashboard/json` | Tableau de bord complet en JSON (`DashboardDTO`) |

### Pages web (Thymeleaf)

| Chemin | Page |
|---|---|
| `/notavis/login` | Connexion |
| `/notavis/dashboard` | Tableau de bord (page d'accueil après connexion) |
| `/notavis/feedback/all` | Liste des avis et exports |
| `/notavis/utilisateurs/all` | Gestion des utilisateurs (un `ADMIN` voit tous les comptes, un `USER` uniquement le sien) |
| `/notavis/utilisateurs/change-code?id=…` | Changement de mot de passe |
| `/notavis/logout` | Déconnexion |

## Sécurité

- **Authentification** par formulaire (Spring Security), mots de passe hachés en **BCrypt**. Dans `UtilisateurService`, les mots de passe sont manipulés en `char[]` et effacés de la mémoire après usage.
- **Rôles** `ADMIN` / `USER` (`ROLE_ADMIN`, `ROLE_USER`) ; les routes `/notavis/admin/**` et le changement forcé de mot de passe sont réservés à `ADMIN`.
- **Mot de passe obligatoire** : `CustomAuthenticationSuccessHandler` redirige vers la page de changement si `must_change_password` est vrai, et `MustChangePasswordFilter` bloque toute autre navigation (redirection pour les `GET`, `403` JSON pour les autres méthodes).
- **CSRF** (`CsrfSecurityConfig`) : jeton dans le cookie `XSRF-TOKEN` (lisible en JavaScript, à renvoyer dans l'en-tête `X-XSRF-TOKEN`), exigé sur les `POST`/`PUT`/`DELETE`/`PATCH`, sauf `/feedback/addFeedback` et `/notavis/stepup/**`. Désactivé en profil `test`.
- **En-têtes** : HSTS (1 an, sous-domaines inclus), `X-Frame-Options: DENY` ; `SecurityPolicyFilter` ajoute une Content-Security-Policy, `X-Content-Type-Options`, `Referrer-Policy`, etc.
- **CORS** restreint à `/notavis/**`, `/feedback/addFeedback` et `/feedback/all` (méthodes `GET`, `POST`, `PUT`, `OPTIONS`), appliqué dans tous les profils. Seule l'origine `http://localhost:4200` (serveur de développement du front Angular) est autorisée, via `ALLOWED_ORIGINS` dans `AppConfig`. Une autre origine reçoit `403` au pré-vol. Pour déployer le front ailleurs, ajoutez son origine exacte à cette liste.
- **Prévention** du mass assignment (copie des champs sur liste blanche dans `FeedbackService`) et du log forging (nettoyage des données avant journalisation).
- **Profil `test`** : `TestSecurityConfig` active HTTP Basic (utilisé par Karate) et la console H2, et applique la même politique CORS que les autres profils ; `DevSecurityFilter` (un `OncePerRequestFilter` Spring) construit un contexte utilisateur simulé (`UserEnvironment`) à partir de l'en-tête `User-Context` (`<userId>;<codeEtablissement>`), à défaut de `ProspectUserId`, puis de valeurs par défaut. Il le stocke comme attribut de la requête. Aucun JWT n'est vérifié.

## Tests

### Tests unitaires

Les tests unitaires (761 tests, dans `rest/src/test/java/.../unit`) couvrent les modèles, DTO, DAO, services, contrôleurs, configuration de sécurité, exceptions et logger. Ils sont exécutés par Surefire, qui exclut le tag JUnit `integration`.

```bash
./mvnw test
```

### Tests d'intégration (Karate)

`ApiTestRunner` (tag `integration`) démarre l'application en profil `test` sur un port aléatoire, puis exécute les 17 scénarios Karate de `src/test/resources/features` (hors tag `@ignore`). Il est lancé par Failsafe pendant la phase `verify`. Les scénarios s'appuient sur les comptes et feedbacks de `data.sql`.

| Feature | Contenu |
|---|---|
| `auth.feature` | Préparation des identifiants HTTP Basic (appelée par les autres features) |
| `feedback.feature` | Lecture des feedbacks, création valide et cas de rejet (400) |
| `utilisateurs.feature` | Liste, authentification, rejet d'un `username` trop long |
| `role.feature` | Contrôle d'accès aux endpoints protégés selon le rôle |
| `securite-jwt-failles.feature` | Rejet des requêtes sans session ou avec un cookie de session invalide |
| `cors.feature` | Pré-vol CORS accepté depuis `http://localhost:4200`, refusé (403) depuis une autre origine |

```bash
# Tests unitaires + tests d'intégration
./mvnw verify

# Ignorer l'une ou l'autre des familles de tests
./mvnw verify -DskipUTs=true
./mvnw verify -DskipITs=true
```

L'environnement Karate se choisit avec `-Dkarate.env` (`local` par défaut ; `dev`, `rec_moe`, `rec_moa` sont prévus dans `karate-config.js` mais leurs URL restent à renseigner). Les scénarios sont écrits pour des réponses JSON non encapsulées : ils doivent cibler une application en profil `test`, pas `dev`.

La couverture est mesurée par JaCoCo (rapport généré en phase `verify`).

### Tests du front Angular

Les tests du formulaire d'avis se lancent à part, depuis `front/` :

- `npm test` : tests unitaires (Vitest) ;
- `npm run e2e` : tests d'intégration (Playwright, Chromium). Ils pilotent le formulaire dans un vrai navigateur, contre l'API en profil `test`, et vérifient avec `GET /feedback/all` que l'avis est bien enregistré. Détails dans [`front/README.md`](front/README.md#tests-dintégration-playwright).

## Logs

| Fichier | Usage |
|---|---|
| `logback-spring.xml` | Configuration principale : inclut `logback-<profil Maven>.xml` |
| `logback-dev.xml` | Profil dev : sortie console |
| `logback-container.xml` | Exécution conteneurisée : console, fichier JSON (encodeur Logstash) et fichier dédié au logger de sécurité `loggerSecu`, avec rotation, dans `${LOGGING_PATH:-/tmp/logs}` |
| `logback-test.xml` | Tests : sortie console |

## CI/CD

Le workflow GitHub Actions [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml) s'exécute sur chaque pull request vers `main`, sur chaque push sur `main` et à la demande (`workflow_dispatch`). Il ne demande que des services gratuits : Semgrep et Trivy tournent dans le pipeline sans compte, l'analyse de qualité utilise SonarQube Cloud et le déploiement vise le Red Hat Developer Sandbox.

| Job | Dépend de | Contenu |
|---|---|---|
| Tests unitaires (back) | — | `./mvnw verify -DskipITs=true` : Surefire, rapport JaCoCo et JAR exécutable (publiés comme artefacts) |
| Tests unitaires (front) | — | `npm ci --ignore-scripts`, `npm test -- --watch=false` (Vitest) et `npm run build` dans `front/` |
| Tests d'intégration (front, Playwright) | Tests unitaires (front) | Chromium installé par `./node_modules/.bin/playwright install --with-deps chromium` (binaire installé par `npm ci`, sans `npx`) et mis en cache par version de Playwright (en cas de cache, seules les dépendances système sont installées) puis `npm run e2e` dans `front/` : Playwright démarre l'API en profil `test` et le front, puis joue les scénarios du formulaire d'avis (rapport HTML et traces publiés comme artefacts) |
| Tests d'intégration | Tests unitaires (back) | `./mvnw verify -DskipUTs=true` : Failsafe et scénarios Karate (rapports publiés comme artefacts) |
| Analyse du code (Semgrep) | — | SAST avec les règles publiques `p/java`, `p/typescript`, `p/owasp-top-ten` et `p/secrets` (hors tests et bibliothèques statiques) ; échoue sur un résultat de sévérité `ERROR`. Rapport SARIF publié comme artefact |
| Analyse Trivy (dépendances, configuration, secrets) | — | Vulnérabilités des dépendances Maven et npm (échec si haute ou critique avec correctif), erreurs de configuration du `Dockerfile` et des manifestes `openshift/`, et secrets en clair dans le dépôt ; échoue sur un résultat de sévérité haute ou critique |
| SonarQube Cloud | Tests unitaires (back) | Analyse Maven (`sonar:sonar`) à partir des classes et de la couverture JaCoCo du job de tests, en attendant la quality gate |
| Déploiement OpenShift | tous les autres | Push sur `main` uniquement : image construite à partir du JAR testé et analysée par Trivy, publiée sur GHCR (`ghcr.io/<owner>/notavis:<sha>`), puis déploiement de MySQL et de l'application (manifestes de [`openshift/`](openshift)) et attente du rollout |

Les actions tierces sont épinglées sur un SHA de commit, comme le demande SonarQube Cloud. Le job de déploiement utilise l'environnement GitHub `production` : on peut y exiger une approbation manuelle (*Settings → Environments*). Le JDK des jobs est lu dans [`.java-version`](.java-version).

### Migrations automatiques

Le workflow [`.github/workflows/migrations.yml`](.github/workflows/migrations.yml) cherche chaque lundi (ou à la demande, pour une migration ou toutes) la version suivante de Java, de Spring Boot et d'Angular, puis migre, vérifie et ouvre une pull request pour chacune, l'une après l'autre :

| Migration | Version visée | Outil | Vérification |
|---|---|---|---|
| Java | LTS suivante (17 → 21 → 25…) ; `.java-version` et l'image du `Dockerfile` suivent si besoin | recettes `UpgradeToJava<N>` d'OpenRewrite | `./mvnw -B -ntp verify` |
| Spring Boot | version mineure ou majeure suivante, au dernier correctif | recettes `UpgradeSpringBoot_<x_y>` d'OpenRewrite | `./mvnw -B -ntp verify` |
| Angular | version majeure suivante | `ng update` | tests Vitest, build et tests Playwright dans `front/` |

Si la vérification réussit, le bot fusionne la PR, relance `ci-cd.yml` sur `main` puis se relance pour la version suivante. Sinon, la PR reste en brouillon avec la fin du journal. Tant que la branche `migration/<java|spring-boot|angular>-<version>` existe, cette migration n'est pas relancée : supprimer la branche pour la refaire. Le bot demande l'option *Settings → Actions → General → Workflow permissions → Allow GitHub Actions to create and approve pull requests*.

### Application déployée

| | |
|---|---|
| Interface d'administration | https://notavis-laureline-dev.apps.rm2.thpm.p1.openshiftapps.com/notavis/login |
| API d'envoi d'un avis | `POST https://notavis-laureline-dev.apps.rm2.thpm.p1.openshiftapps.com/feedback/addFeedback` |
| Hébergement | Red Hat Developer Sandbox, namespace `laureline-dev` |

Si l'application ne répond pas, ses pods ont probablement été arrêtés par le Sandbox (voir ci-dessous pour les relancer).

### SonarQube Cloud (une seule fois)

1. Se connecter sur [sonarcloud.io](https://sonarcloud.io) avec son compte GitHub, créer une organisation liée à son compte GitHub, puis importer le dépôt `notavis` (l'offre gratuite accepte les dépôts privés dans la limite de lignes de code de l'offre).
2. Dans le projet, *Administration → Analysis Method* : désactiver l'analyse automatique, l'analyse étant faite par la CI.
3. Générer un jeton (*My Account → Security*).

### Red Hat Developer Sandbox (une seule fois)

Le [Developer Sandbox](https://developers.redhat.com/developer-sandbox) est un OpenShift gratuit (compte Red Hat) : un namespace imposé (`<utilisateur>-dev`), des ressources limitées, un accès à renouveler tous les 30 jours, et des pods arrêtés automatiquement après 12 heures (relancer avec `oc scale deployment/notavis-mysql deployment/notavis --replicas=1`, ou par un nouveau déploiement).

Depuis la console web, *menu utilisateur → Copy login command* donne la commande `oc login` ; la CLI `oc` se télécharge depuis *? → Command Line Tools*. Ensuite :

```bash
# Identifiants de la base : utilisés par MySQL (openshift/mysql.yaml) et par l'application
oc create secret generic notavis-db \
  --from-literal=DB_URL='jdbc:mysql://notavis-mysql:3306/notavis' \
  --from-literal=DB_USERNAME='notavis' \
  --from-literal=DB_PASSWORD='<mot de passe>' \
  --from-literal=MYSQL_ROOT_PASSWORD='<mot de passe root>'

# Le package GHCR d'un dépôt privé est privé : secret de pull lié au compte de service default
oc create secret docker-registry ghcr-pull --docker-server=ghcr.io \
  --docker-username='<utilisateur GitHub>' --docker-password='<PAT classique avec le scope read:packages>'
oc secrets link default ghcr-pull --for=pull

# Compte de service utilisé par la CI, avec un jeton sans expiration (il va dans OPENSHIFT_TOKEN)
oc create serviceaccount github-actions
oc policy add-role-to-user edit -z github-actions
oc apply -f - <<'YAML'
apiVersion: v1
kind: Secret
metadata:
  name: github-actions-token
  annotations:
    kubernetes.io/service-account.name: github-actions
type: kubernetes.io/service-account-token
YAML
oc get secret github-actions-token -o jsonpath='{.data.token}' | base64 -d
```

Après le premier déploiement, la base est vide : créez le premier compte administrateur comme en profil `dev` (voir [Comptes utilisateurs](#comptes-utilisateurs)), en vous connectant à MySQL avec `oc rsh deployment/notavis-mysql`, puis redémarrez l'application (`oc rollout restart deployment/notavis`) pour que `PasswordMigrationService` hache le mot de passe.

### Secrets et variables GitHub

À créer dans *Settings → Secrets and variables → Actions* (ou avec `gh secret set` / `gh variable set`) :

| Nom | Type | Valeur |
|---|---|---|
| `SONAR_TOKEN` | secret | Jeton SonarQube Cloud |
| `SONAR_ORGANIZATION` | variable | Clé de l'organisation SonarQube Cloud |
| `SONAR_PROJECT_KEY` | variable (facultative) | Clé du projet, si elle diffère de `<organisation>_notavis` |
| `OPENSHIFT_SERVER` | secret | URL de l'API du cluster (`--server` de la commande de connexion) |
| `OPENSHIFT_TOKEN` | secret | Jeton du compte de service `github-actions` |
| `OPENSHIFT_NAMESPACE` | secret | Namespace du Sandbox (`<utilisateur>-dev`) |

La publication sur GHCR utilise le `GITHUB_TOKEN` du workflow. Tant que `SONAR_TOKEN` ou `SONAR_ORGANIZATION` manque, le job SonarQube Cloud n'exécute pas l'analyse : il réussit avec un avertissement visible dans le résumé de l'exécution.

### Image et manifestes

- [`Dockerfile`](Dockerfile) : image `eclipse-temurin:25-jre` contenant le JAR `-exec` et `logback-container.xml`, compatible avec l'UID arbitraire d'OpenShift. Le profil Maven `container` excluant du JAR les fichiers `application-*.properties` et `logback-*.xml`, l'application lit sa configuration dans `/app/config/` et ses logs sont configurés par `/app/logback.xml`.
- [`openshift/mysql.yaml`](openshift/mysql.yaml) : base MySQL 8 du namespace (image `quay.io/sclorg/mysql-80-c9s`, prévue pour OpenShift), volume persistant de 1 Gi, service `notavis-mysql:3306`, contexte de sécurité restreint (lecture seule sauf les données, `/var/lib/mysql`, `/etc/my.cnf.d`, `/tmp` et `/var/tmp`). Identifiants lus dans le secret `notavis-db` ; la CI l'applique et attend qu'elle soit prête avant de déployer l'application.
- [`openshift/configmap.yaml`](openshift/configmap.yaml) : `application.properties` de l'application déployée (MySQL via le secret `notavis-db`, `ddl-auto=update`, console H2 désactivée).
- [`openshift/deployment.yaml`](openshift/deployment.yaml) : un réplica, configuration montée depuis la ConfigMap, contexte de sécurité restreint (non root, sans capacités, système de fichiers en lecture seule sauf `/tmp`), sondes TCP sur le port 8080 (les endpoints `/actuator` sont soumis à l'authentification).
- [`openshift/service.yaml`](openshift/service.yaml) et [`openshift/route.yaml`](openshift/route.yaml) : exposition HTTPS (TLS terminé au routeur, HTTP redirigé).

Construire et lancer l'image en local :

```bash
./mvnw package -DskipTests
docker build -t notavis .
docker run --rm -p 8080:8080 -v "$PWD/config-local:/app/config" \
  -e DB_URL=... -e DB_USERNAME=... -e DB_PASSWORD=... notavis
```

où `config-local/application.properties` reprend le contenu de la ConfigMap.
