package fr.bpce.digital.outilfeedback.api;

import fr.bpce.digital.outilfeedback.dto.PasswordChangeRequestDTO;
import fr.bpce.digital.outilfeedback.dto.UpdatePasswordRequestDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurAuthDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurCreationDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

/**
 * Interface définissant les services REST pour la gestion complète des utilisateurs.
 * <p>
 * Cette interface sert de contrat API pour toutes les opérations liées à la gestion
 * des utilisateurs dans l'application, incluant la création, l'authentification,
 * et la gestion sécurisée des mots de passe. Elle implémente des pratiques de
 * sécurité modernes avec validation stricte et gestion différenciée des privilèges.
 * </p>
 * <p>
 * <strong>Fonctionnalités exposées :</strong>
 * </p>
 * <ul>
 *   <li>Gestion CRUD des utilisateurs avec sécurité renforcée</li>
 *   <li>Authentification sécurisée avec validation des identifiants</li>
 *   <li>Gestion avancée des mots de passe (changement, réinitialisation, politique)</li>
 *   <li>Opérations administratives pour la gestion des comptes</li>
 *   <li>Validation automatique des données via Bean Validation</li>
 * </ul>
 * <p>
 * <strong>Sécurité :</strong>
 * </p>
 * <ul>
 *   <li>Utilisation de DTOs spécialisés pour éviter les vulnérabilités</li>
 *   <li>Validation stricte de toutes les données d'entrée</li>
 *   <li>Gestion différenciée des privilèges (utilisateur vs administrateur)</li>
 *   <li>Protection contre les attaques de type Mass Assignment</li>
 * </ul>
 * <p>
 * <strong>Base path :</strong> Tous les endpoints sont préfixés par "/feedback/utilisateurs"
 * pour une organisation claire de l'API de gestion des utilisateurs.
 * </p>
 * <p>
 * <strong>Format :</strong> L'API utilise principalement le format JSON pour
 * l'échange de données avec les clients.
 * </p>
 *
 * @see UtilisateurDTO
 * @see UtilisateurCreationDTO
 * @see UtilisateurAuthDTO
 * @see UpdatePasswordRequestDTO
 * @see PasswordChangeRequestDTO
 * @see org.springframework.web.bind.annotation.RequestMapping
 *
 * @since 1.0
 */
@RequestMapping(path = "/feedback-dev/utilisateurs")
public interface UtilisateurApi {

    /**
     * Récupère la liste complète de tous les utilisateurs du système.
     * <p>
     * Cette opération REST retourne tous les utilisateurs enregistrés sous forme
     * de DTOs, excluant les informations sensibles comme les mots de passe.
     * L'endpoint est généralement destiné aux administrateurs pour la gestion
     * globale des comptes.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> GET /feedback/utilisateurs/all
     * </p>
     * <p>
     * <strong>Sécurité :</strong> Les DTOs retournés excluent automatiquement
     * les mots de passe et autres données sensibles pour la sécurité.
     * </p>
     * <p>
     * <strong>Performance :</strong> Cette opération peut retourner un grand nombre
     * d'utilisateurs. Pour les applications avec de nombreux utilisateurs,
     * considérer l'ajout de pagination.
     * </p>
     *
     * @return une liste de UtilisateurDTO contenant tous les utilisateurs.
     *         Retourne une liste vide si aucun utilisateur n'existe.
     *         Les mots de passe sont exclus pour la sécurité
     *
     * @see UtilisateurDTO
     * @see org.springframework.web.bind.annotation.GetMapping
     */
    @Operation(summary = "Récupérer tous les utilisateurs")
    @GetMapping(value = "/all", produces = MediaType.APPLICATION_JSON_VALUE)
    List<UtilisateurDTO> findAll();

