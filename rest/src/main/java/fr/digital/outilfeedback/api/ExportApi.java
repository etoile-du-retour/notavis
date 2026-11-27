package fr.bpce.digital.outilfeedback.api;

import fr.bpce.digital.outilfeedback.dto.DashboardDTO;
import fr.bpce.digital.outilfeedback.dto.FeedbackDTO;
import fr.bpce.digital.outilfeedback.exception.ExportException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.util.List;

/**
 * Interface définissant les opérations d'export des données de feedback.
 * <p>
 * Cette interface centralise les contrats pour l'exportation des données
 * de retours utilisateurs et du tableau de bord dans différents formats
 * (CSV et JSON). Elle permet de séparer les préoccupations entre la définition
 * des opérations (cette interface) et leur implémentation concrète.
 * </p>
 * <p>
 * Les exports sont disponibles sous plusieurs formes :
 * </p>
 * <ul>
 *   <li><strong>Export simple des feedbacks :</strong> CSV et JSON</li>
 *   <li><strong>Export complet du dashboard :</strong> CSV et JSON incluant
 *       les statistiques et moyennes</li>
 * </ul>
 *
 * @author BPCE Digital
 * @version 1.0
 * @since 1.0
 */
@Tag(name = "Export", description = "API d'export des données de feedback et du tableau de bord")
public interface ExportApi {

