Feature: Sécurité - Validation du contrôle d'accès par session

Background:
    * url baseUrl

# ============================================================
# Sécurité - Accès sans session (non authentifié)
# ============================================================

Scenario: Rejet d'une requête sans session sur un endpoint protégé
    # Désactiver les redirections pour obtenir le statut réel de la réponse
    * configure followRedirects = false

    Given path '/feedback-dev/feedback/all'
    # Pas de credentials : requête non authentifiée
    When method GET
    # En profil test, HTTP Basic est activé : Spring Security retourne 401 (WWW-Authenticate: Basic)
    # au lieu de 302 pour les requêtes sans credentials.
    Then status 401

# ============================================================
# Sécurité - Session invalide (cookie falsifié)
# ============================================================

Scenario: Rejet d'une requête avec un cookie de session invalide
    * configure followRedirects = false

    Given path '/feedback-dev/feedback/all'
    # Cookie de session avec une valeur aléatoire invalide (sans header Authorization)
    And cookie JSESSIONID = 'INVALID_SESSION_ID_XXXXXXXXXXXX'
    When method GET
    # En profil test, HTTP Basic est activé : Spring Security retourne 401 (sans credentials valides)
    Then status 401
