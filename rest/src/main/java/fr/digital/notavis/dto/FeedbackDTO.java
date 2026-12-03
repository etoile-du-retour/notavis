package fr.digital.notavis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Date;

/**
 * DTO représentant un feedback utilisateur sur une librairie.
 *
 * <p>Utilisé pour le transfert de données entre les couches contrôleur, service
 * et repository. Contraintes de validation appliquées :</p>
 * <ul>
 *   <li>{@code commentaire} — {@link NotNull}, {@link Size}{@code (max = 1000)}</li>
 *   <li>{@code librairie} — {@link NotNull}</li>
 *   <li>{@code noteComposants} — {@link Min}{@code (1)} / {@link Max}{@code (5)}</li>
 *   <li>{@code noteDocumentation} — {@link Min}{@code (1)} / {@link Max}{@code (5)}</li>
 * </ul>
 *
 * <p>{@code dateAjout} est en lecture seule ({@link JsonProperty.Access#READ_ONLY})
 * et définie automatiquement à la persistance.
 * Les accesseurs, constructeurs et méthodes utilitaires sont générés par Lombok
 * ({@code @Data}, {@code @NoArgsConstructor}, {@code @AllArgsConstructor}).</p>
 *
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonAutoDetect
public class FeedbackDTO {

    /** Nom de l'application utilisant la librairie évaluée. Optionnel, peut être {@code null}. */
    private String applicationUtilisatrice;

    /** Retour d'expérience de l'utilisateur. Obligatoire, 1000 caractères maximum. */
    @NotNull(message = "Le commentaire est obligatoire")
    @Size(max = 1000, message = "Le commentaire ne peut pas dépasser 1000 caractères")
    private String commentaire;

    /** Identifiant du ticket Jira associé pour le suivi. Optionnel, peut être {@code null}. */
    private String idTicketJira;

    /** Nom de la librairie ou du composant évalué. Obligatoire. */
    @NotNull(message = "La librairie est obligatoire")
    private String librairie;

    /** Note attribuée au composant (qualité, utilisabilité). Valeur entre {@code 1} et {@code 5} inclus. */
    @Min(value = 1, message = "La note librairie doit être entre 1 et 5")
    @Max(value = 5, message = "La note librairie doit être entre 1 et 5")
    private int noteComposants;

    /** Note attribuée à la documentation (clarté, complétude, exemples). Valeur entre {@code 1} et {@code 5} inclus. */
    @Min(value = 1, message = "La note documentation doit être entre 1 et 5")
    @Max(value = 5, message = "La note documentation doit être entre 1 et 5")
    private int noteDocumentation;

    /**
     * Date de création du feedback, définie automatiquement à la persistance.
     * En lecture seule ({@link JsonProperty.Access#READ_ONLY}) : non modifiable via les API.
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date dateAjout;
}
