package fr.bpce.digital.outilfeedback.dto;

import lombok.Data;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import jakarta.validation.constraints.NotNull;

/**
 * DTO représentant la moyenne des notes de feedback pour une librairie,
 * agrégée par mois et par année.
 *
 * <p>Utilisé pour transférer les résultats des requêtes d'agrégation JPA
 * (notes composants ou documentation) vers les couches service et contrôleur.
 * Les accesseurs, {@code equals}, {@code hashCode} et {@code toString} sont
 * générés par Lombok ({@code @Data}).
 * La sérialisation JSON est gérée par {@code @JsonAutoDetect}.</p>
 *
 * <p>Contrainte de validation : {@code librairie} ne peut pas être {@code null}.</p>
 */
@Data
@JsonAutoDetect
public class AverageDTO {

    /** Mois de la période d'agrégation (1–12). Peut être {@code null} si non renseigné. */
    private Integer mois;

    /** Année de la période d'agrégation. Peut être {@code null} si non renseigné. */
    private Integer annee;

    /** Valeur moyenne calculée sur la période. */
    private double moyenne;

    /** Nom de la librairie concernée par l'agrégation. Ne peut pas être {@code null}. */
    @NotNull(message="ne doit pas être nulle ou vide")
    private String librairie;

    /**
     * Constructeur par défaut requis pour la désérialisation JSON.
     */
    public AverageDTO() {
    }

    /**
     * Construit un {@link AverageDTO} à partir des résultats d'une requête JPA d'agrégation.
     *
     * @param mois      le mois de la période (1–12)
     * @param annee     l'année de la période
     * @param moyenne   la valeur moyenne calculée
     * @param librairie le nom de la librairie concernée ; ne doit pas être {@code null}
     */
    public AverageDTO(Integer mois, Integer annee, double moyenne, String librairie) {
        this.mois = mois;
        this.annee = annee;
        this.moyenne = moyenne;
        this.librairie = librairie;
    }
}
