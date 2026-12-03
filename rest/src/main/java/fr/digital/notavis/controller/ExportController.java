package fr.digital.notavis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.digital.notavis.api.ExportApi;
import fr.digital.notavis.dto.AverageDTO;
import fr.digital.notavis.dto.DashboardDTO;
import fr.digital.notavis.dto.FeedbackDTO;
import fr.digital.notavis.dto.NbFeedbackDTO;
import fr.digital.notavis.exception.ExportException;
import fr.digital.notavis.service.FeedbackService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

/**
 * Contrôleur REST gérant les exports de données de l'application.
 *
 * <p>Expose des endpoints permettant d'exporter les feedbacks utilisateurs
 * ainsi que les données du tableau de bord dans deux formats :</p>
 * <ul>
 *   <li><b>CSV</b> : fichier téléchargeable, encodé en UTF-8, avec en-têtes de sécurité HTTP.</li>
 *   <li><b>JSON</b> : réponse structurée, téléchargeable via l'en-tête {@code Content-Disposition}.</li>
 * </ul>
 *
 * <p>Les exports CSV appliquent une sanitisation des valeurs afin de prévenir
 * les injections de formules dans les tableurs (CSV Injection).</p>
 *
 * @see FeedbackService
 * @see ExportApi
 */
@RestController
public class ExportController implements ExportApi {

    private final ObjectMapper objectMapper;

    private final FeedbackService service;

    private static final Logger log = LoggerFactory.getLogger(ExportController.class);

    private static final String CONTENT_DISPOSITION_HEADER = "Content-Disposition";
    private static final String DATE_TIME_PATTERN = "dd-MM-yyyy_HH-mm-ss";
    private static final String MONTH_YEAR_FORMAT = "%02d/%d";
    private static final String[] CSV_HEADERS = { "Application", "Commentaire", "Librairie", "Note composants", "Note documentation", "Date" };

    private static final Logger logger = LoggerFactory.getLogger(ExportController.class);

