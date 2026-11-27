package fr.bpce.digital.outilfeedback.api;

import fr.bpce.digital.outilfeedback.dto.FeedbackCreationDTO;
import fr.bpce.digital.outilfeedback.dto.FeedbackDTO;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

/**
 * Interface définissant les services REST pour la gestion des feedbacks.
 * <p>
 * Cette interface sert de contrat API pour toutes les opérations liées à la gestion
 * des feedbacks dans l'application. Elle définit les endpoints REST avec leur
 * documentation OpenAPI/Swagger intégrée pour faciliter l'intégration et les tests.
 * </p>
 * <p>
 * <strong>Architecture :</strong> Cette interface suit le pattern API-First,
 * définissant clairement le contrat avant l'implémentation pour garantir
 * la cohérence et la documentation automatique des APIs.
 * </p>
 * <p>
 * <strong>Fonctionnalités exposées :</strong>
 * </p>
 * <ul>
 *   <li>Récupération de tous les feedbacks existants</li>
 *   <li>Création de nouveaux feedbacks avec validation</li>
 *   <li>Documentation automatique via OpenAPI/Swagger</li>
 *   <li>Gestion standardisée des réponses HTTP</li>
 * </ul>
 * <p>
 * <strong>Base path :</strong> Tous les endpoints sont préfixés par "/feedback-dev"
 * pour une organisation claire de l'API.
 * </p>
 * <p>
 * <strong>Format :</strong> L'API utilise exclusivement le format JSON pour
 * l'échange de données (Content-Type : application/json).
 * </p>
 *
 * @see FeedbackDTO
 * @see FeedbackCreationDTO
 * @see org.springframework.web.bind.annotation.RequestMapping
 * @see io.swagger.v3.oas.annotations.Operation
 *
 * @since 1.0
 */
@RequestMapping(path = {"/feedback-dev"})
// Vous pouvez également ajouter un @Tag ici pour regrouper cette API sous un nom
// @Tag(name = "Feedback API", description = "Opérations liées à la gestion des feedbacks")
public interface FeedbackApi {

    /**
     * Récupère tous les feedbacks sous forme de DTOs.
     * <p>
     * Cette opération REST récupère l'ensemble des feedbacks enregistrés dans
     * le système et les retourne sous forme de liste de DTOs. Elle est optimisée
     * pour l'affichage et l'analyse des données de feedback.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> GET /feedback-dev/all
     * </p>
     * <p>
     * <strong>Format de réponse :</strong> JSON array contenant des objets FeedbackDTO.
     * Chaque DTO inclut toutes les informations du feedback : commentaire, notes,
     * librairie, application source, date d'ajout, etc.
     * </p>
     * <p>
     * <strong>Cas d'usage :</strong>
     * </p>
     * <ul>
     *   <li>Affichage de la liste complète des feedbacks</li>
     *   <li>Export de données pour analyse</li>
     *   <li>Génération de tableaux de bord</li>
     *   <li>Intégration avec des systèmes tiers</li>
     * </ul>
     * <p>
     * <strong>Performance :</strong> Cette opération peut retourner un grand nombre
     * d'éléments. Pour les cas d'usage avec besoins de pagination, considérer
     * l'ajout d'endpoints paginés.
     * </p>
     *
     * @return une liste de FeedbackDTO contenant tous les feedbacks enregistrés.
     *         Retourne une liste vide si aucun feedback n'existe. Les DTOs
     *         excluent les informations sensibles et sont optimisés pour l'affichage
     *
     * @see FeedbackDTO
     * @see org.springframework.web.bind.annotation.GetMapping
     */
    @Operation(
            summary = "Récupérer tous les feedbacks",
            description = "Retourne une liste de tous les feedbacks enregistrés, convertis en objets DTO.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Liste des feedbacks récupérée avec succès.",
                            content = @Content(mediaType = "application/json",
                                    array = @ArraySchema(schema = @Schema(implementation = FeedbackDTO.class)))
                    )
            }
    )
    @GetMapping(value = "/all",
            produces = MediaType.APPLICATION_JSON_VALUE)
    List<FeedbackDTO> findAll();

    /**
     * Enregistre un nouveau feedback dans le système.
     * <p>
     * Cette méthode REST permet de créer un nouveau feedback en validant les données
     * fournies et en les persistant de manière sécurisée. Elle implémente une
     * validation stricte des données d'entrée et une gestion d'erreurs complète.
     * </p>
     * <p>
     * <strong>Endpoint :</strong> POST /feedback-dev/save
     * </p>
     * <p>
     * <strong>Processus de traitement :</strong>
     * </p>
     * <ol>
     *   <li>Validation automatique du DTO via @Valid</li>
     *   <li>Vérification des contraintes métier</li>
     *   <li>Conversion sécurisée vers l'entité Feedback</li>
     *   <li>Persistance en base de données</li>
     *   <li>Retour du statut HTTP approprié</li>
     * </ol>
     * <p>
     * <strong>Validations effectuées :</strong>
     * </p>
     * <ul>
     *   <li>Commentaire obligatoire (max 1000 caractères)</li>
     *   <li>Librairie obligatoire</li>
     *   <li>Notes comprises entre 0 et 5</li>
     *   <li>Format des données respecté</li>
     * </ul>
     * <p>
     * <strong>Sécurité :</strong> Cette méthode utilise une approche "whitelist"
     * pour ne traiter que les champs autorisés, prévenant les attaques de
     * type Mass Assignment.
     * </p>
     * <p>
     * <strong>Gestion d'erreurs :</strong>
     * </p>
     * <ul>
     *   <li>400 Bad Request : Données invalides ou manquantes</li>
     *   <li>500 Internal Server Error : Erreur technique lors de la persistance</li>
     *   <li>201 Created : Feedback créé avec succès</li>
     * </ul>
     *
     * @param createDTO l'objet FeedbackCreationDTO contenant les données du nouveau feedback.
     *                  Doit respecter toutes les contraintes de validation définies.
     *                  L'annotation @Valid déclenche la validation automatique
     * @return une ResponseEntity<Void> avec le code de statut HTTP approprié :
     *         <ul>
     *           <li>201 Created si la création s'est déroulée avec succès</li>
     *           <li>400 Bad Request si les données sont invalides</li>
     *           <li>500 Internal Server Error en cas d'erreur technique</li>
     *         </ul>
     *
     * @see FeedbackCreationDTO
     * @see org.springframework.web.bind.annotation.PostMapping
     * @see org.springframework.validation.annotation.Validated
     * @see org.springframework.http.ResponseEntity
     */
    @Operation(
            summary = "Enregistrer un nouveau feedback",
            description = "Crée un nouveau feedback dans le système à partir des données fournies.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Feedback créé avec succès."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Requête invalide (données du feedback non valides)."
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Erreur interne du serveur lors de la création du feedback."
                    )
            }
    )
    @PostMapping(value = "/addFeedback",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> saveFeedback(@RequestBody @Valid FeedbackCreationDTO createDTO);
}
