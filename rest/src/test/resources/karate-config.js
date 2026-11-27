function fn() {

  // ============================================================
  // Environnement cible (peut être surchargé via -Dkarate.env)
  //
  // Environnements disponibles :
  //   local    - Application lancée en local, profil Spring test (H2, port 8080)
  //   dev      - Environnement de développement ()
  //   rec_moe  - Recette MOE / vérification ()
  //   rec_moa  - Recette MOA / validation   ()
  //
  // Exemples de lancement :
  //   mvn test -Dtest=ApiTestRunner -Dkarate.env=local -P test
  //   mvn test -Dtest=ApiTestRunner -Dkarate.env=dev
  //   mvn test -Dtest=ApiTestRunner -Dkarate.env=rec_moe
  //   mvn test -Dtest=ApiTestRunner -Dkarate.env=rec_moa
  // ============================================================
  var env = karate.env || 'local';
  karate.log('Environnement Karate actif :', env);

  // ============================================================
  // Configuration par défaut (local)
  // Port 8080 — profil Spring test (H2), application-test.properties
  // Port 8081 — profil Spring dev  (MySQL), application-dev.properties
  // ============================================================
  // En mode @SpringBootTest (RANDOM_PORT), le runner injecte la propriété système
  // "karate.baseUrl" avec le port dynamique. On l'utilise en priorité si disponible.
  var dynamicBaseUrl = java.lang.System.getProperty('karate.baseUrl');

  var config = {
    baseUrl: dynamicBaseUrl || 'http://localhost:8080',
    issuer:  ''
  };

  // ============================================================
  // Surcharge selon l'environnement
  // ============================================================
  if (env === 'dev') {
    // Environnement de développement partagé
    // Issuer JWT : rs-dev-groupe.hpr.f.bbg
    config.baseUrl = '';
    config.issuer  = '';

  }

  // ============================================================
  // Configuration HTTP globale
  // ============================================================

  // Désactive la vérification SSL (certificats internes BPCE non reconnus par la JVM Karate)
  karate.configure('ssl', true);

  // Timeout des requêtes HTTP en millisecondes
  karate.configure('connectTimeout', 5000);
  karate.configure('readTimeout', 10000);

  // ============================================================
  // En-têtes HTTP envoyés par défaut sur chaque requête
  //
  // NOTE : en profil 'test', le DevSecurityFilter remplace le BapiJwtSecurityFilter.
  // Il vérifie si l'en-tête 'X-Downstream-JWT-Token' est NON-NULL pour décider
  // de déléguer au filtre JWT réel (qui est null en profil test → NullPointerException).
  // On ne doit donc PAS envoyer ce header (même vide) en profil local/test.
  // Les features qui en ont besoin l'ajouteront explicitement via 'header'.
  // ============================================================
  karate.configure('headers', {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  });

  // ============================================================
  // NOTE Jackson wrap-root-value
  //
  // En profil 'dev', Spring est configuré avec :
  //   spring.jackson.serialization.wrap-root-value=true
  //   spring.jackson.deserialization.unwrap-root-value=true
  //
  // Les réponses JSON sont alors encapsulées dans une clé racine
  // (ex. { "feedback": { ... } } au lieu de { ... }).
  // En profil 'test' (H2), cette option est absente (réponses plates).
  // Les feature files sont écrits pour le profil test (réponses plates).
  // Si vous lancez les tests Karate contre l'app en profil dev,
  // les assertions de schéma échoueront — lancez l'app avec -Dspring.profiles.active=test.
  // ============================================================

  return config;
}
