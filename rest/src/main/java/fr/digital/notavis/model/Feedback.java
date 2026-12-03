package fr.digital.notavis.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Entité JPA représentant un feedback utilisateur, mappée à la table {@code Feedback}.
 *
 * <p>Encapsule le retour d'expérience d'un utilisateur sur une librairie et sa documentation.
 * Contraintes métier appliquées :</p>
 * <ul>
 *   <li>{@code noteDocumentation} et {@code noteComposants} — {@link Min}{@code (0)} / {@link Max}{@code (5)}</li>
 *   <li>{@code dateAjout} — définie automatiquement à la persistance via {@link CreationTimestamp},
 *       sérialisée au format {@code dd/MM/yyyy HH:mm} (locale {@code fr_FR})</li>
 *   <li>{@code idFeedback} — clé primaire auto-générée ({@link GenerationType#IDENTITY})</li>
 * </ul>
 *
 * <p>Les accesseurs sont générés par Lombok ({@code @Getter}, {@code @Setter}).
 * La désérialisation JSON est gérée par {@link JsonCreator}.</p>
 *
 * @see CreationTimestamp
 * @see JsonCreator
 * @since 1.0
 */
@Entity
@Table(name = "Feedback")
public class Feedback {

    /** Clé primaire auto-générée ({@link GenerationType#IDENTITY}). Immuable après persistance. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    @Setter
    private Integer idFeedback;

    /** Nom de l'application utilisant la librairie évaluée. Optionnel. */
    @Getter
    @Setter
    private String applicationUtilisatrice;

    /** Retour d'expérience libre de l'utilisateur (suggestions, problèmes, appréciations). */
    @Getter
    @Setter
    private String commentaire;

    /** Référence optionnelle à un ticket Jira pour la traçabilité. */
    @Getter
    @Setter
    private String idTicketJira;

    /** Nom de la librairie ou du composant évalué. */
    @Getter
    @Setter
    private String librairie;

    /** Note de la documentation (clarté, complétude, exemples). Valeur entre {@code 0} et {@code 5} inclus. */
    @Getter
    @Setter
    @Min(0)
    @Max(5)
    private int noteDocumentation;

    /** Note du composant (utilisabilité, performance, fonctionnalités). Valeur entre {@code 0} et {@code 5} inclus. */
    @Getter
    @Setter
    @Min(0)
    @Max(5)
    private int noteComposants;

    /**
     * Date de création du feedback, définie automatiquement à la persistance
     * via {@link CreationTimestamp}. Sérialisée au format {@code dd/MM/yyyy HH:mm} (locale {@code fr_FR}).
     */
    @Getter
    @Setter
    @JsonSerialize(as = Date.class)
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "dd/MM/yyyy HH:mm",
            locale = "fr_FR")
    @CreationTimestamp
    private Date dateAjout;

    /** Constructeur par défaut requis par JPA pour l'instanciation des entités. */
    public Feedback() {}

    /**
     * Constructeur utilisé par Jackson ({@link JsonCreator}) pour la désérialisation JSON.
     *
     * <p>{@code dateAjout} peut être fournie mais sera écrasée par {@link CreationTimestamp}
     * lors de la persistance.</p>
     *
     * @param applicationUtilisatrice l'application source du feedback
     * @param commentaire             le texte du commentaire utilisateur
     * @param idTicketJira            l'identifiant Jira associé ; optionnel
     * @param librairie               la librairie évaluée
     * @param noteDocumentation                 la note de la documentation (0–5)
     * @param noteComposants                 la note du composant (0–5)
     * @param dateAjout               la date d'ajout ; écrasée par {@link CreationTimestamp} à la persistance
     */
    @JsonCreator
    public Feedback(
            @JsonProperty("applicationUtilisatrice") String applicationUtilisatrice,
            @JsonProperty("commentaire") String commentaire,
            @JsonProperty("idTicketJira") String idTicketJira,
            @JsonProperty("librairie") String librairie,
            @JsonProperty("noteDocumentation") int noteDocumentation,
            @JsonProperty("noteComposants") int noteComposants,
            @JsonProperty("dateAjout") Date dateAjout) {
        this.applicationUtilisatrice = applicationUtilisatrice;
        this.commentaire = commentaire;
        this.idTicketJira = idTicketJira;
        this.librairie = librairie;
        this.noteDocumentation = noteDocumentation;
        this.noteComposants = noteComposants;
        this.dateAjout = dateAjout;
    }
}
