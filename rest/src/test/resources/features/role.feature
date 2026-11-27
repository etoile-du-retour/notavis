Feature: Tests de gestion des rôles

Background:
    * url baseUrl
    # Désactiver le suivi des redirections : une session invalide retourne 302, pas une exception
    * configure followRedirects = false
    # Connexion HTTP Basic en tant qu'utilisateur non-admin (user1 n'a pas le rôle ADMIN)
    * def auth = callonce read('classpath:features/auth.feature') { username: 'user1', password: 'password' }
    # Configuration du header Authorization pour ce fichier
    * def authHeader = 'Basic ' + auth.basicCredentials
    * def headersConfig = { Authorization: '#(authHeader)', 'Content-Type': 'application/json', Accept: 'application/json' }
    * configure headers = headersConfig

Scenario: Tentative d'accès non autorisé à un endpoint admin
    Given path '/feedback-dev/admin/dashboard'
    When method GET
    # Validation de la protection Spring Security : user1 n'a pas le rôle ADMIN
    Then status 403

Scenario: Vérifier que l'utilisateur admin peut accéder aux endpoints protégés
    # Connexion en tant qu'admin pour ce scénario
    * def authAdmin = call read('classpath:features/auth.feature') { username: 'admin', password: 'password' }
    * def authAdminHeader = 'Basic ' + authAdmin.basicCredentials
    * def adminHeadersConfig = { Authorization: '#(authAdminHeader)', 'Content-Type': 'application/json', Accept: 'application/json' }
    * configure headers = adminHeadersConfig

    # L'admin doit pouvoir acceder à la liste des feedbacks
    Given url baseUrl + '/feedback-dev/all'
    When method GET
    Then status 200
    And match response == '#array'
