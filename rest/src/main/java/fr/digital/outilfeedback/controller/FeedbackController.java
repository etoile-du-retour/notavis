package fr.bpce.digital.outilfeedback.controller;

import fr.bpce.digital.outilfeedback.api.FeedbackApi;
import fr.bpce.digital.outilfeedback.dto.AverageDTO;
import fr.bpce.digital.outilfeedback.dto.FeedbackCreationDTO;
import fr.bpce.digital.outilfeedback.dto.FeedbackDTO;
import fr.bpce.digital.outilfeedback.dto.NbFeedbackDTO;
import fr.bpce.digital.outilfeedback.service.FeedbackService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;

/**
 * Contrôleur REST pour la gestion des feedbacks utilisateurs.
 *
 * <p>Expose les endpoints HTTP permettant :</p>
 * <ul>
 *   <li>La récupération de l'ensemble des feedbacks enregistrés</li>
 *   <li>L'enregistrement d'un nouveau feedback via une requête {@code POST}</li>
 *   <li>La consultation des moyennes de notes des composants et de la documentation, triées par date</li>
 *   <li>La consultation du nombre de feedbacks agrégés par mois</li>
 * </ul>
 *
 * <p>Toutes les routes sont préfixées par {@code /feedback-dev/feedback}.
 * Les données entrantes sont validées via {@link jakarta.validation.Valid} avant traitement.</p>
 *
 * @see FeedbackService
 * @see FeedbackApi
 */
@RestController
@RequestMapping("/feedback-dev")
public class FeedbackController implements FeedbackApi {

    private FeedbackService service;

    /**
     * Construit le contrôleur avec le service métier de gestion des feedbacks.
     *
     * @param service le service délégant les opérations métier sur les feedbacks
     */
    @Autowired
    public FeedbackController(FeedbackService service) {
        this.service = service;
    }

    /**
     * Récupère l'ensemble des feedbacks enregistrés.
     *
     * <p>Implémente {@link FeedbackApi#findAll()} et délègue l'appel à
     * {@link FeedbackService#findAll()}.</p>
     *
     * @return la liste de tous les {@link FeedbackDTO} disponibles ;
     *         une liste vide si aucun feedback n'est enregistré
     */
    @Override
    public List<FeedbackDTO> findAll() {
        return service.findAll();
    }

    /**
     * Enregistre un nouveau feedback utilisateur.
     *
     * <p>Reçoit un {@link FeedbackCreationDTO} validé dans le corps de la requête {@code POST /feedback-dev/addFeedback}
     * et délègue la persistance à {@link FeedbackService#saveFeedback(FeedbackCreationDTO)}.</p>
     *
     * @param createDTO les données du feedback à enregistrer, validées par {@link jakarta.validation.Valid}
     * @return une {@link ResponseEntity} vide avec le statut HTTP {@code 201 Created} en cas de succès ;
     *         {@code 400 Bad Request} si les contraintes de validation ne sont pas respectées
     */
    @Override
    public ResponseEntity<Void> saveFeedback(@RequestBody @Valid FeedbackCreationDTO createDTO)
    {
        service.saveFeedback(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * Récupère les moyennes de notes des composants (librairies), triées par date.
     *
     * <p>Délègue l'appel à {@link FeedbackService#getNoteLibAverageSortByDate()} et encapsule
     * le résultat dans une {@link ResponseEntity} avec le statut {@code 200 OK}.</p>
     *
     * @return une {@link ResponseEntity} contenant la liste des {@link AverageDTO} de notes composants,
     *         triée chronologiquement ; liste vide si aucune donnée n'est disponible
     */
    public ResponseEntity<List<AverageDTO>> getNoteLibAverage() {
        List<AverageDTO> noteLibAverage = service.getNoteLibAverageSortByDate();
        return ResponseEntity.ok(noteLibAverage);
    }

    /**
     * Récupère les moyennes de notes de la documentation, triées par date.
     *
     * <p>Délègue l'appel à {@link FeedbackService#getNoteDocAverageSortByDate()} et encapsule
     * le résultat dans une {@link ResponseEntity} avec le statut {@code 200 OK}.</p>
     *
     * @return une {@link ResponseEntity} contenant la liste des {@link AverageDTO} de notes documentation,
     *         triée chronologiquement ; liste vide si aucune donnée n'est disponible
     */
    public ResponseEntity<List<AverageDTO>> getNoteDocAverage() {
        List<AverageDTO> noteDocAverage = service.getNoteDocAverageSortByDate();
        return ResponseEntity.ok(noteDocAverage);
    }

    /**
     * Récupère le nombre de feedbacks agrégés par mois.
     *
     * <p>Délègue l'appel à {@link FeedbackService#getNbFeedbackByMonth()} et encapsule
     * le résultat dans une {@link ResponseEntity} avec le statut {@code 200 OK}.</p>
     *
     * @return une {@link ResponseEntity} contenant la liste des {@link NbFeedbackDTO}
     *         représentant le volume de feedbacks mois par mois ;
     *         liste vide si aucune donnée n'est disponible
     */
    public ResponseEntity<List<NbFeedbackDTO>> getNbFeedback() {
        List<NbFeedbackDTO> nbFeedback = service.getNbFeedbackByMonth();
        return ResponseEntity.ok(nbFeedback);
    }
}
