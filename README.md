# Outil Feedback

Application Spring Boot de **collecte et de suivi des retours utilisateurs** (feedbacks) sur des librairies et leur documentation.

Les applications consommatrices envoient un avis via une API REST publique (note de la librairie, note de la documentation, commentaire, ticket Jira). Une interface web d'administration (Thymeleaf), protégée par authentification, présente un tableau de bord statistique, la liste des avis, des exports CSV/JSON et la gestion des comptes utilisateurs.

---

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Stack technique](#stack-technique)
- [Structure du projet](#structure-du-projet)
- [Modèle de données](#modèle-de-données)
- [Prérequis](#prérequis)
- [Configuration et profils](#configuration-et-profils)
- [Build et lancement](#build-et-lancement)
- [Endpoints](#endpoints)
- [Sécurité](#sécurité)
- [Tests](#tests)
- [Logs](#logs)
- [Points d'attention sur l'état du dépôt](#points-dattention-sur-létat-du-dépôt)

---

## Fonctionnalités

- **Dépôt d'un feedback** (endpoint public, sans session) : librairie, note librairie (0–5), note documentation (0–5), commentaire (1000 caractères max), application utilisatrice (optionnelle), identifiant de ticket Jira.
- **Tableau de bord** : moyennes mensuelles des notes librairie et documentation, nombre d'avis par mois et par librairie, derniers commentaires.
- **Liste des avis** avec **export** CSV ou JSON, et export complet du tableau de bord (CSV / JSON).
- **Gestion des utilisateurs** : création de comptes, rôles `ADMIN` / `USER`, changement de mot de passe, changement forcé par un administrateur.
- **Changement de mot de passe obligatoire à la première connexion** (et après un changement forcé).
- **Migration automatique au démarrage** des mots de passe stockés en clair vers BCrypt, et attribution du rôle `USER` aux comptes sans rôle.
- **Documentation OpenAPI / Swagger UI** générée par springdoc.

## Stack technique

| Domaine | Technologie |
|---|---|
| Langage | Java 17 |
| Framework | Spring Boot (POM corporate `fr.bpce.b3c:pom-corporate-springboot` 4.1.2, BOM du socle B3C `socle-main`) |
| Web | Spring MVC, Thymeleaf (+ `thymeleaf-extras-springsecurity6`), Bootstrap |
| Sécurité | Spring Security (form login, BCrypt, CSRF par cookie), JWT (`java-jwt`, `jjwt`) |
| Persistance | Spring Data JPA / Hibernate, MySQL (`mysql-connector-j`), H2 (profil test) |
| Mapping / validation | ModelMapper, MapStruct, Lombok, Bean Validation |
| Export | Apache Commons CSV, Jackson |
| Documentation API | springdoc-openapi (Swagger UI) |
| Tests | JUnit 5, Mockito, Spring Boot Test, Spring Security Test, Karate 1.4.1 |
| Qualité | JaCoCo, Sonar, OpenRewrite (recette `MigrationFromDigitalToB3C`) |
| Logs | Logback, `logstash-logback-encoder` |

## Structure du projet

```
outil-feedback/
├── pom.xml                         # POM parent (packaging pom, dépendances communes, plugins)
└── rest/                           # Module applicatif (artifactId outil-feedback-rest)
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/fr/digital/outilfeedback/      # package Java : fr.digital.outilfeedback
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
            ├── java/fr/digital/outilfeedback/
            │   ├── unit/         # tests unitaires (model, dto, dao, service, controller, config, exception, logger)
            │   ├── integration/  # ApiTestRunner : lance les scénarios Karate sur l'application démarrée
            │   └── utils/        # JwtTestForge (génération de JWT de test)
            └── resources/
                ├── features/     # scénarios Karate (auth, feedback, utilisateurs, rôles, sécurité)
                ├── karate-config.js
                └── logback-test.xml
```

## Modèle de données

| Table | Description | Champs principaux |
|---|---|---|
| `Feedback` | Un avis déposé | `idFeedback`, `librairie`, `noteLib` (0–5), `noteDoc` (0–5), `commentaire`, `applicationUtilisatrice`, `idTicketJira`, `dateAjout` (renseignée par le serveur) |
| `Utilisateur` | Compte d'accès à l'interface | `idUtilisateur`, `username`, `code` (hash BCrypt), `must_change_password` |
| `Role` | Rôles disponibles | `idRole`, `name` (`ADMIN` / `USER`), `description` |
| `Utilisateur_role` | Association utilisateur ↔ rôle | `id_utilisateur`, `id_role` |

Les rôles `ADMIN` et `USER` sont créés automatiquement au démarrage (`RoleService`). Le schéma est géré par Hibernate (`ddl-auto=update` en dev, `create-drop` en test).

## Prérequis

- **JDK 17**
- **Maven 3.9+**
- **Accès au dépôt Maven interne** : le POM parent (`fr.bpce.b3c:pom-corporate`), les BOM `pom-corporate-springboot` et `socle-main`, et le plugin OpenRewrite `rewrite-digital-plugin` ne sont pas publiés sur Maven Central. Le code Java, lui, n'importe plus aucune classe du socle.
- **MySQL** pour le profil `dev` (H2 en mémoire suffit pour le profil `test`).

## Configuration et profils

Il n'y a pas de `application.properties` commun : le profil Spring doit être activé explicitement.

| Profil Spring | Fichier | Base de données | Port | Particularités |
|---|---|---|---|---|
| `dev` | `application-dev.properties` | MySQL (`ddl-auto=update`) | `8081` | Importe `security-dev.properties`, logs dans `./logs`, JSON encapsulé dans une clé racine (`wrap-root-value`) |
| `test` | `application-test.properties` | H2 en mémoire `testdb` (`create-drop`) | `8080` par défaut | Importe `security-test.properties`, console H2 sur `/h2-console`, CSRF désactivé, HTTP Basic activé, contexte utilisateur simulé par `DevSecurityFilter` |

Les profils Maven `dev`, `test` et `container` (actif par défaut) du module `rest` pilotent le filtrage des ressources. Le profil `container` exclut du livrable les fichiers `application-*.properties`, `logback-*.xml` et `security*.properties`, fournis par l'environnement d'exécution.

Propriété applicative :

| Propriété | Rôle |
|---|---|
| `app.utilisateur.change-code-first-login-path` | Chemin de la page de changement de mot de passe à la première connexion |

## Build et lancement

Depuis le module `rest/` (voir [Points d'attention](#points-dattention-sur-létat-du-dépôt) pour le build depuis la racine) :

```bash
cd rest

# Compilation et tests unitaires
mvn clean package

# Lancement en profil dev (MySQL, port 8081)
mvn spring-boot:run -P dev -Dspring-boot.run.profiles=dev

# Lancement en profil test (H2 en mémoire, port 8080)
mvn spring-boot:run -P test -Dspring-boot.run.profiles=test
```

Le plugin Spring Boot produit un JAR exécutable avec le classifier `exec` :

```bash
java -jar target/outil-feedback-rest-1.4.0-SNAPSHOT-exec.jar --spring.profiles.active=dev
```

L'application étend `SpringBootServletInitializer` et peut aussi être déployée dans un conteneur de servlets externe (Tomcat).

Une fois l'application démarrée :

- Connexion : `http://localhost:8081/feedback-dev/login`
- Swagger UI : `http://localhost:8081/swagger-ui.html` (authentification requise)
- Console H2 (profil `test`) : `http://localhost:8080/h2-console`

### Premier compte utilisateur

La création de compte via l'API nécessite d'être authentifié, et aucun jeu de données n'est fourni. Pour initialiser un premier compte, insérez-le directement en base avec un mot de passe en clair et `must_change_password = true` : au démarrage, `PasswordMigrationService` le hache en BCrypt et l'utilisateur devra le changer à sa première connexion. `RoleService` lui attribue le rôle `USER`. Le rôle `ADMIN` s'ajoute dans la table `Utilisateur_role`.

## Endpoints

Les endpoints applicatifs sont préfixés par `/feedback-dev`.

### Feedbacks

| Méthode | Chemin | Accès | Description |
|---|---|---|---|
| `POST` | `/feedback-dev/addFeedback` | **Public** (sans session ni CSRF) | Enregistre un feedback → `201 Created` |
| `GET` | `/feedback-dev/all` | `ADMIN`, `USER` | Liste de tous les feedbacks (JSON) |

Exemple de dépôt d'un avis :

```bash
curl -X POST http://localhost:8081/feedback-dev/addFeedback \
  -H "Content-Type: application/json" \
  -d '{
        "librairie": "ma-librairie",
        "noteLib": 4,
        "noteDoc": 3,
        "commentaire": "Documentation à compléter sur la configuration",
        "applicationUtilisatrice": "mon-application",
        "idTicketJira": "PROJ-123"
      }'
```

Règles de validation : `librairie` et `commentaire` obligatoires, `commentaire` ≤ 1000 caractères, notes entre 0 et 5, `applicationUtilisatrice` optionnelle mais non composée uniquement d'espaces. Une violation renvoie `400 Bad Request`.

### Utilisateurs (`/feedback-dev/utilisateurs`)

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
| `GET` | `/feedback/export/csv` | Feedbacks au format CSV |
| `GET` | `/feedback/export/json` | Feedbacks au format JSON |
| `GET` | `/feedback/export/dashboard/csv` | Tableau de bord complet (feedbacks, moyennes, comptages) en CSV |
| `GET` | `/feedback/export/dashboard/json` | Tableau de bord complet en JSON (`DashboardDTO`) |

### Pages web (Thymeleaf)

| Chemin | Page |
|---|---|
| `/feedback-dev/login` | Connexion |
| `/feedback-dev/dashboard` | Tableau de bord (page d'accueil après connexion) |
| `/feedback-dev/feedback/all` | Liste des avis et exports |
| `/feedback-dev/utilisateurs/all` | Gestion des utilisateurs (un `ADMIN` voit tous les comptes, un `USER` uniquement le sien) |
| `/feedback-dev/utilisateurs/change-code?id=…` | Changement de mot de passe |
| `/feedback-dev/logout` | Déconnexion |

## Sécurité

- **Authentification** par formulaire (Spring Security), mots de passe hachés en **BCrypt**. Dans `UtilisateurService`, les mots de passe sont manipulés en `char[]` et effacés de la mémoire après usage.
- **Rôles** `ADMIN` / `USER` (`ROLE_ADMIN`, `ROLE_USER`) ; les routes `/feedback-dev/admin/**` et le changement forcé de mot de passe sont réservés à `ADMIN`.
- **Mot de passe obligatoire** : `CustomAuthenticationSuccessHandler` redirige vers la page de changement si `must_change_password` est vrai, et `MustChangePasswordFilter` bloque toute autre navigation (redirection pour les `GET`, `403` JSON pour les autres méthodes).
- **CSRF** (`CsrfSecurityConfig`) : jeton dans le cookie `XSRF-TOKEN` (lisible en JavaScript, à renvoyer dans l'en-tête `X-XSRF-TOKEN`), exigé sur les `POST`/`PUT`/`DELETE`/`PATCH`, sauf `/feedback-dev/addFeedback` et `/feedback-dev/stepup/**`. Désactivé en profil `test`.
- **En-têtes** : HSTS (1 an, sous-domaines inclus), `X-Frame-Options: DENY` ; `SecurityPolicyFilter` ajoute une Content-Security-Policy, `X-Content-Type-Options`, `Referrer-Policy`, etc.
- **CORS** restreint à `/feedback-dev/**` (méthodes `GET`, `POST`, `PUT`, `OPTIONS`). La liste des origines autorisées est vide par défaut dans `AppConfig`.
- **Prévention** du mass assignment (copie des champs sur liste blanche dans `FeedbackService`) et du log forging (nettoyage des données avant journalisation).
- **Profil `test`** : `TestSecurityConfig` active HTTP Basic (utilisé par Karate) et la console H2 ; `DevSecurityFilter` (un `OncePerRequestFilter` Spring) construit un contexte utilisateur simulé (`UserEnvironment`) à partir de l'en-tête `User-Context` (`<userId>;<codeEtablissement>`), à défaut de `ProspectUserId`, puis de valeurs par défaut. Il le stocke comme attribut de la requête. Aucun JWT n'est vérifié.

## Tests

### Tests unitaires

47 classes de tests sous `rest/src/test/java/.../unit`, couvrant modèles, DTO, DAO, services, contrôleurs, configuration de sécurité, exceptions et logger. Elles sont exécutées par Surefire, qui exclut le tag JUnit `integration`.

```bash
mvn test
```

### Tests d'intégration (Karate)

`ApiTestRunner` (tag `integration`) démarre l'application en profil `test` sur un port aléatoire, puis exécute les scénarios Karate de `src/test/resources/features` (hors tag `@ignore`). Il est lancé par Failsafe pendant la phase `verify`.

| Feature | Contenu |
|---|---|
| `auth.feature` | Préparation des identifiants HTTP Basic (appelée par les autres features) |
| `feedback.feature` | Lecture des feedbacks, création valide et cas de rejet (400) |
| `utilisateurs.feature` | Liste, authentification, rejet d'un `username` trop long |
| `role.feature` | Contrôle d'accès aux endpoints protégés selon le rôle |
| `securite-jwt-failles.feature` | Rejet des requêtes sans session ou avec un cookie de session invalide |

```bash
# Tests unitaires + tests d'intégration
mvn verify -P test

# Ignorer l'une ou l'autre des familles de tests
mvn verify -DskipUTs=true
mvn verify -DskipITs=true
```

L'environnement Karate se choisit avec `-Dkarate.env` (`local` par défaut ; `dev`, `rec_moe`, `rec_moa` sont prévus dans `karate-config.js` mais leurs URL restent à renseigner). Les scénarios sont écrits pour des réponses JSON non encapsulées : ils doivent cibler une application en profil `test`, pas `dev`.

La couverture est mesurée par JaCoCo (rapport généré en phase `verify`).

## Logs

| Fichier | Usage |
|---|---|
| `logback-spring.xml` | Configuration principale |
| `logback-dev.xml` | Profil dev (fichiers dans `./logs`) |
| `logback-container.xml` | Exécution conteneurisée : console et appender JSON, logger de sécurité `loggerSecu`, dossier `${LOGGING_PATH:-/tmp/logs}` |
| `logback-test.xml` | Tests (fichiers dans `./testLogs`) |

## Points d'attention sur l'état du dépôt

Le dépôt ne se construit pas tel quel. Écarts constatés entre la configuration et les fichiers présents :

1. **Modules Maven** : le POM racine déclare les modules `outil-feedback-rest` et `outil-feedback-dist`, alors que le dossier du module s'appelle `rest/` et que `outil-feedback-dist` n'existe pas. Le chemin du rapport JaCoCo pour Sonar (`outil-feedback-rest/target/...`) est concerné aussi.
2. **`FeedbackService` sans extension** : `rest/src/main/java/fr/digital/outilfeedback/service/FeedbackService` n'a pas d'extension `.java`. Il n'est donc pas compilé, alors que les contrôleurs en dépendent.
3. **Fichiers de configuration absents** : `security-dev.properties` et `security-test.properties` (importés via `spring.config.import`, sans `optional:`), `src/main/assembly/properties-container.xml` (utilisé par `maven-assembly-plugin`) et `logback-appender-container.xml`. Ce dernier était probablement fourni par le socle (`socle-user-context`), qui n'est plus une dépendance du projet. Aucune configuration de datasource MySQL n'est versionnée pour le profil `dev`.
4. **Tests en double** : `UtilisateurControllerTest.java` contient deux fois la même classe à la suite. `unit/logger/LoggerWrapperTest.java` est une copie de `UtilisateurCreationExceptionTest` et ne teste pas `LoggerWrapper`.
5. **Liens d'export** : `avis.html` envoie vers `/feedback-dev/export/csv` et `/feedback-dev/export/json`, alors que `ExportController` expose `/feedback/export/...`.
6. **Versions** : le POM racine est en `1.4.0-SNAPSHOT` mais définit aussi une propriété `project.version` à `1.2.0-SNAPSHOT`.
