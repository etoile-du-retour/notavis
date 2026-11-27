Feature: Sécurité - Politique CORS (origines autorisées)

# Le formulaire d'avis Angular (front/, servi sur http://localhost:4200) appelle l'API depuis
# une autre origine : le navigateur envoie d'abord une requête de pré-vol OPTIONS.
# Ces scénarios vérifient que seule l'origine déclarée dans AppConfig.ALLOWED_ORIGINS est acceptée.

Background:
    * url baseUrl
    * configure followRedirects = false

Scenario: Pré-vol CORS accepté depuis le front Angular
    Given path '/feedback/addFeedback'
    And header Origin = 'http://localhost:4200'
    And header Access-Control-Request-Method = 'POST'
    And header Access-Control-Request-Headers = 'content-type'
    When method OPTIONS
    Then status 200
    And match karate.response.header('Access-Control-Allow-Origin') == 'http://localhost:4200'
    And match karate.response.header('Access-Control-Allow-Methods') contains 'POST'

Scenario: Pré-vol CORS refusé depuis une origine non autorisée
    Given path '/feedback/addFeedback'
    And header Origin = 'http://origine-inconnue.example'
    And header Access-Control-Request-Method = 'POST'
    And header Access-Control-Request-Headers = 'content-type'
    When method OPTIONS
    Then status 403
    * def allowOrigin = karate.response.header('Access-Control-Allow-Origin')
    * assert allowOrigin == null
