package fr.bpce.digital.outilfeedback.dto;

import lombok.Data;
import lombok.NonNull;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

/**
 * DTO représentant le nombre de feedbacks agrégés par mois, année et librairie.
 *
 * <p>Utilisé pour transférer les résultats des requêtes de comptage JPA
 * vers les couches service et contrôleur.
 * Les accesseurs, {@code equals}, {@code hashCode} et {@code toString} sont
 * générés par Lombok ({@code @Data}).
 * La sérialisation JSON est gérée par {@code @JsonAutoDetect}.</p>
 *
 * <p>Le champ {@code librairie} est annoté {@link NonNull} : il ne peut pas être
 * {@code null} et est initialisé à une chaîne vide par le constructeur par défaut.</p>
 */
@Data
@JsonAutoDetect
public class NbFeedbackDTO {

    /** Mois de la période d'agrégation (1–12). Peut être {@code null} si non renseigné. */
    private Integer mois;

    /** Année de la période d'agrégation. Peut être {@code null} si non renseigné. */
    private Integer annee;

    /** Nombre de feedbacks comptabilisés pour la période et la librairie. */
    private Integer countFeedback;

    /** Nom de la librairie concernée. Ne peut pas être {@code null} ({@link NonNull}). */
    @NonNull
    private String librairie;

    /**
     * Constructeur par défaut requis pour la désérialisation JSON.
     * Initialise {@code librairie} à une chaîne vide pour satisfaire la contrainte {@link NonNull}.
     */
    public NbFeedbackDTO() {
        this.librairie = "";
    }

    /**
     * Constructeur avec librairie uniquement.
     *
     * @param librairie La librairie associée au nombre de feedbacks. Ne peut pas être {@code null}.
     */
    public NbFeedbackDTO(@NonNull String librairie) {
        this.librairie = librairie;
    }

    /**
     * Construit un {@link NbFeedbackDTO} à partir des résultats d'une requête JPA de comptage.
     *
     * @param mois          le mois de la période (1–12)
     * @param annee         l'année de la période
     * @param countFeedback le nombre de feedbacks comptabilisés
     * @param librairie     le nom de la librairie concernée ; ne peut pas être {@code null}
     */
    public NbFeedbackDTO(Integer mois, Integer annee, Integer countFeedback, String librairie) {
        this.mois = mois;
        this.annee = annee;
        this.countFeedback = countFeedback;
        this.librairie = librairie;
    }
}