    /**
     * Exporte la liste complète des retours utilisateurs au format CSV.
     * <p>
     * Cette méthode génère un fichier CSV téléchargeable contenant tous les
     * retours utilisateurs (feedbacks) présents dans la base de données.
     * Le fichier CSV comprend les colonnes suivantes :
     * </p>
     * <ul>
     *   <li><strong>Application :</strong> Nom de l'application utilisatrice</li>
     *   <li><strong>Commentaire :</strong> Commentaire laissé par l'utilisateur</li>
     *   <li><strong>Librairie :</strong> Nom de la librairie évaluée</li>
     *   <li><strong>Note Lib :</strong> Note attribuée à la librairie</li>
     *   <li><strong>Note Doc :</strong> Note attribuée à la documentation</li>
     *   <li><strong>Date :</strong> Date d'ajout du retour</li>
     * </ul>
     * <p>
     * Le fichier généré aura un nom au format {@code feedbacks_DD-MM-AAAA_HH-mm-ss.csv}
     * basé sur la date et l'heure actuelles. Le contenu est encodé en UTF-8 et les valeurs
     * sont correctement échappées pour éviter les problèmes de formatage CSV.
     * </p>
     *
     * @param response la réponse HTTP utilisée pour configurer le type de contenu,
     *                 l'encodage et les en-têtes de téléchargement
     *
     * @throws IOException si une erreur d'écriture survient lors de la génération du fichier CSV
     *
     * @see FeedbackDTO
     *
     * @since 1.0
     */
    @Operation(
            summary = "Exporter les feedbacks au format CSV",
            description = "Génère et télécharge un fichier CSV contenant tous les retours utilisateurs avec leurs informations complètes (application, commentaires, librairie, notes, date)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Fichier CSV généré avec succès",
                    content = @Content(
                            mediaType = "text/csv",
                            schema = @Schema(type = "string", format = "binary")
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erreur interne lors de la génération du fichier CSV"
            )
    })
    @GetMapping("/export/csv")
    void exportFeedbackToCsv(
            @Parameter(hidden = true) HttpServletResponse response
    ) throws IOException;

    /**
     * Exporte la liste complète des retours utilisateurs au format JSON.
     * <p>
     * Cette méthode génère un fichier JSON téléchargeable contenant tous les
     * retours utilisateurs (feedbacks) présents dans la base de données.
     * Chaque retour inclut les informations sur l'application utilisatrice,
     * les commentaires, la librairie, les notes attribuées et la date d'ajout.
     * </p>
     * <p>
     * Le fichier généré aura un nom au format {@code feedbacks_DD-MM-AAAA_HH-mm-ss.json}
     * basé sur la date et l'heure actuelles.
     * </p>
     *
     * @param response la réponse HTTP utilisée pour configurer les en-têtes de téléchargement
     * @return ResponseEntity contenant la liste complète des FeedbackDTO au format JSON
     *
     * @see FeedbackDTO
     *
     * @since 1.0
     */
    @Operation(
            summary = "Exporter les feedbacks au format JSON",
            description = "Retourne tous les retours utilisateurs au format JSON avec possibilité de téléchargement"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Liste des feedbacks retournée avec succès",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FeedbackDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erreur interne lors de la récupération des données"
            )
    })
    @GetMapping("/export/json")
    ResponseEntity<List<FeedbackDTO>> exportFeedbackToJson(
            @Parameter(hidden = true) HttpServletResponse response
    );

    /**
     * Exporte les données du tableau de bord au format CSV.
     * <p>
     * Cette méthode génère un fichier CSV téléchargeable contenant toutes les données
     * du tableau de bord organisées en quatre sections distinctes :
     * </p>
     * <ul>
     *   <li><strong>FEEDBACKS :</strong> Liste complète des retours utilisateurs avec application,
     *       commentaires, librairie, notes de libération et documentation, et date d'ajout</li>
     *   <li><strong>MOYENNE NOTES DES COMPOSANTS :</strong> Moyennes mensuelles des notes de libération
     *       par librairie</li>
     *   <li><strong>MOYENNE NOTES DOCUMENTATION :</strong> Moyennes mensuelles des notes de
     *       documentation par librairie</li>
     *   <li><strong>NOMBRE D'AVIS :</strong> Nombre de retours collectés par mois et par librairie</li>
     * </ul>
     * <p>
     * Le fichier généré aura un nom au format {@code dashboard_DD-MM-AAAA_HH-mm-ss.csv}
     * basé sur la date et l'heure actuelles. Le contenu est encodé en UTF-8 et les valeurs
     * sont correctement échappées pour éviter les problèmes de formatage CSV.
     * </p>
     *
     * @param response la réponse HTTP utilisée pour configurer le type de contenu,
     *                 l'encodage et les en-têtes de téléchargement
     *
     * @throws ExportException si une erreur d'écriture survient lors de la génération du fichier CSV
     *
     * @see FeedbackDTO
     * @see fr.bpce.digital.outilfeedback.dto.AverageDTO
     * @see fr.bpce.digital.outilfeedback.dto.NbFeedbackDTO
     *
     * @since 1.0
     */
    @Operation(
            summary = "Exporter le tableau de bord au format CSV",
            description = "Génère et télécharge un fichier CSV complet du tableau de bord incluant les feedbacks, les moyennes des notes par composant et documentation, ainsi que le nombre d'avis par mois"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Fichier CSV du tableau de bord généré avec succès",
                    content = @Content(
                            mediaType = "text/csv",
                            schema = @Schema(type = "string", format = "binary")
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erreur interne lors de la génération du fichier CSV"
            )
    })
    @GetMapping("/dashboard/csv")
    void exportDashboardToCsv(
            @Parameter(hidden = true) HttpServletResponse response
    ) throws ExportException;

    /**
     * Exporte les données du tableau de bord au format JSON.
     * <p>
     * Cette méthode génère un fichier JSON téléchargeable contenant toutes les données
     * du tableau de bord, incluant les commentaires, les moyennes des notes de libération
     * et de documentation, ainsi que le nombre de retours par mois.
     * </p>
     * <p>
     * Le fichier généré aura un nom au format {@code dashboard_DD-MM-AAAA_HH-mm-ss.json}
     * basé sur la date et l'heure actuelles.
     * </p>
     *
     * @param response la réponse HTTP utilisée pour configurer les en-têtes de téléchargement
     * @return ResponseEntity contenant un objet DashboardDTO avec toutes les données
     *         du tableau de bord au format JSON
     *
     * @see DashboardDTO
     * @see FeedbackDTO
     * @see fr.bpce.digital.outilfeedback.dto.AverageDTO
     * @see fr.bpce.digital.outilfeedback.dto.NbFeedbackDTO
     *
     * @since 1.0
     */
    @Operation(
            summary = "Exporter le tableau de bord au format JSON",
            description = "Retourne toutes les données du tableau de bord au format JSON avec possibilité de téléchargement, incluant les statistiques et moyennes"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Données du tableau de bord retournées avec succès",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DashboardDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erreur interne lors de la récupération des données"
            )
    })
    @GetMapping("/dashboard/json")
    ResponseEntity<DashboardDTO> exportDashboardToJson(
            @Parameter(hidden = true) HttpServletResponse response
    );
}
