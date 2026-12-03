package fr.digital.notavis.dto;

import java.util.List;

/**
 * DTO agrégeant l'ensemble des données du tableau de bord.
 *
 * <p>Regroupe les quatre jeux de données nécessaires à l'affichage et à l'export
 * du tableau de bord :</p>
 * <ul>
 *   <li>{@link #feedbacks} — liste complète des retours utilisateurs</li>
 *   <li>{@link #noteMoyenneComposants} — moyennes des notes composants par mois et librairie</li>
 *   <li>{@link #noteMoyenneDocumentation} — moyennes des notes documentation par mois et librairie</li>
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

    /** Moyennes des notes composants ({@code noteComposants}), organisées par mois et par librairie. */
    private List<AverageDTO> noteMoyenneComposants;

    /** Moyennes des notes documentation ({@code noteDocumentation}), organisées par mois et par librairie. */
    private List<AverageDTO> noteMoyenneDocumentation;

    /** Nombre de feedbacks collectés par mois et par librairie. */
    private List<NbFeedbackDTO> nbAvis;

    /**
     * Construit un {@link DashboardDTO} avec l'ensemble des données du tableau de bord.
     *
     * @param feedbacks      la liste des {@link FeedbackDTO}
     * @param noteMoyenneComposants les moyennes des notes composants ({@link AverageDTO})
     * @param noteMoyenneDocumentation les moyennes des notes documentation ({@link AverageDTO})
     * @param nbAvis         le nombre de feedbacks par période ({@link NbFeedbackDTO})
     */
    public DashboardDTO(List<FeedbackDTO> feedbacks, List<AverageDTO> noteMoyenneComposants,
                        List<AverageDTO> noteMoyenneDocumentation, List<NbFeedbackDTO> nbAvis) {
        this.feedbacks = feedbacks;
        this.noteMoyenneComposants = noteMoyenneComposants;
        this.noteMoyenneDocumentation = noteMoyenneDocumentation;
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
     * @return la liste des {@link AverageDTO} pour {@code noteComposants}, peut être {@code null} ou vide
     */
    public List<AverageDTO> getNoteMoyenneComposants() {
        return noteMoyenneComposants;
    }

    /**
     * Définit les moyennes des notes composants.
     *
     * @param noteMoyenneComposants la liste des {@link AverageDTO} pour {@code noteComposants} à affecter
     */
    public void setNoteMoyenneComposants(List<AverageDTO> noteMoyenneComposants) {
        this.noteMoyenneComposants = noteMoyenneComposants;
    }

    /**
     * Retourne les moyennes des notes documentation.
     *
     * @return la liste des {@link AverageDTO} pour {@code noteDocumentation}, peut être {@code null} ou vide
     */
    public List<AverageDTO> getNoteMoyenneDocumentation() {
        return noteMoyenneDocumentation;
    }

    /**
     * Définit les moyennes des notes documentation.
     *
     * @param noteMoyenneDocumentation la liste des {@link AverageDTO} pour {@code noteDocumentation} à affecter
     */
    public void setNoteMoyenneDocumentation(List<AverageDTO> noteMoyenneDocumentation) {
        this.noteMoyenneDocumentation = noteMoyenneDocumentation;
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
