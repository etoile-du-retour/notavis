Feature: Tests d'intégration de l'API de gestion des feedbacks

  Background:
    # On initialise l'URL de base définie dans karate-config.js
    # et on y accole le path racine du contrôleur
    * url baseUrl + '/feedback'
    # Désactiver le suivi des redirections pour obtenir les vrais codes de statut
    * configure followRedirects = false
    # Authentification HTTP Basic en tant qu'admin (HTTP Basic activé en profil test)
    * def auth = callonce read('classpath:features/auth.feature') { username: 'admin', password: 'password' }
    * def authHeader = 'Basic ' + auth.basicCredentials
    * def headersConfig = { Authorization: '#(authHeader)', 'Content-Type': 'application/json', Accept: 'application/json' }
    * configure headers = headersConfig

# ================================================================================
# 1. VALIDATION STRICTE DU CONTRAT DE LECTURE (GET)
# ================================================================================
Scenario: [GET] Récupérer l'intégralité des feedbacks (/all)
    Given path '/all'
    When method GET
    # Validation du code de succès standard pour une lecture
    Then status 200

    # Définition exacte du contrat attendu pour un Feedback
    # '##string' autorise les valeurs nulles (optionnelles).
    # '#ignore' sur dateAjout permet d'accepter n'importe quel format de date
    # (timestamp ou chaîne ISO) sérialisé par Jackson, tout en vérifiant sa présence.
    * def feedbackSchema =
    """
    {
      applicationUtilisatrice: '##string',
      commentaire: '#string',
      idTicketJira: '##string',
      librairie: '#string',
      noteComposants: '#number',
      noteDocumentation: '#number',
      dateAjout: '#ignore'
    }
    """

    # Chaque élément de la liste doit respecter ce schéma
    And match response == '#array'
    And match each response == feedbackSchema

# ===========================================================================================
# 2. VALIDATION DES CAS DE SUCCES (POST)
# ===========================================================================================
Scenario: [POST] Création d'un feedback valide avec tous les champs
    Given path '/addFeedback'
    # On ne fournit que les champs autorisés.
    # Notez l'absence volontaire de 'dateAjout' (READ_ONLY côté serveur).
    And request
    """
    {
        applicationUtilisatrice: 'Outil de feedback',
        commentaire: 'Excellente intégration de la bibliothèque',
        librairie: 'F3T',
        noteComposants: 5,
        noteDocumentation: 4
    }
    """
    When method POST
    Then status 201

Scenario: [POST] Création d'un feedback valide sans applicationUtilisatrice (champ optionnel)
    Given path '/addFeedback'
    # 'applicationUtilisatrice' est optionnel dans FeedbackCreationDTO (pas de @NotNull).
    # Ce scénario valide que son absence n'entraîne pas de rejet.
    And request
    """
    {
        commentaire: 'Feedback sans application source renseignée',
        librairie: 'Spring Boot',
        noteComposants: 4,
        noteDocumentation: 3
    }
    """
    When method POST
    Then status 201

# ==========================================================================================
# 3. VALIDATION DE LA ROBUSTESSE ET DES REJETS (POST)
# ==========================================================================================
Scenario: [POST] Rejet - Absence de la librairie (Erreur 400)
    Given path '/addFeedback'
    # Le champ 'librairie' est obligatoire (@NotNull)
    And request
    """
    {
        commentaire: 'Commentaire sans la bibliothèque ciblée',
        noteComposants: 4,
        noteDocumentation: 4
    }
    """
    When method POST
    Then status 400

Scenario: [POST] Rejet - noteDocumentation hors limite supérieure (Erreur 400)
    Given path '/addFeedback'
    # 'noteDocumentation' a un @Max(value = 5) dans FeedbackCreationDTO : 6 dépasse la limite.
    And request
    """
    {
        commentaire: 'Documentation très claire.',
        librairie: 'Spring Security',
        noteComposants: 4,
        noteDocumentation: 6
    }
    """
    When method POST
    Then status 400

Scenario: [POST] Rejet - noteComposants hors limite supérieure (Erreur 400)
    Given path '/addFeedback'
    # 'noteComposants' a un @Max(value = 5) dans FeedbackCreationDTO : 6 dépasse la limite.
    And request
    """
    {
        commentaire: 'Composant très performant.',
        librairie: 'Spring Security',
        noteComposants: 6,
        noteDocumentation: 4
    }
    """
    When method POST
    Then status 400

Scenario: [POST] Rejet - Application utilisatrice composée uniquement d'espaces (Erreur 400)
    Given path '/addFeedback'
    # Une valeur composée uniquement d'espaces est filtrée par .trim().isEmpty() dans
    # setFieldsSafely() du Service : le champ est ignoré et l'entité conserve null.
    # validateFeedbackEntity() lève alors une IllegalArgumentException,
    # interceptée par le GlobalExceptionHandler et convertie en 400 Bad Request.
    And request
    """
    {
        applicationUtilisatrice: '    ',
        commentaire: 'Test de robustesse des filtres de la couche Service',
        librairie: 'Spring Data JPA',
        noteComposants: 5,
        noteDocumentation: 5
    }
    """
    When method POST
    Then status 400

Scenario: [POST] Rejet - Commentaire absent (Erreur 400)
    Given path '/addFeedback'
    # 'commentaire' est obligatoire (@NotNull) dans FeedbackCreationDTO.
    And request
    """
    {
        librairie: 'Spring Data JPA',
        noteComposants: 5,
        noteDocumentation: 5
    }
    """
    When method POST
    Then status 400