    /**
     * Enregistre un nouvel utilisateur dans le système de manière sécurisée.
     * <p>
     * Cette méthode crée un nouveau compte utilisateur en appliquant toutes les
     * mesures de sécurité nécessaires. Elle utilise un DTO spécialisé pour la
     * création (UtilisateurCreationDTO) qui ne contient que les champs autorisés
     * pour éviter les vulnérabilités de type Mass Assignment.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> POST /feedback/utilisateurs/save
     * </p>
     * <p>
     * <strong>Processus de création :</strong>
     * </p>
     * <ol>
     *   <li>Validation des données via Bean Validation (@Valid)</li>
     *   <li>Vérification de l'unicité du nom d'utilisateur</li>
     *   <li>Hachage sécurisé du mot de passe</li>
     *   <li>Application des politiques de sécurité par défaut</li>
     *   <li>Persistance en base de données</li>
     * </ol>
     * <p>
     * <strong>Validations appliquées :</strong>
     * </p>
     * <ul>
     *   <li>Nom d'utilisateur unique et conforme aux règles</li>
     *   <li>Mot de passe respectant les critères de complexité</li>
     *   <li>Tous les champs obligatoires fournis</li>
     * </ul>
     * <p>
     * <strong>Sécurité :</strong> Utilise une approche "whitelist" où seuls
     * les champs explicitement autorisés dans le DTO sont traités.
     * </p>
     *
     * @param creationDTO l'objet UtilisateurCreationDTO contenant les données
     *                    nécessaires à la création de l'utilisateur. Doit inclure
     *                    au minimum le nom d'utilisateur et le mot de passe.
     *                    La validation automatique est appliquée via @Valid
     *
     * @return une ResponseEntity<Void> avec le code de statut HTTP :
     *         <ul>
     *           <li>201 Created : Utilisateur créé avec succès</li>
     *           <li>400 Bad Request : Données invalides ou nom d'utilisateur déjà utilisé</li>
     *           <li>500 Internal Server Error : Erreur technique lors de la création</li>
     *         </ul>
     *
     * @see UtilisateurCreationDTO
     * @see org.springframework.web.bind.annotation.PostMapping
     * @see jakarta.validation.Valid
     */
    @Operation(
            summary = "Enregistre un nouvel utilisateur",
            description = "Enregistre un nouvel utilisateur à partir des informations de base (nom d'utilisateur et mot de passe).",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès."),
                    @ApiResponse(responseCode = "400", description = "Données invalides ou nom d'utilisateur déjà utilisé.")
            }
    )
    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> saveUser(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Données pour la création de l'utilisateur",
            required = true,
            content = @Content(schema = @Schema(implementation = UtilisateurCreationDTO.class)))
                                  @RequestBody @Valid UtilisateurCreationDTO creationDTO);

    /**
     * Authentifie un utilisateur avec ses identifiants.
     * <p>
     * Cette méthode effectue l'authentification d'un utilisateur en vérifiant
     * ses identifiants (nom d'utilisateur et mot de passe) contre les données
     * stockées. Elle retourne des informations sur le résultat de l'authentification
     * et l'état du compte utilisateur.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> POST /feedback/utilisateurs/authenticate
     * </p>
     * <p>
     * <strong>Processus d'authentification :</strong>
     * </p>
     * <ol>
     *   <li>Validation du format des identifiants</li>
     *   <li>Recherche de l'utilisateur par nom d'utilisateur</li>
     *   <li>Vérification du mot de passe via hachage sécurisé</li>
     *   <li>Vérification de l'état du compte (actif, doit changer mot de passe)</li>
     *   <li>Génération de la réponse d'authentification</li>
     * </ol>
     * <p>
     * <strong>Sécurité :</strong> Les mots de passe sont manipulés de manière sécurisée
     * avec nettoyage automatique de la mémoire après vérification.
     * </p>
     *
     * @param authDTO l'objet UtilisateurAuthDTO contenant les identifiants de connexion
     *                (nom d'utilisateur et mot de passe). La validation est appliquée
     *                automatiquement via @Valid
     *
     * @return une ResponseEntity<Map<String, Object>> contenant :
     *         <ul>
     *           <li>200 OK : Authentification réussie avec informations utilisateur</li>
     *           <li>401 Unauthorized : Identifiants incorrects</li>
     *           <li>400 Bad Request : Format des données invalide</li>
     *         </ul>
     *         La map peut contenir des informations sur l'utilisateur et l'état
     *         de son compte (doit changer mot de passe, etc.)
     *
     * @see UtilisateurAuthDTO
     * @see org.springframework.web.bind.annotation.PostMapping
     */
    @Operation(summary = "Authentifier un utilisateur")
    @PostMapping(value = "/authenticate", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String, Object>> authenticateUser(@RequestBody @Valid UtilisateurAuthDTO authDTO);

    /**
     * Met à jour le mot de passe d'un utilisateur (opération administrative).
     * <p>
     * Permet au propriétaire du compte ou à un administrateur de mettre à jour
     * le code d'un utilisateur identifié par son ID.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> PUT /feedback/utilisateurs/{userId}/code
     * </p>
     * <p>
     * <strong>Privilèges requis :</strong> Administrateur ou propriétaire du compte
     * </p>
     * <p>
     * <strong>Processus de mise à jour :</strong>
     * </p>
     * <ol>
     *   <li>Vérification des privilèges de l'appelant</li>
     *   <li>Validation de l'ancien mot de passe si requis</li>
     *   <li>Validation du nouveau mot de passe</li>
     *   <li>Hachage et stockage sécurisé</li>
     *   <li>Réinitialisation des flags de sécurité si approprié</li>
     * </ol>
     *
     * @param userId l'identifiant de l'utilisateur dont le mot de passe doit être changé
     * @param requestDTO l'objet UpdatePasswordRequestDTO contenant l'ancien et le
     *                   nouveau mot de passe. La validation est appliquée via @Valid
     *
     * @return une ResponseEntity<Map<String, Object>> avec :
     *         <ul>
     *           <li>200 OK : Code mis à jour avec succès</li>
     *           <li>400 Bad Request : Données invalides ou ancien code incorrect</li>
     *           <li>403 Forbidden : Privilèges insuffisants</li>
     *           <li>404 Not Found : Utilisateur non trouvé</li>
     *         </ul>
     *
     * @see UpdatePasswordRequestDTO
     * @see org.springframework.web.bind.annotation.PutMapping
     * @see org.springframework.web.bind.annotation.PathVariable
     */
    @Operation(summary = "Mettre à jour le mot de passe d'un utilisateur")
    @PutMapping(value = "/{userId}/code", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String, Object>> updateCode(@PathVariable Integer userId, @RequestBody @Valid UpdatePasswordRequestDTO requestDTO);

    /**
     * Vérifie si l'utilisateur authentifié doit changer son mot de passe.
     * <p>
     * Cette méthode consulte l'état du compte de l'utilisateur actuellement
     * connecté pour déterminer s'il est obligé de changer son mot de passe
     * avant de pouvoir utiliser les autres fonctionnalités de l'application.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> GET /feedback/utilisateurs/current/must-change-code
     * </p>
     * <p>
     * <strong>Cas d'usage :</strong>
     * </p>
     * <ul>
     *   <li>Vérification après connexion initiale</li>
     *   <li>Contrôle périodique des politiques de sécurité</li>
     *   <li>Redirection conditionnelle vers la page de changement</li>
     * </ul>
     * <p>
     * <strong>Authentification :</strong> Nécessite que l'utilisateur soit
     * déjà authentifié. Utilise le contexte de sécurité pour identifier
     * l'utilisateur courant.
     * </p>
     *
     * @return une ResponseEntity<Map<String, Object>> contenant :
     *         <ul>
     *           <li>200 OK : Statut récupéré avec succès</li>
     *           <li>401 Unauthorized : Utilisateur non authentifié</li>
     *         </ul>
     *         La map contient typiquement un booléen indiquant si le
     *         changement de mot de passe est requis
     *
     * @see org.springframework.web.bind.annotation.GetMapping
     * @see org.springframework.security.core.Authentication
     */
    @Operation(summary = "Vérifier la nécessité de changer le mot de passe")
    @GetMapping(value = "/current/must-change-code", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String, Object>> checkMustChangeCode();

    /**
     * Force un utilisateur à changer son mot de passe (opération administrative).
     * <p>
     * Cette méthode administrative permet de définir le flag "mustChangeCode"
     * d'un utilisateur, le forçant à changer son mot de passe lors de sa
     * prochaine connexion. Utile pour les politiques de sécurité ou après
     * des incidents de sécurité.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> PUT /feedback/utilisateurs/{userId}/force-code-change
     * </p>
     * <p>
     * <strong>Privilèges requis :</strong> Administrateur uniquement
     * </p>
     * <p>
     * <strong>Cas d'usage administratifs :</strong>
     * </p>
     * <ul>
     *   <li>Application de politiques de sécurité</li>
     *   <li>Réaction à des incidents de sécurité</li>
     *   <li>Réinitialisation de comptes compromis</li>
     *   <li>Audit et conformité de sécurité</li>
     * </ul>
     *
     * @param userId l'identifiant de l'utilisateur à forcer au changement
     *               de mot de passe
     *
     * @return une ResponseEntity<Map<String, Object>> avec :
     *         <ul>
     *           <li>200 OK : Flag mis à jour avec succès</li>
     *           <li>403 Forbidden : Privilèges administrateur requis</li>
     *           <li>404 Not Found : Utilisateur non trouvé</li>
     *         </ul>
     *
     * @see org.springframework.web.bind.annotation.PutMapping
     * @see org.springframework.web.bind.annotation.PathVariable
     */
    @Operation(summary = "Forcer un utilisateur à changer son mot de passe")
    @PutMapping(value = "/{userId}/force-code-change", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String, Object>> forceCodeChange(@PathVariable Integer userId);

    /**
     * Permet à un utilisateur de changer son propre mot de passe.
     * <p>
     * Cette méthode permet à un utilisateur authentifié de changer son propre
     * mot de passe en fournissant son ancien mot de passe pour vérification.
     * C'est la méthode standard pour les changements de mot de passe initiés
     * par l'utilisateur lui-même.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> PUT /feedback/utilisateurs/change-code
     * </p>
     * <p>
     * <strong>Processus de changement :</strong>
     * </p>
     * <ol>
     *   <li>Identification de l'utilisateur via le contexte de sécurité</li>
     *   <li>Validation de l'ancien mot de passe fourni</li>
     *   <li>Validation du nouveau mot de passe (critères de complexité)</li>
     *   <li>Hachage et stockage sécurisé du nouveau mot de passe</li>
     *   <li>Réinitialisation du flag "mustChangeCode" si applicable</li>
     *   <li>Nettoyage sécurisé de la mémoire</li>
     * </ol>
     * <p>
     * <strong>Sécurité :</strong>
     * </p>
     * <ul>
     *   <li>Vérification obligatoire de l'ancien mot de passe</li>
     *   <li>Application des politiques de complexité</li>
     *   <li>Manipulation sécurisée des mots de passe en mémoire</li>
     *   <li>Audit des changements de mot de passe</li>
     * </ul>
     *
     * @param requestDTO l'objet PasswordChangeRequestDTO contenant l'ancien
     *                   et le nouveau mot de passe. La validation Bean Validation
     *                   est appliquée automatiquement via @Valid
     *
     * @return une ResponseEntity<Map<String, Object>> avec :
     *         <ul>
     *           <li>200 OK : Mot de passe changé avec succès</li>
     *           <li>400 Bad Request : Données invalides ou ancien mot de passe incorrect</li>
     *           <li>401 Unauthorized : Utilisateur non authentifié</li>
     *         </ul>
     *         La map peut contenir des informations de confirmation et l'état
     *         mis à jour du compte utilisateur
     *
     * @see PasswordChangeRequestDTO
     * @see org.springframework.web.bind.annotation.PutMapping
     * @see jakarta.validation.Valid
     */
    @Operation(summary = "Changer le mot de passe de l'utilisateur courant")
    @PutMapping(value = "/change-code", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String, Object>> changeCode(@RequestBody @Valid PasswordChangeRequestDTO requestDTO);
}
