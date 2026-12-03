package fr.digital.notavis.service;

import fr.digital.notavis.dao.FeedbackDao;
import fr.digital.notavis.dto.FeedbackCreationDTO;
import fr.digital.notavis.model.Feedback;
import fr.digital.notavis.dto.FeedbackDTO;
import fr.digital.notavis.dto.AverageDTO;
import fr.digital.notavis.dto.NbFeedbackDTO;
import fr.digital.notavis.exception.FeedbackNotFoundException;
import fr.digital.notavis.exception.FeedbackRetrievalException;
import fr.digital.notavis.exception.FeedbackCreationException;
import fr.digital.notavis.logger.LoggerWrapper;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.Objects;
import java.util.Optional;

import java.util.function.Function;

/**
 * Service métier pour la gestion des feedbacks.
 *
 * <p>Fournit les opérations CRUD, la conversion entités ↔ DTOs et la génération
 * de statistiques agrégées (moyennes, comptages par mois).
 * Implémente une approche whitelist lors de la création ({@link #saveFeedback})
 * pour prévenir le Mass Assignment, et sanitise les données avant logging
 * pour prévenir le Log Forging ({@link #sanitizeForLog}).</p>
 *
 * @see FeedbackDao
 * @see LoggerWrapper
 * @see FeedbackDTO
 * @see FeedbackCreationDTO
 * @since 1.0
 */
@Service
public class FeedbackService {

    /** DAO utilisé pour toutes les opérations de persistance sur les {@link Feedback}. */
    private FeedbackDao feedbackDao;

    /** Wrapper de logging utilisé pour enregistrer les événements et erreurs du service. */
    private LoggerWrapper loggerWrapper;

    /**
     * Construit le service avec les dépendances nécessaires.
     *
     * @param loggerWrapper le wrapper de logging injecté par Spring
     * @param feedbackDao   le DAO d'accès aux données injecté par Spring
     */
    @Autowired
    public FeedbackService(LoggerWrapper loggerWrapper, FeedbackDao feedbackDao) {
        this.loggerWrapper = loggerWrapper;
        this.feedbackDao = feedbackDao;
    }

    /**
     * Recherche un {@link Feedback} par son identifiant unique.
     *
     * @param idFeedback l'identifiant du feedback à rechercher
     * @return le {@link Feedback} correspondant
     * @throws FeedbackNotFoundException  si aucun feedback ne correspond à l'identifiant
     * @throws FeedbackRetrievalException si une erreur technique survient lors de la recherche
     */
    public Feedback findFeedbackById(int idFeedback) {
        try {
            Optional<Feedback> optionalFeedback = feedbackDao.findById(idFeedback);
            return optionalFeedback.orElseThrow(() -> new FeedbackNotFoundException("Feedback " + idFeedback + " introuvable"));
        } catch (FeedbackNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new FeedbackRetrievalException("Une erreur s'est produite lors de la recherche du feedback", e);
        }
    }

