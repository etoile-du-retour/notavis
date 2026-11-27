package fr.bpce.digital.outilfeedback.dto;

import java.util.List;

/**
 * DTO agrégeant l'ensemble des données du tableau de bord.
 *
 * <p>Regroupe les quatre jeux de données nécessaires à l'affichage et à l'export
 * du tableau de bord :</p>
 * <ul>
 *   <li>{@link #feedbacks} — liste complète des retours utilisateurs</li>
 *   <li>{@link #noteLibAverage} — moyennes des notes composants par mois et librairie</li>
 *   <li>{@link #noteDocAverage} — moyennes des notes documentation par mois et librairie</li>
 *   <li>{@link #nbAvis} — nombre de feedbacks collectés par mois et librairie</li>
 * </ul>
 *
 * @see FeedbackDTO
 * @see AverageDTO
 * @see NbFeedbackDTO
 * @since 1.0
 */
public class DashboardDTO {

    /** Liste complète des retours utilisateurs avec leurs détails (application, librairie, notes). */
    private List<FeedbackDTO> feedbacks;

    /** Moyennes des notes composants ({@code noteLib}), organisées par mois et par librairie. */
    private List<AverageDTO> noteLibAverage;

    /** Moyennes des notes documentation ({@code noteDoc}), organisées par mois et par librairie. */
    private List<AverageDTO> noteDocAverage;

    /** Nombre de feedbacks collectés par mois et par librairie. */
    private List<NbFeedbackDTO> nbAvis;

    /**
     * Construit un {@link DashboardDTO} avec l'ensemble des données du tableau de bord.
     *
     * @param feedbacks      la liste des {@link FeedbackDTO}
     * @param noteLibAverage les moyennes des notes composants ({@link AverageDTO})
     * @param noteDocAverage les moyennes des notes documentation ({@link AverageDTO})
     * @param nbAvis         le nombre de feedbacks par période ({@link NbFeedbackDTO})
     */
    public DashboardDTO(List<FeedbackDTO> feedbacks, List<AverageDTO> noteLibAverage,
                        List<AverageDTO> noteDocAverage, List<NbFeedbackDTO> nbAvis) {
        this.feedbacks = feedbacks;
        this.noteLibAverage = noteLibAverage;
        this.noteDocAverage = noteDocAverage;
        this.nbAvis = nbAvis;
    }

    /**
     * Retourne la liste des retours utilisateurs.
     *
     * @return la liste des {@link FeedbackDTO}, peut être {@code null} ou vide
     */
    public List<FeedbackDTO> getFeedbacks() {
        return feedbacks;
    }

    /**
     * Définit la liste des retours utilisateurs.
     *
     * @param feedbacks la liste des {@link FeedbackDTO} à affecter
     */
    public void setFeedbacks(List<FeedbackDTO> feedbacks) {
        this.feedbacks = feedbacks;
    }

    /**
     * Retourne les moyennes des notes composants.
     *
     * @return la liste des {@link AverageDTO} pour {@code noteLib}, peut être {@code null} ou vide
     */
    public List<AverageDTO> getNoteLibAverage() {
        return noteLibAverage;
    }

    /**
     * Définit les moyennes des notes composants.
     *
     * @param noteLibAverage la liste des {@link AverageDTO} pour {@code noteLib} à affecter
     */
    public void setNoteLibAverage(List<AverageDTO> noteLibAverage) {
        this.noteLibAverage = noteLibAverage;
    }

    /**
     * Retourne les moyennes des notes documentation.
     *
     * @return la liste des {@link AverageDTO} pour {@code noteDoc}, peut être {@code null} ou vide
     */
    public List<AverageDTO> getNoteDocAverage() {
        return noteDocAverage;
    }

    /**
     * Définit les moyennes des notes documentation.
     *
     * @param noteDocAverage la liste des {@link AverageDTO} pour {@code noteDoc} à affecter
     */
    public void setNoteDocAverage(List<AverageDTO> noteDocAverage) {
        this.noteDocAverage = noteDocAverage;
    }

    /**
     * Retourne le nombre de feedbacks par période.
     *
     * @return la liste des {@link NbFeedbackDTO}, peut être {@code null} ou vide
     */
    public List<NbFeedbackDTO> getNbAvis() {
        return nbAvis;
    }

    /**
     * Définit le nombre de feedbacks par période.
     *
     * @param nbAvis la liste des {@link NbFeedbackDTO} à affecter
     */
    public void setNbAvis(List<NbFeedbackDTO> nbAvis) {
        this.nbAvis = nbAvis;
    }
}