    /**
     * Construit le contrôleur avec les dépendances nécessaires.
     *
     * @param service       le service métier de gestion des feedbacks
     * @param objectMapper  le mapper Jackson utilisé pour la sérialisation JSON des réponses d'erreur
     */
    public ExportController(FeedbackService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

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

    /**
     * Exporte l'ensemble des feedbacks utilisateurs au format CSV.
     *
     * <p>Le fichier généré est encodé en UTF-8 et nommé automatiquement avec un horodatage.
     * Les en-têtes de sécurité HTTP (HSTS, X-Frame-Options, etc.) sont appliqués.
     * En cas d'erreur, une réponse JSON avec le statut 500 est retournée au client.</p>
     *
     * @param response la réponse HTTP dans laquelle le fichier CSV est écrit
     * @throws IOException si une erreur d'écriture survient sur le flux de sortie
     */
    @GetMapping("/notavis/export/csv")
    public void exportFeedbackToCsv(@Parameter(hidden = true) HttpServletResponse response)
            throws IOException {
        try {
            // Configuration sécurisée de la réponse HTTP
            configureSecureHeaders(response);

            // Récupération des données
            List<FeedbackDTO> feedbacks = service.findAll();

            // Écriture du CSV
            writeCsvData(response.getOutputStream(), feedbacks);

        } catch (Exception e) {
            handleExportErrorSafely(response, e);
        }
    }

    /**
     * Gère une erreur d'export sans propager d'exception vers l'appelant.
     *
     * <p>Délègue le traitement à {@link #handleExportError(HttpServletResponse, Exception)}.
     * Si cette méthode lève une {@link ExportException}, une réponse d'erreur JSON minimale
     * est écrite directement dans la réponse HTTP avec le statut 500.</p>
     *
     * @param response la réponse HTTP à utiliser pour écrire la réponse d'erreur
     * @param e        l'exception d'origine ayant déclenché l'erreur d'export
     */
    private void handleExportErrorSafely(HttpServletResponse response, Exception e) {
        try {
            handleExportError(response, e);
        } catch (ExportException ex) {
            log.error("Erreur critique lors de la gestion d'erreur d'export", ex);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Erreur interne du serveur\"}");
            } catch (IOException ioEx) {
                log.error("Impossible d'écrire la réponse d'erreur", ioEx);
            }
        }
    }

    /**
     * Configure les en-têtes HTTP sécurisés pour un export CSV.
     *
     * <p>Définit le type de contenu, le nom du fichier téléchargeable horodaté,
     * ainsi que les en-têtes de sécurité suivants :</p>
     * <ul>
     *   <li>{@code Cache-Control}, {@code Pragma}, {@code Expires} : désactivation du cache</li>
     *   <li>{@code Strict-Transport-Security} : activation du HSTS</li>
     *   <li>{@code X-Content-Type-Options} : prévention du MIME sniffing</li>
     *   <li>{@code X-Frame-Options} : protection contre le clickjacking</li>
     * </ul>
     *
     * @param response la réponse HTTP à configurer
     */
    private void configureSecureHeaders(HttpServletResponse response) {
        response.setContentType("text/csv; charset=UTF-8");
        String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN));
        response.setHeader(CONTENT_DISPOSITION_HEADER, "attachment; filename=\"feedbacks_" + currentDateTime + ".csv\"");

        // Sécurisation supplémentaire des en-têtes + HSTS
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
    }

    /**
     * Écrit les données de feedbacks dans un flux de sortie au format CSV.
     *
     * <p>Les colonnes générées sont : Application, Commentaire, Librairie, Note composants, Note documentation, Date.
     * Les valeurs textuelles sont sanitisées via {@link #sanitizeValue(String)} pour prévenir
     * les injections de formules. Si la liste est nulle ou vide, un fichier CSV vide est produit.</p>
     *
     * @param outputStream le flux de sortie dans lequel écrire le CSV
     * @param feedbacks    la liste des feedbacks à exporter ; peut être nulle ou vide
     * @throws IOException si une erreur d'écriture survient sur le flux
     */
    private void writeCsvData(OutputStream outputStream, List<FeedbackDTO> feedbacks) throws IOException {
        try (OutputStreamWriter osw = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(osw,
                                                    CSVFormat.Builder.create(CSVFormat.DEFAULT)
                                                            .setHeader(CSV_HEADERS)
                                                            .setRecordSeparator("\n").get())) {

            // Validation des données avant traitement
            if (feedbacks == null || feedbacks.isEmpty()) {
                csvPrinter.flush();
                return;
            }

            // Boucle sur les données avec gestion sécurisée
            for (FeedbackDTO feedback : feedbacks) {
                if (feedback != null) {
                    csvPrinter.printRecord(
                            sanitizeValue(feedback.getApplicationUtilisatrice()),
                            sanitizeValue(feedback.getCommentaire()),
                            sanitizeValue(feedback.getLibrairie()),
                            feedback.getNoteComposants() != 0 ? String.valueOf(feedback.getNoteComposants()) : "",
                            feedback.getNoteDocumentation() != 0 ? String.valueOf(feedback.getNoteDocumentation()) : "",
                            feedback.getDateAjout() != null ? formatDate(feedback.getDateAjout()) : ""
                    );
                }
            }

            csvPrinter.flush();
        }
    }

    /**
     * Gère une erreur survenue lors d'un export en réinitialisant la réponse HTTP
     * et en écrivant une réponse d'erreur JSON avec le statut 500.
     *
     * <p>En cas d'échec de l'écriture JSON, un fallback texte brut est tenté via
     * {@link #writeErrorFallback(HttpServletResponse)}. Dans tous les cas,
     * une {@link ExportException} est levée à la fin pour signaler l'échec à l'appelant.</p>
     *
     * @param response la réponse HTTP à réinitialiser et dans laquelle écrire l'erreur
     * @param e        l'exception d'origine ayant provoqué l'erreur d'export
     * @throws ExportException systématiquement levée après traitement de l'erreur
     */
    private void handleExportError(HttpServletResponse response, Exception e) throws ExportException {
        try {
            response.reset();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json; charset=UTF-8");

            writeJsonErrorResponse(response); // Appel de la méthode extraite

        } catch (IOException ioException) {
            // Log l'erreur lors de la tentative d'écriture de la réponse JSON d'erreur.
            // C'est une condition critique car on n'arrive même pas à informer l'utilisateur
            // du problème d'export initial.
            logger.error("Erreur critique lors de la génération de la réponse d'erreur JSON pour l'export CSV.", ioException);

            // Si on ne peut pas écrire de réponse JSON, tentez une réponse basique texte.
            try {
                writeErrorFallback(response);
            } catch (IOException fallbackException) {
                // C'est encore plus grave : on n'arrive même pas à écrire une réponse d'erreur basique.
                // À ce stade, il y a probablement un problème sous-jacent avec le flux de réponse du serveur.
                // Le log est essentiel ici pour comprendre pourquoi même le fallback a échoué.
                logger.error("Échec ultime : impossible d'écrire une réponse d'erreur même avec le fallback pour l'export CSV.", fallbackException);
                // Il n'y a pas grand-chose de plus à faire ici, l'application est dans un état de traitement d'erreur très problématique.
            }
        }

        throw new ExportException("Erreur lors de l'export des feedbacks", e);
    }

    /**
     * Écrit une réponse d'erreur structurée au format JSON dans le flux de sortie de la réponse HTTP.
     *
     * <p>La réponse JSON contient les champs {@code error} et {@code timestamp}.
     * En cas d'échec de la sérialisation JSON, un fallback texte brut est tenté via
     * {@link #writeErrorFallback(HttpServletResponse)}. Si le fallback échoue également,
     * une {@link IOException} encapsulant les deux causes est propagée.</p>
     *
     * @param response la réponse HTTP dans laquelle écrire le corps JSON d'erreur
     * @throws IOException si l'écriture JSON et le fallback ont tous les deux échoué
     */
    private void writeJsonErrorResponse(HttpServletResponse response) throws IOException {
        try (OutputStream outputStream = response.getOutputStream()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors de l'export");
            errorResponse.put("timestamp", LocalDateTime.now().toString());

            objectMapper.writeValue(outputStream, errorResponse);
        } catch (IOException jsonException) {
            // Log de l'échec initial. C'est le point clé pour le débogage.
            logger.warn("Échec de l'écriture de la réponse JSON d'erreur, tentative de fallback.", jsonException);

            try {
                // Tentative de fallback avec une réponse texte simple.
                writeErrorFallback(response);

                // SI ON ARRIVE ICI : Le fallback a réussi.
                // On a écrit une réponse d'erreur au client et loggué le problème.
                // La mission est accomplie. Il ne faut PAS relancer d'exception.

            } catch (IOException fallbackException) {
                // CORRECTION : On ne loggue PAS ici.
                // On se contente de relancer l'exception pour que le gestionnaire global
                // puisse la logguer une seule et unique fois.

                // On relance une exception qui informe de l'échec de la double tentative.
                // La 'fallbackException' est la cause de l'échec final et préserve la stack trace.
                throw new IOException("Impossible d'écrire une réponse d'erreur (JSON puis fallback ont échoué)", fallbackException);
            }
        }
    }

    /**
     * Écrit une réponse d'erreur minimale en texte brut lorsque la génération JSON a échoué.
     *
     * <p>Cette méthode constitue le dernier recours pour informer le client d'une erreur.
     * Elle écrit directement un objet JSON statique sous forme de chaîne de caractères,
     * sans passer par un sérialiseur.</p>
     *
     * @param response la réponse HTTP dans laquelle écrire le message d'erreur de secours
     * @throws IOException si une erreur d'écriture survient sur le flux de sortie
     */
    private void writeErrorFallback(HttpServletResponse response) throws IOException {
        try (OutputStreamWriter errorWriter = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8)) {
            errorWriter.write("{\"error\":\"Erreur critique lors de l'export\"}");
            errorWriter.flush();
        }
    }

    /**
     * Sanitise une valeur textuelle destinée à être insérée dans un fichier CSV.
     *
     * <p>Protège contre les injections de formules (CSV Injection) en préfixant d'un espace
     * toute valeur commençant par les caractères {@code =}, {@code +}, {@code -} ou {@code @},
     * qui sont interprétés comme des formules par les tableurs (Excel, LibreOffice Calc, etc.).
     * Les valeurs nulles ou vides sont retournées sous forme de chaîne vide.</p>
     *
     * @param value la valeur brute à sanitiser
     * @return la valeur sanitisée, ou une chaîne vide si la valeur est nulle ou vide
     */
    private String sanitizeValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "";
        }

        // Suppression des caractères potentiellement dangereux pour Excel
        String sanitized = value.trim();

        // Si la valeur commence par des caractères de formule, on ajoute un espace
        if (sanitized.startsWith("=") || sanitized.startsWith("+") ||
            sanitized.startsWith("-") || sanitized.startsWith("@")) {
            sanitized = " " + sanitized;
        }

        return sanitized;
    }

    /**
     * Formate un objet {@link Date} en chaîne de caractères lisible pour l'export CSV.
     *
     * <p>La conversion s'effectue via {@link java.time.Instant} et le fuseau horaire système.
     * Le format de sortie est {@code dd/MM/yyyy HH:mm:ss}.</p>
     *
     * @param date la date à formater ; si nulle, une chaîne vide est retournée
     * @return la date formatée sous forme de chaîne, ou {@code ""} si la date est nulle
     */
    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        // Conversion Date vers LocalDateTime
        LocalDateTime localDateTime = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        return localDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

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

    /**
     * Exporte l'ensemble des feedbacks utilisateurs au format JSON.
     *
     * <p>La réponse est accompagnée d'un en-tête {@code Content-Disposition} pour déclencher
     * le téléchargement côté client. Le nom du fichier est horodaté automatiquement.</p>
     *
     * @param response la réponse HTTP utilisée pour positionner l'en-tête de téléchargement
     * @return une {@link ResponseEntity} contenant la liste des feedbacks sérialisée en JSON
     */
    @GetMapping("/notavis/export/json")
    public ResponseEntity<List<FeedbackDTO>> exportFeedbackToJson(@Parameter(hidden = true) HttpServletResponse response) {
        String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN));
        response.setHeader(CONTENT_DISPOSITION_HEADER, "attachment; filename=\"feedbacks_" + currentDateTime + ".json\"");

        List<FeedbackDTO> feedbacks = service.findAll();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(feedbacks);
    }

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

    /**
     * Exporte les données complètes du tableau de bord au format CSV.
     *
     * <p>Le fichier CSV généré est structuré en quatre sections distinctes :</p>
     * <ol>
     *   <li>Liste des feedbacks (application, commentaire, librairie, notes, date)</li>
     *   <li>Moyennes des notes composants par mois et par librairie</li>
     *   <li>Moyennes des notes documentation par mois et par librairie</li>
     *   <li>Nombre d'avis par mois et par librairie</li>
     * </ol>
     *
     * <p>Les erreurs d'accès aux données, d'écriture et les erreurs runtime sont interceptées
     * individuellement, loggées, puis déléguées à {@link #handleExportError(HttpServletResponse, Exception)}.</p>
     *
     * @param response la réponse HTTP dans laquelle le fichier CSV est écrit
     * @throws ExportException si une erreur survient lors de la génération ou de l'écriture du CSV
     */
    @GetMapping("/notavis/export/dashboard/csv")
    public void exportDashboardToCsv(@Parameter(hidden = true) HttpServletResponse response) throws ExportException {
        try {
            // La configuration de la réponse ne change pas
            response.setContentType("text/csv; charset=UTF-8");
            String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN));
            response.setHeader(CONTENT_DISPOSITION_HEADER, "attachment; filename=\"dashboard_" + currentDateTime + ".csv\"");

            // Sécurisation supplémentaire des en-têtes
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Expires", "0");

            // La récupération des données ne change pas
            List<FeedbackDTO> feedbacks = service.findAll();
            List<AverageDTO> noteMoyenneComposants = service.getNoteMoyenneComposantsSortByDate();
            List<AverageDTO> noteMoyenneDocumentation = service.getNoteMoyenneDocumentationSortByDate();
            List<NbFeedbackDTO> nbAvis = service.getNbFeedbackByMonth();

            // Utilisation de OutputStreamWriter
            try (OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8)) {
                // Section 1: Feedbacks
                writer.write("=== FEEDBACKS ===\n");
                writer.write("Application,Commentaire,Librairie,Note composants,Note documentation,Date\n");
                for (FeedbackDTO feedback : feedbacks) {
                    String line = formatCsvLine(
                            feedback.getApplicationUtilisatrice(),
                            feedback.getCommentaire(),
                            feedback.getLibrairie(),
                            feedback.getNoteComposants(),
                            feedback.getNoteDocumentation(),
                            feedback.getDateAjout() != null ? feedback.getDateAjout().toString() : ""
                    );
                    writer.write(line + "\n");
                }

                writer.write("\n");

                // Section 2 : Moyennes librairie
                writer.write("=== MOYENNE NOTES COMPOSANTS ===\n");
                writer.write("Mois/Année, Moyenne, Librairie\n");
                for (AverageDTO average : noteMoyenneComposants) {
                    String line = formatCsvLine(
                            String.format(MONTH_YEAR_FORMAT, average.getMois(), average.getAnnee()),
                            String.format("%.2f / 5", average.getMoyenne()),
                            average.getLibrairie()
                    );
                    writer.write(line + "\n");
                }

                writer.write("\n");

                // Section 3 : Moyennes documentation
                writer.write("=== MOYENNE NOTES DOCUMENTATION ===\n");
                writer.write("Mois/Année, Moyenne, Librairie\n");
                for (AverageDTO average : noteMoyenneDocumentation) {
                    String line = formatCsvLine(
                            String.format(MONTH_YEAR_FORMAT, average.getMois(), average.getAnnee()),
                            String.format("%.2f / 5", average.getMoyenne()),
                            average.getLibrairie()
                    );
                    writer.write(line + "\n");
                }

                writer.write("\n");

                // Section 4 : Nombre d'avis
                writer.write("=== NOMBRE D'AVIS ===\n");
                writer.write("Mois/Année,Nombre d'avis,Librairie\n");
                for (NbFeedbackDTO nbFeedback : nbAvis) {
                    String line = formatCsvLine(
                            String.format(MONTH_YEAR_FORMAT, nbFeedback.getMois(), nbFeedback.getAnnee()),
                            nbFeedback.getCountFeedback(),
                            nbFeedback.getLibrairie()
                    );
                    writer.write(line + "\n");
                }

                writer.flush();
            }
        } catch (DataAccessException dataException) {
            // Erreur d'accès aux données
            logger.error("Erreur d'accès aux données lors de l'export du dashboard", dataException);
            handleExportError(response, dataException);
        } catch (IOException ioException) {
            // Erreur d'écriture dans la réponse
            logger.error("Erreur d'écriture lors de l'export du dashboard", ioException);
            handleExportError(response, ioException);
        } catch (IllegalArgumentException argException) {
            // Erreur de formatage ou paramètres invalides
            logger.error("Erreur de paramètres lors de l'export du dashboard", argException);
            handleExportError(response, argException);
        } catch (RuntimeException runtimeException) {
            // Autres erreurs runtime non prévues
            logger.error("Erreur runtime inattendue lors de l'export du dashboard", runtimeException);
            handleExportError(response, runtimeException);
        }
    }

    /**
     * Formate un ensemble de valeurs en une ligne CSV correctement échappée.
     *
     * <p>Utilise {@link CSVPrinter} avec le format {@link CSVFormat#DEFAULT} pour garantir
     * l'échappement des guillemets et des virgules. La ligne est construite en mémoire
     * via un {@link StringWriter}, et le saut de ligne final est supprimé avant retour.</p>
     *
     * @param values les valeurs à inclure dans la ligne CSV ; peuvent être de tout type
     * @return la ligne CSV formatée, sans saut de ligne final
     * @throws IOException si une erreur survient lors de l'écriture dans le {@link StringWriter}
     */
    private String formatCsvLine(Object... values) throws IOException {
        // On utilise un StringWriter pour écrire la ligne en mémoire
        try (
                StringWriter stringWriter = new StringWriter();
                // On configure le CSVPrinter pour écrire dans notre StringWriter
                CSVPrinter csvPrinter = new CSVPrinter(stringWriter, CSVFormat.DEFAULT)
        ) {
            // On écrit une seule ligne de données
            csvPrinter.printRecord(values);
            // On retourne la chaîne générée, en enlevant le saut de ligne final ajouté par la bibliothèque
            return stringWriter.toString().trim();
        }
    }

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

    /**
     * Exporte les données complètes du tableau de bord au format JSON.
     *
     * <p>Agrège les feedbacks, les moyennes des notes composants et documentation,
     * ainsi que le nombre d'avis par mois dans un objet {@link DashboardDTO} unique.
     * La réponse est accompagnée d'un en-tête {@code Content-Disposition} pour déclencher
     * le téléchargement côté client avec un nom de fichier horodaté.</p>
     *
     * @param response la réponse HTTP utilisée pour positionner l'en-tête de téléchargement
     * @return une {@link ResponseEntity} contenant le {@link DashboardDTO} sérialisé en JSON
     */
    @GetMapping("/notavis/export/dashboard/json")
    public ResponseEntity<DashboardDTO> exportDashboardToJson(@Parameter(hidden = true) HttpServletResponse response) {
        String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN));
        response.setHeader(CONTENT_DISPOSITION_HEADER, "attachment; filename=\"dashboard_" + currentDateTime + ".json\"");

        // Récupérer toutes les données
        List<FeedbackDTO> feedbacks = service.findAll();
        List<AverageDTO> noteMoyenneComposants = service.getNoteMoyenneComposantsSortByDate();
        List<AverageDTO> noteMoyenneDocumentation = service.getNoteMoyenneDocumentationSortByDate();
        List<NbFeedbackDTO> nbAvis = service.getNbFeedbackByMonth();

        DashboardDTO dashboardData = new DashboardDTO(feedbacks, noteMoyenneComposants, noteMoyenneDocumentation, nbAvis);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(dashboardData);
    }
}
