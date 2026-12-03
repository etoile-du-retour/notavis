package fr.digital.notavis.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

/**
 * DTO portant les données soumises par l'utilisateur lors de la création d'un feedback.
 *
 * <p>Contraintes de validation appliquées :</p>
 * <ul>
 *   <li>{@code commentaire} — {@link NotNull}, {@link Size}{@code (max = 1000)}</li>
 *   <li>{@code librairie} — {@link NotNull}</li>
 *   <li>{@code noteComposants} — {@link Min}{@code (1)} / {@link Max}{@code (5)}</li>
 *   <li>{@code noteDocumentation} — {@link Min}{@code (1)} / {@link Max}{@code (5)}</li>
 * </ul>
 *
 * <p>Les propriétés JSON inconnues sont ignorées ({@code @JsonIgnoreProperties(ignoreUnknown = true)})
 * pour assurer la tolérance aux évolutions d'API.
 * Les accesseurs, constructeurs et méthodes utilitaires sont générés par Lombok
 * ({@code @Data}, {@code @NoArgsConstructor}, {@code @AllArgsConstructor}).</p>
 *
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonAutoDetect
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeedbackCreationDTO {

    /** Nom de l'application utilisant la librairie évaluée. Optionnel, peut être {@code null}. */
    private String applicationUtilisatrice;

    /** Retour d'expérience de l'utilisateur. Obligatoire, 1000 caractères maximum. */
    @NotNull(message = "Le commentaire est obligatoire")
    @Size(max = 1000, message = "Le commentaire ne peut pas dépasser 1000 caractères")
    private String commentaire;

    /** Identifiant du ticket Jira associé au feedback. Optionnel, peut être {@code null}. */
    private String idTicketJira;

    /** Nom de la librairie ou du composant évalué. Obligatoire. */
    @NotNull(message = "La librairie est obligatoire")
    private String librairie;

    /** Note attribuée au composant. Valeur comprise entre {@code 1} et {@code 5} inclus. */
    @Min(value = 1, message = "La note librairie doit être entre 1 et 5")
    @Max(value = 5, message = "La note librairie doit être entre 1 et 5")
    private int noteComposants;

    /** Note attribuée à la documentation (clarté, complétude, exemples). Valeur comprise entre {@code 1} et {@code 5} inclus. */
    @Min(value = 1, message = "La note documentation doit être entre 1 et 5")
    @Max(value = 5, message = "La note documentation doit être entre 1 et 5")
    private int noteDocumentation;
}
