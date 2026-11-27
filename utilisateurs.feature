Feature: Tests d'intégration API - Gestion des utilisateurs

Background:
    * url baseUrl + '/feedback-dev/utilisateurs'
    # Désactiver le suivi des redirections pour obtenir les vrais codes de statut
    * configure followRedirects = false
    # Authentification HTTP Basic en tant qu'admin (HTTP Basic activé en profil test)
    * def auth = callonce read('classpath:features/auth.feature') { username: 'admin', password: 'password' }
    * def authHeader = 'Basic ' + auth.basicCredentials
    * def headersConfig = { Authorization: '#(authHeader)', 'Content-Type': 'application/json', Accept: 'application/json' }
    * configure headers = headersConfig

    # ===============================================================
    # 1. Récupération des utilisateurs (GET)
    # ===============================================================
    Scenario: [GET] Récupérer l'intégralité des utilisateurs (/all)
        Given path '/all'
        When method GET
        Then status 200
        And match response == '#array'
        # Définition du contrat pour un utilisateur
        * def utilisateurSchema =
        """
        {
            idUtilisateur: '#number',
            username: '#string',
            code: '##string',
            admin: '#boolean',
            mustChangeCode: '#boolean'
        }
        """

        # On valide que CHAQUE objet du tableau respecte cette structure
        And match response == '#array'
        And match each response == utilisateurSchema

    # =================================================================
    # 2. Validation de l'authentification (POST)
    # =================================================================
    Scenario: [POST] Authentification réussie
        Given path '/authenticate'
        # On suppose que l'utilisateur existe déjà en base de données
        And request { username: 'user1', code: 'password' }
        When method POST
        Then status 200
        # Le contrôleur renvoie une Map construite via buildResponse()
        And match response.success == true
        And match response.message == 'Authentification reussie'
        And match response.utilisateur == '#present'

    # ============================================================================================
    # 3. Robustesse et limites
    # ============================================================================================
    Scenario: [POST] Rejet - Création avec un username dépassant la limite de taille
        Given path '/save'

        # Génération dynamique d'une chaine de caractères pour forcer l'erreur
        * def usernameInvalide = 'a'.repeat(51)
        And request
        """
        {
            username: '#(usernameInvalide)',
            code: 'UnMotDePasseRobuste123!',
            admin: false
        }
        """
        When method POST
        # L'API doit rejeter cette requête (souvent via un @Valid dans le contrôleur)
        Then status 400

        # Le gestionnaire d'exception intercepte et renvoie les messages de validation
        And match response.message contains "Le nom d'utilisateur doit contenir entre 3 et 50 caractères"
