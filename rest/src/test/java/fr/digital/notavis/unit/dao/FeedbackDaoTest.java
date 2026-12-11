package fr.digital.notavis.unit.dao;

import fr.digital.notavis.dao.FeedbackDao;
import fr.digital.notavis.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Tests unitaires de la couche d'accès aux données {@link FeedbackDao}.
 *
 * <p>Valide les opérations CRUD héritées de {@link org.springframework.data.jpa.repository.JpaRepository}
 * ainsi que les requêtes JPQL personnalisées exposées par {@link FeedbackDao} :
 * calcul de moyennes ({@code noteComposants}, {@code noteDocumentation}) et comptage de feedbacks,
 * tous groupés par mois, année et librairie.</p>
 *
 * <p><strong>Infrastructure de test :</strong></p>
 * <ul>
 *   <li>{@link org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest @DataJpaTest} —
 *       charge uniquement le contexte JPA (base H2 en mémoire, rollback automatique après chaque test)</li>
 *   <li>{@link org.springframework.boot.jpa.test.autoconfigure.TestEntityManager @TestEntityManager} —
 *       permet la persistance directe d'entités sans passer par le DAO testé</li>
 *   <li>{@link org.springframework.test.context.ActiveProfiles @ActiveProfiles("test")} —
 *       active le profil {@code test} pour isoler la configuration de la base de données</li>
 *   <li>{@link Sql @Sql(scripts = {})} — neutralise le chargement automatique de {@code data.sql}
 *       (présent dans {@code src/test/resources}) que {@code spring.sql.init.mode=always}
 *       déclencherait sinon, polluant le jeu de données programmatique du {@link #setUp()}</li>
 * </ul>
 *
 * <p><strong>Jeu de données commun :</strong> trois feedbacks « Spring Boot » sont insérés
 * avant chaque test via {@link #setUp()}, avec des notes {@code noteComposants} de 4, 3 et 5
 * et des notes {@code noteDocumentation} de 4, 4 et 3.</p>
 *
 * @see FeedbackDao
 * @see Feedback
 */
@ActiveProfiles("test")
@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
class FeedbackDaoTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FeedbackDao feedbackDao;

    /**
     * Initialise le jeu de données commun avant chaque test.
     *
     * <p>Persiste trois feedbacks portant tous sur la librairie « Spring Boot »
     * avec la date du jour, afin de couvrir les agrégations par mois/année :</p>
     * <ul>
     *   <li><strong>feedback1</strong> — App1, noteComposants=4, noteDocumentation=4</li>
     *   <li><strong>feedback2</strong> — App2, noteComposants=3, noteDocumentation=4</li>
     *   <li><strong>feedback3</strong> — App3, noteComposants=5, noteDocumentation=3</li>
     * </ul>
     * <p>Un {@code flush()} force l'écriture en base avant l'exécution de chaque test.
     * Le rollback automatique de {@code @DataJpaTest} garantit l'isolation entre les tests.</p>
     */
    @BeforeEach
    void setUp() {
        // Initialize test data
        Feedback feedback1 = new Feedback();
        feedback1.setApplicationUtilisatrice("App1");
        feedback1.setCommentaire("Comment1");
        feedback1.setLibrairie("Spring Boot");
        feedback1.setNoteComposants(4);
        feedback1.setNoteDocumentation(4);
        feedback1.setDateAjout(new Date());

        Feedback feedback2 = new Feedback();
        feedback2.setApplicationUtilisatrice("App2");
        feedback2.setCommentaire("Comment2");
        feedback2.setLibrairie("Spring Boot");
        feedback2.setNoteComposants(3);
        feedback2.setNoteDocumentation(4);
        feedback2.setDateAjout(new Date());

        Feedback feedback3 = new Feedback();
        feedback3.setApplicationUtilisatrice("App3");
        feedback3.setCommentaire("Comment3");
        feedback3.setLibrairie("Spring Boot");
        feedback3.setNoteComposants(5);
        feedback3.setNoteDocumentation(3);
        feedback3.setDateAjout(new Date());

        entityManager.persist(feedback1);
        entityManager.persist(feedback2);
        entityManager.persist(feedback3);
        entityManager.flush();
    }

    /**
     * Teste la récupération de tous les feedbacks via {@link FeedbackDao#findAll()}.
     *
     * <p>Valide que la requête JPQL personnalisée {@code SELECT f FROM Feedback f}
     * retourne bien l'intégralité des enregistrements présents en base, y compris
     * ceux ajoutés dynamiquement au sein du test.</p>
     *
     * <p><strong>Arrange :</strong> Réinitialise le contexte de persistance
     * ({@code flush/clear}) puis persiste un quatrième feedback (App1/Comment1)
     * en plus des trois insérés par {@link #setUp()}, pour un total de 4 enregistrements.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Non-vide :</strong> La liste contient au moins un élément</li>
     *   <li><strong>Taille exacte :</strong> Exactement 4 feedbacks (3 du {@code setUp} + 1 local)</li>
     *   <li><strong>Contenu du premier élément :</strong> {@code applicationUtilisatrice},
     *       {@code commentaire} et {@code dateAjout} correspondent aux valeurs persistées</li>
     * </ul>
     *
     * <p><strong>Remarque :</strong> Ce test complète {@link #testFindAll_DevraitRetournerTousLesFeedbacks()}
     * en vérifiant le contenu des champs en plus de la taille de la liste.</p>
     */
    @Test
    void testFindAll() {
        entityManager.flush();
        entityManager.clear();

        // Arrange: Prepare the data for this test
        Feedback feedback1 = new Feedback();
        feedback1.setApplicationUtilisatrice("App1");
        feedback1.setCommentaire("Comment1");
        feedback1.setNoteComposants(3);
        feedback1.setNoteDocumentation(4);
        feedback1.setDateAjout(new Date());

        entityManager.persist(feedback1);
        entityManager.flush();

        // Act: Call the method you want to test
        List<Feedback> feedbackList = feedbackDao.findAll();

        // Assert: Verify the results
        assertNotNull(feedbackList, "The feedback list should not be null");
        assertFalse(feedbackList.isEmpty(), "The feedback list should not be empty");
        assertEquals(4, feedbackList.size(), "The feedback list should contain one element");

        Feedback retrievedFeedback = feedbackList.getFirst();
        assertEquals("App1", retrievedFeedback.getApplicationUtilisatrice(), "The application utilisatrice should match");
        assertEquals("Comment1", retrievedFeedback.getCommentaire(), "The commentaire should match");
        assertNotNull(retrievedFeedback.getDateAjout(), "The date should not be null");
    }

    /**
     * Teste que {@link FeedbackDao#findAll()} retourne exactement les trois feedbacks
     * insérés par {@link #setUp()}, sans doublon ni omission.
     *
     * <p><strong>Arrange :</strong> Jeu de données fourni exclusivement par {@link #setUp()} —
     * aucune donnée supplémentaire n'est ajoutée dans ce test.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Taille exacte :</strong> Exactement 3 feedbacks</li>
     *   <li><strong>Librairies :</strong> Les trois entrées portent toutes la valeur
     *       {@code "Spring Boot"}, vérifiée sans contrainte d'ordre
     *       via {@code containsExactlyInAnyOrder}</li>
     * </ul>
     */
    @Test
    void testFindAll_DevraitRetournerTousLesFeedbacks() {
        // When
        List<Feedback> feedbacks = feedbackDao.findAll();

        // Then
        assertThat(feedbacks)
                .isNotNull()
                .hasSize(3)
                .extracting(Feedback::getLibrairie)
                .containsExactlyInAnyOrder("Spring Boot", "Spring Boot", "Spring Boot");
    }

    /**
     * Teste que {@link FeedbackDao#findAll()} retourne une liste vide lorsque
     * la base de données ne contient aucun feedback.
     *
     * <p><strong>Arrange :</strong> Supprime tous les feedbacks insérés par {@link #setUp()}
     * via une requête JPQL {@code DELETE FROM Feedback}, puis vide le cache de premier niveau
     * ({@code flush/clear}) pour forcer la relecture depuis la base.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La méthode ne retourne jamais {@code null}</li>
     *   <li><strong>Liste vide :</strong> Aucun élément ne doit être présent</li>
     * </ul>
     *
     * <p><strong>Isolation :</strong> Annoté {@link org.springframework.transaction.annotation.Transactional @Transactional}
     * et {@link org.springframework.test.annotation.Rollback @Rollback} pour garantir
     * que la suppression n'affecte pas les autres tests.</p>
     */
    @Test
    @Transactional
    @Rollback
    void testFindAll_QuandAucunFeedback_DevraitRetournerListeVide() {
        // Given - Nettoyer la base de données
        entityManager.getEntityManager()
                .createQuery("DELETE FROM Feedback")
                .executeUpdate();
        entityManager.flush();
        entityManager.clear();

        // When
        List<Feedback> feedbacks = feedbackDao.findAll();

        // Then
        assertThat(feedbacks)
                .isNotNull()
                .isEmpty();
    }

    /**
     * Teste que {@link FeedbackDao#noteMoyenneComposantsSortByDate()} retourne correctement
     * la moyenne des notes composant ({@code noteComposants}), groupée par mois, année et librairie.
     *
     * <p><strong>Arrange :</strong> Les trois feedbacks « Spring Boot » du mois courant
     * insérés par {@link #setUp()} servent de jeu de données (noteComposants : 4, 3, 5).</p>
     *
     * <p><strong>Validations sur le résultat :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Taille :</strong> Un seul groupe (même mois, même année, même librairie)</li>
     *   <li><strong>Mois [{@code [0]}] :</strong> Correspond au mois courant (1–12)</li>
     *   <li><strong>Année [{@code [1]}] :</strong> Correspond à l'année courante</li>
     *   <li><strong>Moyenne [{@code [2]}] :</strong> {@code 4.0} — soit {@code (4 + 3 + 5) / 3}</li>
     *   <li><strong>Librairie [{@code [3]}] :</strong> {@code "Spring Boot"}</li>
     * </ul>
     */
    @Test
    void testNoteMoyenneComposantsSortByDate_DevraitRetournerMoyennesGroupeesParDate() {
        // When
        List<Object[]> resultats = feedbackDao.noteMoyenneComposantsSortByDate();

        // Then
        assertThat(resultats)
                .isNotNull()
                .hasSize(1);

        // On dérive mois + année depuis "maintenant"
        Calendar now = Calendar.getInstance();
        int expectedYear = now.get(Calendar.YEAR);
        int expectedMonth = now.get(Calendar.MONTH) + 1; // si ta requête JPQL renvoie 1..12

        Object[] premierResultat = resultats.getFirst();
        assertThat(premierResultat[0]).isEqualTo(expectedMonth);
        assertThat(premierResultat[1]).isEqualTo(expectedYear);
        assertThat((Double) premierResultat[2]).isEqualTo(4.0); // (4 + 3 + 5) / 3
        assertThat(premierResultat[3]).isEqualTo("Spring Boot");
    }

    /**
     * Teste que {@link FeedbackDao#noteMoyenneDocumentationSortByDate()} retourne correctement
     * la moyenne des notes documentation ({@code noteDocumentation}), groupée par mois, année et librairie.
     *
     * <p><strong>Arrange :</strong> Les trois feedbacks « Spring Boot » du mois courant
     * insérés par {@link #setUp()} servent de jeu de données (noteDocumentation : 4, 4, 3).</p>
     *
     * <p><strong>Validations sur le résultat :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Taille :</strong> Un seul groupe (même mois, même année, même librairie)</li>
     *   <li><strong>Mois [{@code [0]}] :</strong> Correspond au mois courant (1–12)</li>
     *   <li><strong>Année [{@code [1]}] :</strong> Correspond à l'année courante</li>
     *   <li><strong>Moyenne [{@code [2]}] :</strong> {@code ≈ 3.667} — soit {@code (4 + 4 + 3) / 3}</li>
     *   <li><strong>Librairie [{@code [3]}] :</strong> {@code "Spring Boot"}</li>
     * </ul>
     */
    @Test
    void testNoteMoyenneDocumentationSortByDate_DevraitRetournerMoyennesDocumentationGroupeesParDate() {
        // When
        List<Object[]> resultats = feedbackDao.noteMoyenneDocumentationSortByDate();

        // Then
        assertThat(resultats)
                .isNotNull()
                .hasSize(1);

        Calendar now = Calendar.getInstance();
        int expectedYear = now.get(Calendar.YEAR);
        int expectedMonth = now.get(Calendar.MONTH) + 1;

        Object[] premierResultat = resultats.getFirst();
        assertThat(premierResultat[0]).isEqualTo(expectedMonth);
        assertThat(premierResultat[1]).isEqualTo(expectedYear);
        assertThat((Double) premierResultat[2]).isEqualTo(3.6666666666666665); // (4 + 4 + 3) / 3
        assertThat(premierResultat[3]).isEqualTo("Spring Boot");
    }

    /**
     * Teste que {@link FeedbackDao#nbFeedbackByMonth()} retourne correctement
     * le nombre de feedbacks, groupé par mois, année et librairie.
     *
     * <p><strong>Arrange :</strong> Les trois feedbacks « Spring Boot » du mois courant
     * insérés par {@link #setUp()} constituent le jeu de données.</p>
     *
     * <p><strong>Validations sur le résultat :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Taille :</strong> Un seul groupe (même mois, même année, même librairie)</li>
     *   <li><strong>Mois [{@code [0]}] :</strong> Correspond au mois courant (1–12)</li>
     *   <li><strong>Année [{@code [1]}] :</strong> Correspond à l'année courante</li>
     *   <li><strong>Comptage [{@code [2]}] :</strong> {@code 3L} — trois feedbacks insérés</li>
     *   <li><strong>Librairie [{@code [3]}] :</strong> {@code "Spring Boot"}</li>
     * </ul>
     */
    @Test
    void testNbFeedbackByMonth_DevraitRetournerNombreFeedbacksParMois() {
        // When
        List<Object[]> resultats = feedbackDao.nbFeedbackByMonth();

        // Then
        assertThat(resultats)
                .isNotNull()
                .hasSize(1);

        Calendar now = Calendar.getInstance();
        int expectedYear = now.get(Calendar.YEAR);
        int expectedMonth = now.get(Calendar.MONTH) + 1;

        Object[] premierResultat = resultats.getFirst();
        assertThat(premierResultat[0]).isEqualTo(expectedMonth);
        assertThat(premierResultat[1]).isEqualTo(expectedYear);
        assertThat(premierResultat[2]).isEqualTo(3L);
        assertThat(premierResultat[3]).isEqualTo("Spring Boot");
    }

    /**
     * Teste que les trois méthodes d'agrégation retournent des listes vides
     * lorsque la base de données ne contient aucun feedback.
     *
     * <p><strong>Arrange :</strong> Vide le cache de premier niveau puis supprime
     * tous les feedbacks via une requête JPQL {@code DELETE FROM Feedback}.</p>
     *
     * <p><strong>Méthodes couvertes :</strong></p>
     * <ul>
     *   <li>{@link FeedbackDao#noteMoyenneComposantsSortByDate()}</li>
     *   <li>{@link FeedbackDao#noteMoyenneDocumentationSortByDate()}</li>
     *   <li>{@link FeedbackDao#nbFeedbackByMonth()}</li>
     * </ul>
     *
     * <p><strong>Validations :</strong> Chacune des trois listes retournées doit être
     * non-{@code null} et vide ({@code isEmpty()}).</p>
     */
    @Test
    void testMethodesMoyenne_QuandAucunFeedback_DevraitRetournerListesVides() {
        // Given
        entityManager.clear();
        entityManager.getEntityManager().createQuery("DELETE FROM Feedback").executeUpdate();

        // When
        List<Object[]> resultatsNoteComposants = feedbackDao.noteMoyenneComposantsSortByDate();
        List<Object[]> resultatsNoteDocumentation = feedbackDao.noteMoyenneDocumentationSortByDate();
        List<Object[]> resultatsNbFeedback = feedbackDao.nbFeedbackByMonth();

        // Then
        assertThat(resultatsNoteComposants).isNotNull().isEmpty();
        assertThat(resultatsNoteDocumentation).isNotNull().isEmpty();
        assertThat(resultatsNbFeedback).isNotNull().isEmpty();
    }

    /**
     * Teste que {@link FeedbackDao#noteMoyenneComposantsSortByDate()} trie les résultats
     * dans l'ordre chronologique croissant (année puis mois).
     *
     * <p><strong>Arrange :</strong> En plus des trois feedbacks « Spring Boot » du mois courant
     * insérés par {@link #setUp()}, deux feedbacks supplémentaires sont persistés :</p>
     * <ul>
     *   <li><strong>feedbackAncien</strong> — librairie « Vue.js », janvier 2023,
     *       noteComposants=3, noteDocumentation=3</li>
     *   <li><strong>feedbackRecent</strong> — librairie « Angular », février 2024,
     *       noteComposants=4, noteDocumentation=4</li>
     * </ul>
     * <p>Cela produit au moins trois groupes distincts (mois/année/librairie différents).</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Taille minimale :</strong> Plus de 2 groupes dans les résultats</li>
     *   <li><strong>Ordre chronologique :</strong> Pour chaque paire de résultats consécutifs,
     *       l'année du groupe suivant est supérieure ou égale à celle du groupe précédent ;
     *       à année égale, le mois suivant est supérieur ou égal au mois précédent</li>
     * </ul>
     */
    @Test
    void testTriParDate_DevraitTrier_CorrectementParMoisEtAnnee() {
        // Given - Ajout de feedbacks pour différents mois/années
        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.JANUARY, 1); // January 2023
        Date january2023Date = cal.getTime();

        cal.set(2024, Calendar.FEBRUARY, 1); // February 2024
        Date february2024Date = cal.getTime();

        Feedback feedbackAncien = new Feedback();
        feedbackAncien.setLibrairie("Vue.js");
        feedbackAncien.setNoteComposants(3);
        feedbackAncien.setNoteDocumentation(3);
        feedbackAncien.setDateAjout(january2023Date);

        Feedback feedbackRecent = new Feedback();
        feedbackRecent.setLibrairie("Angular");
        feedbackRecent.setNoteComposants(4);
        feedbackRecent.setNoteDocumentation(4);
        feedbackRecent.setDateAjout(february2024Date);

        entityManager.persist(feedbackAncien);
        entityManager.persist(feedbackRecent);
        entityManager.flush();

        // When
        List<Object[]> resultats = feedbackDao.noteMoyenneComposantsSortByDate();

        // Then
        assertThat(resultats).hasSizeGreaterThan(2);

        // Vérification que le tri est correct (ordre chronologique)
        for (int i = 1; i < resultats.size(); i++) {
            Object[] precedent = resultats.get(i - 1);
            Object[] actuel = resultats.get(i);

            int anneePrecedente = (Integer) precedent[1];
            int moisPrecedent = (Integer) precedent[0];
            int anneeActuelle = (Integer) actuel[1];
            int moisActuel = (Integer) actuel[0];

            // Vérification que l'année actuelle >= année précédente
            assertThat(anneeActuelle).isGreaterThanOrEqualTo(anneePrecedente);

            // Si même année, vérification que le mois actuel >= mois précédent
            if (anneeActuelle == anneePrecedente) {
                assertThat(moisActuel).isGreaterThanOrEqualTo(moisPrecedent);
            }
        }
    }
}
