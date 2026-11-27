@ignore
Feature: Authentification via HTTP Basic (profil test)

Scenario: Prépare les credentials HTTP Basic pour les tests
    # En profil test, Spring Security expose HTTP Basic en plus du form login.
    # Karate utilise HTTP Basic car le form login (application/x-www-form-urlencoded)
    # est incompatible avec le header Content-Type: application/json global de karate-config.js.
    # Les credentials sont encodés en Base64 et retournés pour être utilisés dans les features.
    * def basicCredentials = java.util.Base64.getEncoder().encodeToString((username + ':' + password).getBytes())
