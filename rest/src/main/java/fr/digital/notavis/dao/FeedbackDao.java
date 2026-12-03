package fr.digital.notavis.dao;

import fr.digital.notavis.model.Feedback;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository Spring Data JPA pour l'entité {@link Feedback}.
 *
 * <p>Hérite de {@link JpaRepository} pour les opérations CRUD standard et expose
 * des requêtes JPQL personnalisées pour les besoins statistiques du tableau de bord :</p>
 * <ul>
 *   <li>Récupération de l'ensemble des feedbacks</li>
 *   <li>Calcul des moyennes de notes composants ({@code noteComposants}) par mois, année et librairie</li>
 *   <li>Calcul des moyennes de notes documentation ({@code noteDocumentation}) par mois, année et librairie</li>
 *   <li>Comptage du nombre de feedbacks par mois, année et librairie</li>
 * </ul>
 *
 * @see Feedback
 * @see JpaRepository
 */
@Repository
public interface FeedbackDao extends JpaRepository<Feedback, Integer> {

    /**
     * Récupère l'ensemble des feedbacks enregistrés.
     *
     * @return la liste de tous les {@link Feedback} ; liste vide si aucun enregistrement
     */
    @Query(value = "SELECT f FROM Feedback f")
    List<Feedback> findAll();

    /**
     * Calcule la moyenne des notes composants ({@code noteComposants}) groupée par mois, année et librairie,
     * triée chronologiquement puis par librairie.
     *
     * @return une liste de tableaux {@code Object[]} où chaque élément contient :
     *         <ul>
     *           <li>{@code [0]} — {@link Integer} : mois (1–12)</li>
     *           <li>{@code [1]} — {@link Integer} : année</li>
     *           <li>{@code [2]} — {@link Number} : moyenne de {@code noteComposants} (le type exact dépend du driver JDBC)</li>
     *           <li>{@code [3]} — {@link String} : nom de la librairie</li>
     *         </ul>
     *         Liste vide si aucun feedback n'est enregistré.
     */
    @Transactional
    @Query(value = "SELECT MONTH(f.dateAjout) as month, YEAR(f.dateAjout) as year, AVG(f.noteComposants) as avgNoteComposants, f.librairie as library FROM Feedback f GROUP BY MONTH(f.dateAjout), YEAR(f.dateAjout), f.librairie ORDER BY YEAR(f.dateAjout), MONTH(f.dateAjout), f.librairie ASC")
    List<Object[]> noteMoyenneComposantsSortByDate();

    /**
     * Calcule la moyenne des notes documentation ({@code noteDocumentation}) groupée par mois, année et librairie,
     * triée chronologiquement puis par librairie.
     *
     * @return une liste de tableaux {@code Object[]} où chaque élément contient :
     *         <ul>
     *           <li>{@code [0]} — {@link Integer} : mois (1–12)</li>
     *           <li>{@code [1]} — {@link Integer} : année</li>
     *           <li>{@code [2]} — {@link Number} : moyenne de {@code noteDocumentation} (le type exact dépend du driver JDBC)</li>
     *           <li>{@code [3]} — {@link String} : nom de la librairie</li>
     *         </ul>
     *         Liste vide si aucun feedback n'est enregistré.
     */
    @Transactional
    @Query(value = "SELECT MONTH(f.dateAjout) as month, YEAR(f.dateAjout) as year, AVG(f.noteDocumentation) as avgNoteDocumentation, f.librairie as library FROM Feedback f GROUP BY MONTH(f.dateAjout), YEAR(f.dateAjout), f.librairie ORDER BY YEAR(f.dateAjout), MONTH(f.dateAjout), f.librairie ASC")
    List<Object[]> noteMoyenneDocumentationSortByDate();

    /**
     * Compte le nombre de feedbacks groupé par mois, année et librairie,
     * trié chronologiquement puis par librairie.
     *
     * @return une liste de tableaux {@code Object[]} où chaque élément contient :
     *         <ul>
     *           <li>{@code [0]} — {@link Integer} : mois (1–12)</li>
     *           <li>{@code [1]} — {@link Integer} : année</li>
     *           <li>{@code [2]} — {@link Number} : nombre de feedbacks ({@code COUNT(idFeedback)}, le type exact dépend du driver JDBC)</li>
     *           <li>{@code [3]} — {@link String} : nom de la librairie</li>
     *         </ul>
     *         Liste vide si aucun feedback n'est enregistré.
     */
    @Transactional
    @Query(value = "SELECT MONTH(f.dateAjout) as month, YEAR(f.dateAjout) as year, COUNT(f.idFeedback) as count, f.librairie as library FROM Feedback f GROUP BY MONTH(f.dateAjout), YEAR(f.dateAjout), f.librairie ORDER BY YEAR(f.dateAjout), MONTH(f.dateAjout), f.librairie ASC")
    List<Object[]> nbFeedbackByMonth();
}