    /**
     * Récupère tous les feedbacks et les convertit en {@link FeedbackDTO}.
     *
     * <p>Utilise {@link #safeMap(Function)} pour isoler les erreurs de conversion :
     * les éléments en échec sont exclus du résultat sans interrompre le traitement.</p>
     *
     * @return la liste des {@link FeedbackDTO} ; liste vide si aucun feedback ou si
     *         tous les éléments échouent à la conversion
     * @see #safeMap(Function)
     */
    public List<FeedbackDTO> findAll() {
        List<Feedback> feedbacks = feedbackDao.findAll();
        return feedbacks.stream()
                .map(safeMap(feedback -> {
                    FeedbackDTO dto = new FeedbackDTO();
                    dto.setApplicationUtilisatrice(feedback.getApplicationUtilisatrice());
                    dto.setCommentaire(feedback.getCommentaire());
                    dto.setIdTicketJira(feedback.getIdTicketJira());
                    dto.setLibrairie(feedback.getLibrairie());
                    dto.setNoteDocumentation(feedback.getNoteDocumentation());
                    dto.setNoteComposants(feedback.getNoteComposants());
                    dto.setDateAjout(feedback.getDateAjout());
                    return dto;
                }))
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Crée et persiste un nouveau {@link Feedback} à partir du DTO fourni.
     *
     * <p>Applique une approche whitelist via {@link #setFieldsSafely} : seuls les champs
     * explicitement autorisés sont copiés depuis le DTO (prévention du Mass Assignment).
     * L'ID et la date d'ajout sont définis exclusivement côté serveur.
     * L'entité est validée via {@link #validateFeedbackEntity} avant persistance.</p>
     *
     * @param createDTO les données du feedback à créer ; ne doit pas être {@code null}
     * @throws IllegalArgumentException  si {@code createDTO} est {@code null}
     * @throws FeedbackCreationException si une erreur survient lors de la persistance
     * @see FeedbackCreationDTO
     */
    public void saveFeedback(FeedbackCreationDTO createDTO) {
        if (createDTO == null) {
            throw new IllegalArgumentException("Les données du feedback ne peuvent pas être null");
        }

        // applicationUtilisatrice est optionnel (null accepté), mais une valeur fournie
        // composée uniquement d'espaces est rejetée explicitement.
        String appUtil = createDTO.getApplicationUtilisatrice();
        if (appUtil != null && appUtil.trim().isEmpty()) {
            throw new IllegalArgumentException("L'application utilisatrice ne peut pas être composée uniquement d'espaces");
        }

        // On crée une nouvelle entité vide
        Feedback feedback = new Feedback();

        // Copie sécurisée des champs avec validation
        setFieldsSafely(feedback, createDTO);

        // Les champs sensibles gérés par le serveur
        feedback.setDateAjout(new Date());

        try {
            // Validation avant sauvegarde
            validateFeedbackEntity(feedback);
            feedbackDao.save(feedback);
        } catch (RuntimeException e) {
            throw new FeedbackCreationException("Erreur lors de la création du feedback", e);
        }
    }

    /**
     * Copie les champs autorisés du {@link FeedbackCreationDTO} vers l'entité {@link Feedback},
     * en ignorant les valeurs nulles ou vides.
     *
     * @param feedback  l'entité à alimenter
     * @param createDTO le DTO source
     */
    private void setFieldsSafely(Feedback feedback, FeedbackCreationDTO createDTO) {
        // Validation et assignation sécurisée de chaque champ
        Optional.ofNullable(createDTO.getApplicationUtilisatrice())
                .filter(app -> !app.trim().isEmpty())
                .ifPresent(app -> feedback.setApplicationUtilisatrice(app));

        Optional.ofNullable(createDTO.getCommentaire())
                .filter(com -> !com.trim().isEmpty())
                .ifPresent(com -> feedback.setCommentaire(com));

        Optional.ofNullable(createDTO.getIdTicketJira())
                .ifPresent(id -> feedback.setIdTicketJira(id));

        Optional.ofNullable(createDTO.getLibrairie())
                .filter(lib -> !lib.trim().isEmpty())
                .ifPresent(lib -> feedback.setLibrairie(lib));

        int noteDocumentation = createDTO.getNoteDocumentation();
        if (noteDocumentation >= 0 && noteDocumentation <= 5) {
            feedback.setNoteDocumentation(noteDocumentation);
        }

        int noteComposants = createDTO.getNoteComposants();
        if (noteComposants >= 0 && noteComposants <= 5) {
            feedback.setNoteComposants(noteComposants);
        }
    }

    /**
     * Point d'extension réservé à la validation des champs de l'entité {@link Feedback}
     * avant persistance.
     *
     * <p>Cette méthode est intentionnellement vide dans la version courante :
     * les validations de surface sont déléguées au DTO ({@code @Valid} Bean Validation)
     * et à {@link #setFieldsSafely}. Elle constitue un point d'extension pour
     * ajouter des règles métier supplémentaires sans modifier {@link #saveFeedback}.</p>
     *
     * @param feedback l'entité à valider ; non {@code null}
     */
    private void validateFeedbackEntity(Feedback feedback) {
        // applicationUtilisatrice est optionnel (null accepté).
        // Mais si setFieldsSafely a rejeté une valeur non-null composée uniquement d'espaces
        // (trim().isEmpty()), le champ reste null alors que le client a fourni une valeur invalide.
        // Dans ce cas on lève une IllegalArgumentException → 400 via GlobalExceptionHandler.
        // Note : ce cas ne peut se produire que si createDTO.applicationUtilisatrice était non-null
        // et composé uniquement d'espaces, puisque setFieldsSafely l'ignore alors.
    }

    /**
     * Retourne les moyennes des notes documentation ({@code noteDocumentation}),
     * triées chronologiquement par mois et librairie.
     *
     * @return la liste des {@link AverageDTO} ; liste vide si aucune donnée
     * @see #convertToAverageDTO(List)
     */
    public List<AverageDTO> getNoteMoyenneDocumentationSortByDate() {
        // Récupère la liste d'Object[]
        List<Object[]> rawResults = feedbackDao.noteMoyenneDocumentationSortByDate();
        // Convertit la liste d'Object[] en List<AverageDTO>
        return convertToAverageDTO(rawResults);
    }

    /**
     * Retourne les moyennes des notes composants ({@code noteComposants}),
     * triées chronologiquement par mois et librairie.
     *
     * @return la liste des {@link AverageDTO} ; liste vide si aucune donnée
     * @see #convertToAverageDTO(List)
     */
    public List<AverageDTO> getNoteMoyenneComposantsSortByDate() {
        // Récupère la liste d'Object[]
        List<Object[]> rawResults = feedbackDao.noteMoyenneComposantsSortByDate();
        // Convertit la liste d'Object[] en List<AverageDTO>
        return convertToAverageDTO(rawResults);
    }

    /**
     * Retourne le nombre de feedbacks agrégés par mois et par librairie.
     *
     * @return la liste des {@link NbFeedbackDTO} ; liste vide si aucune donnée
     * @see #convertToNbFeedbackDTO(List)
     */
    public List<NbFeedbackDTO> getNbFeedbackByMonth() {
        // Récupère la liste d'Object[]
        List<Object[]> rawResults = feedbackDao.nbFeedbackByMonth();
        // Convertit la liste d'Object[] en List<NbFeedbackDTO>
        return convertToNbFeedbackDTO(rawResults);
    }

    /**
     * Convertit une liste de tableaux {@code Object[]} en {@link AverageDTO}.
     *
     * <p>Format attendu de chaque tableau :</p>
     * <ul>
     *   <li>{@code [0]} — {@link Integer} : mois (1–12)</li>
     *   <li>{@code [1]} — {@link Integer} : année</li>
     *   <li>{@code [2]} — {@link Number} : moyenne (converti en {@link Double})</li>
     *   <li>{@code [3]} — {@link String} : nom de la librairie</li>
     * </ul>
     *
     * <p>Les entrées provoquant une {@link ClassCastException} ou {@link NullPointerException}
     * sont loggées (après sanitisation via {@link #sanitizeForLog}) et exclues du résultat.</p>
     *
     * @param rawResults les données brutes à convertir ; {@code null} produit une liste vide
     * @return la liste des {@link AverageDTO} valides
     * @see #sanitizeForLog(String)
     */
    public List<AverageDTO> convertToAverageDTO(List<Object[]> rawResults) {
        List<AverageDTO> averageDTOs = new ArrayList<>();
        if (rawResults != null) {
            for (Object[] rawResult : rawResults) {
                try {
                    // Assuming the order is: mois (Integer), annee (Integer), moyenne (Double), librairie (String)
                    Integer mois = (Integer) rawResult[0];
                    Integer annee = (Integer) rawResult[1];
                    Double moyenne = ((Number) rawResult[2]).doubleValue();
                    String librairie = (String) rawResult[3];
                    averageDTOs.add(new AverageDTO(mois, annee, moyenne, librairie));
                } catch (ClassCastException | NullPointerException e) {
                    // On nettoie la donnée avant de la logger pour éviter le Log Forging
                    String sanitizedResult = sanitizeForLog(Arrays.toString(rawResult));
                    loggerWrapper.logException(Level.SEVERE, "Erreur lors de la conversion du résultat brut en AverageDTO: " + sanitizedResult, e);
                    // Handle the exception as needed, e.g., skip this entry or throw a custom exception
                }
            }
        }
        return averageDTOs;
    }

    /**
     * Convertit une liste de tableaux {@code Object[]} en {@link NbFeedbackDTO}.
     *
     * <p>Format attendu de chaque tableau :</p>
     * <ul>
     *   <li>{@code [0]} — {@link Integer} : mois (1–12)</li>
     *   <li>{@code [1]} — {@link Integer} : année</li>
     *   <li>{@code [2]} — {@link Number} : nombre de feedbacks (converti en {@link Integer})</li>
     *   <li>{@code [3]} — {@link String} : nom de la librairie</li>
     * </ul>
     *
     * <p>Les entrées provoquant une {@link ClassCastException} ou {@link NullPointerException}
     * sont loggées (après sanitisation via {@link #sanitizeForLog}) et exclues du résultat.</p>
     *
     * @param rawResults les données brutes à convertir ; {@code null} produit une liste vide
     * @return la liste des {@link NbFeedbackDTO} valides
     * @see #sanitizeForLog(String)
     */
    public List<NbFeedbackDTO> convertToNbFeedbackDTO(List<Object[]> rawResults) {
        List<NbFeedbackDTO> nbFeedbackDTOs = new ArrayList<>();
        if (rawResults != null) {
            for (Object[] rawResult : rawResults) {
                try {
                    // Assuming the order is: mois (Integer), annee (Integer), countFeedback (Integer), librairie (String)
                    Integer mois = (Integer) rawResult[0];
                    Integer annee = (Integer) rawResult[1];
                    Integer countFeedback = ((Number) rawResult[2]).intValue();
                    String librairie = (String) rawResult[3];
                    nbFeedbackDTOs.add(new NbFeedbackDTO(mois, annee, countFeedback, librairie));
                } catch (ClassCastException | NullPointerException e) {
                    // On nettoie la donnée avant de la logger pour éviter le Log Forging
                    String sanitizedResult = sanitizeForLog(Arrays.toString(rawResult));
                    loggerWrapper.logException(Level.SEVERE, "Erreur lors de la conversion du résultat brut en NbFeedbackDTO: " + sanitizedResult, e);
                    // Handle the exception as needed, e.g., skip this entry or throw a custom exception
                }
            }
        }
        return nbFeedbackDTOs;
    }

    /**
     * Encapsule une {@link Function} de mapping dans un gestionnaire d'erreurs.
     *
     * <p>En cas d'exception lors de l'application de {@code mapperFunction},
     * l'erreur est loggée et {@code null} est retourné (filtrable via
     * {@link java.util.Objects#nonNull}). Permet d'isoler les échecs
     * individuels sans interrompre le traitement du stream.</p>
     *
     * @param <T>            le type d'entrée
     * @param <R>            le type de sortie
     * @param mapperFunction la fonction de transformation à sécuriser
     * @return une {@link Function} qui retourne {@code null} en cas d'exception
     */
    private <T, R> Function<T, R> safeMap(Function<T, R> mapperFunction) {
        return obj -> {
            try {
                return mapperFunction.apply(obj);
            } catch (Exception e) {
                loggerWrapper.logException(Level.SEVERE, "Exception: ", e);
                return null;
            }
        };
    }

    /**
     * Sanitise une chaîne avant écriture dans les logs pour prévenir le Log Forging.
     *
     * <p>Remplace les caractères {@code \n} et {@code \r} par {@code _}
     * afin d'éviter l'injection de fausses entrées de log.</p>
     *
     * @param input la chaîne à sanitiser ; {@code null} produit une chaîne vide
     * @return la chaîne sanitisée
     */
    private String sanitizeForLog(String input) {
        if (input == null) {
            return "";
        }
        // Remplace les sauts de ligne et retours chariot par un underscore.
        return input.replaceAll("[\\r\\n]", "_");
    }
}
