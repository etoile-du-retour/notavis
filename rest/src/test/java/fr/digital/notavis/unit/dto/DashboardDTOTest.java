package fr.digital.notavis.unit.dto;

import fr.digital.notavis.dto.AverageDTO;
import fr.digital.notavis.dto.DashboardDTO;
import fr.digital.notavis.dto.FeedbackDTO;
import fr.digital.notavis.dto.NbFeedbackDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Tests unitaires pour la classe {@link DashboardDTO}.
 * <p>
 * Cette classe vérifie le comportement complet du DTO de tableau de bord,
 * couvrant la construction avec différents types de paramètres, l'accès aux
 * données via les getters et setters, ainsi que l'intégrité des références
 * lors des modifications.
 * </p>
 * <p>
 * <strong>Domaines fonctionnels testés :</strong>
 * </p>
 * <ul>
 *   <li><strong>Constructeurs :</strong> Paramètres valides, valeurs {@code null},
 *       listes vides</li>
 *   <li><strong>Feedbacks :</strong> Getter/setter, valeur {@code null}, liste vide</li>
 *   <li><strong>Moyennes librairie :</strong> Getter/setter, valeur {@code null}</li>
 *   <li><strong>Moyennes documentation :</strong> Getter/setter, valeur {@code null}</li>
 *   <li><strong>Nombre d'avis :</strong> Getter/setter, valeur {@code null}</li>
 *   <li><strong>Intégrité :</strong> Indépendance des propriétés, modifications
 *       successives, conservation des références, dashboard vide</li>
 * </ul>
 * <p>
 * <strong>Organisation :</strong> Les tests sont regroupés en classes imbriquées
 * ({@code @Nested}) par domaine fonctionnel et ordonnés par numéro d'affichage
 * pour faciliter la lecture des rapports.
 * </p>
 * <p>
 * <strong>Outils utilisés :</strong>
 * </p>
 * <ul>
 *   <li><strong>AssertJ :</strong> Assertions fluides et expressives</li>
 *   <li><strong>JUnit 5 :</strong> Cycle de vie, classes imbriquées et ordonnancement</li>
 * </ul>
 *
 * @see DashboardDTO
 * @see FeedbackDTO
 * @see AverageDTO
 * @see NbFeedbackDTO
 * @since 1.0
 */
@TestMethodOrder(MethodOrderer.DisplayName.class)
@DisplayName("Tests unitaires pour DashboardDTO")
class DashboardDTOTest {

    /**
     * Liste de {@link FeedbackDTO} utilisée comme jeu de données de test.
     * <p>
     * Initialisée avant chaque test via {@link #createTestFeedbacks()},
     * elle contient deux feedbacks vierges représentant un état réaliste.
     * </p>
     */
    private List<FeedbackDTO> testFeedbacks;

    /**
     * Liste des {@link AverageDTO} représentant les moyennes des notes de librairie.
     * <p>
     * Initialisée avant chaque test via {@link #createTestNoteMoyenneComposants()},
     * elle contient deux entrées de moyenne vierges.
     * </p>
     */
    private List<AverageDTO> testNoteMoyenneComposants;

    /**
     * Liste des {@link AverageDTO} représentant les moyennes des notes de documentation.
     * <p>
     * Initialisée avant chaque test via {@link #createTestNoteMoyenneDocumentation()},
     * elle contient deux entrées de moyenne vierges.
     * </p>
     */
    private List<AverageDTO> testNoteMoyenneDocumentation;

    /**
     * Liste des {@link NbFeedbackDTO} représentant les statistiques du nombre d'avis.
     * <p>
     * Initialisée avant chaque test via {@link #createTestNbAvis()},
     * elle contient deux entrées avec des données mensuelles réalistes.
     * </p>
     */
    private List<NbFeedbackDTO> testNbAvis;

    /**
     * Instance de {@link DashboardDTO} partagée entre les tests.
     * <p>
     * Initialisée avant chaque test avec l'ensemble des listes de données
     * de test, elle représente un dashboard dans un état cohérent et complet.
     * </p>
     */
    private DashboardDTO dashboardDTO;

    /**
     * Initialise les données et l'instance partagée avant chaque test.
     * <p>
     * Crée les quatre listes de données de test via les méthodes utilitaires
     * dédiées, puis instancie un {@link DashboardDTO} complet avec ces données.
     * Garantit que chaque test démarre avec un état cohérent et prévisible.
     * </p>
     */
    @BeforeEach
    void setUp() {
        // Création des listes de données de test
        testFeedbacks = createTestFeedbacks();
        testNoteMoyenneComposants = createTestNoteMoyenneComposants();
        testNoteMoyenneDocumentation = createTestNoteMoyenneDocumentation();
        testNbAvis = createTestNbAvis();

        // Création de l'instance de test avec toutes les données
        dashboardDTO = new DashboardDTO(
                testFeedbacks,
                testNoteMoyenneComposants,
                testNoteMoyenneDocumentation,
                testNbAvis
        );
    }

    /**
     * Crée une liste de deux {@link FeedbackDTO} vierges pour les tests.
     * <p>
     * Méthode utilitaire générant un jeu de données de feedback minimal
     * et représentatif. Les instances sont créées avec le constructeur
     * par défaut ; leurs propriétés peuvent être configurées selon les
     * besoins spécifiques de chaque test.
     * </p>
     *
     * @return une liste de deux {@link FeedbackDTO} pour les tests
     */
    private List<FeedbackDTO> createTestFeedbacks() {
        List<FeedbackDTO> feedbacks = new ArrayList<>();

        // Note : Création simplifiée - ajustez selon votre structure FeedbackDTO
        // Ces objets sont créés pour simuler des données réalistes
        FeedbackDTO feedback1 = new FeedbackDTO();
        // Configurez feedback1 selon les propriétés de votre FeedbackDTO

        FeedbackDTO feedback2 = new FeedbackDTO();
        // Configurez feedback2 selon les propriétés de votre FeedbackDTO

        feedbacks.add(feedback1);
        feedbacks.add(feedback2);

        return feedbacks;
    }

    /**
     * Crée une liste de deux {@link AverageDTO} vierges pour les notes de librairie.
     * <p>
     * Méthode utilitaire générant un jeu de données de moyennes de librairie
     * minimal, utilisé pour initialiser {@link #testNoteMoyenneComposants} avant chaque test.
     * </p>
     *
     * @return une liste de deux {@link AverageDTO} pour les tests
     */
    private List<AverageDTO> createTestNoteMoyenneComposants() {
        List<AverageDTO> averages = new ArrayList<>();

        AverageDTO average1 = new AverageDTO();
        AverageDTO average2 = new AverageDTO();

        averages.add(average1);
        averages.add(average2);

        return averages;
    }

    /**
     * Crée une liste de deux {@link AverageDTO} vierges pour les notes de documentation.
     * <p>
     * Méthode utilitaire générant un jeu de données de moyennes de documentation
     * minimal, utilisé pour initialiser {@link #testNoteMoyenneDocumentation} avant chaque test.
     * </p>
     *
     * @return une liste de deux {@link AverageDTO} pour les tests
     */
    private List<AverageDTO> createTestNoteMoyenneDocumentation() {
        List<AverageDTO> averages = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            AverageDTO average = new AverageDTO();
            averages.add(average);
        }

        return averages;
    }

    /**
     * Crée une liste de deux {@link NbFeedbackDTO} avec des données mensuelles réalistes.
     * <p>
     * Méthode utilitaire générant un jeu de statistiques d'avis pour les mois
     * {@code 2024-01} et {@code 2024-02}, utilisé pour initialiser
     * {@link #testNbAvis} avant chaque test.
     * </p>
     *
     * @return une liste de deux {@link NbFeedbackDTO} pour les tests
     */
    private List<NbFeedbackDTO> createTestNbAvis() {
        List<NbFeedbackDTO> nbFeedbacks = new ArrayList<>();

        // Utilisation du constructeur avec 4 paramètres : Integer, Integer, Integer, String
        NbFeedbackDTO nb1 = new NbFeedbackDTO(5, 10, 15, "2024-01");
        NbFeedbackDTO nb2 = new NbFeedbackDTO(3, 8, 12, "2024-02");

        nbFeedbacks.add(nb1);
        nbFeedbacks.add(nb2);

        return nbFeedbacks;
    }

    /**
     * Tests du constructeur de {@link DashboardDTO}.
     * <p>
     * Vérifie le comportement du constructeur pour les trois cas principaux :
     * paramètres valides, paramètres {@code null} et listes vides.
     * </p>
     */
    @Nested
    @DisplayName("Tests du constructeur")
    class ConstructorTests {

        /**
         * Vérifie que le constructeur initialise correctement toutes les propriétés
         * lorsque des listes valides et non nulles sont fournies.
         * <p>
         * Chaque propriété du {@link DashboardDTO} créé doit être égale
         * à la liste correspondante passée en paramètre.
         * </p>
         */
        @Test
        @DisplayName("01 - Constructeur avec tous les paramètres valides")
        void testConstructor_WithValidParameters_ShouldInitializeAllFields() {
            // When - Construction avec tous les paramètres
            DashboardDTO dashboard = new DashboardDTO(
                    testFeedbacks,
                    testNoteMoyenneComposants,
                    testNoteMoyenneDocumentation,
                    testNbAvis
            );

            // Then - Vérification que toutes les propriétés sont initialisées
            assertThat(dashboard.getFeedbacks()).isEqualTo(testFeedbacks);
            assertThat(dashboard.getNoteMoyenneComposants()).isEqualTo(testNoteMoyenneComposants);
            assertThat(dashboard.getNoteMoyenneDocumentation()).isEqualTo(testNoteMoyenneDocumentation);
            assertThat(dashboard.getNbAvis()).isEqualTo(testNbAvis);
        }

        /**
         * Vérifie que le constructeur accepte {@code null} pour tous ses paramètres
         * sans lever d'exception.
         * <p>
         * Après construction, chacune des quatre propriétés doit être {@code null}.
         * </p>
         */
        @Test
        @DisplayName("02 - Constructeur avec tous les paramètres null")
        void testConstructor_WithNullParameters_ShouldAcceptNullValues() {
            // When & Then - Construction avec paramètres null ne doit pas lever d'exception
            assertDoesNotThrow(() -> {
                DashboardDTO dashboard = new DashboardDTO(null, null, null, null);

                // Vérification que toutes les propriétés sont null
                assertThat(dashboard.getFeedbacks()).isNull();
                assertThat(dashboard.getNoteMoyenneComposants()).isNull();
                assertThat(dashboard.getNoteMoyenneDocumentation()).isNull();
                assertThat(dashboard.getNbAvis()).isNull();
            });
        }

        /**
         * Vérifie que le constructeur accepte des listes vides pour tous ses paramètres.
         * <p>
         * Après construction, chacune des quatre propriétés doit être une liste
         * vide (non {@code null}) et ne contenir aucun élément.
         * </p>
         */
        @Test
        @DisplayName("03 - Constructeur avec des listes vides")
        void testConstructor_WithEmptyLists_ShouldAcceptEmptyLists() {
            // Given - Listes vides
            List<FeedbackDTO> emptyFeedbacks = Collections.emptyList();
            List<AverageDTO> emptyLibAverages = Collections.emptyList();
            List<AverageDTO> emptyDocAverages = Collections.emptyList();
            List<NbFeedbackDTO> emptyNbAvis = Collections.emptyList();

            // When - Construction avec listes vides
            DashboardDTO dashboard = new DashboardDTO(
                    emptyFeedbacks,
                    emptyLibAverages,
                    emptyDocAverages,
                    emptyNbAvis
            );

            // Then - Vérification que les listes sont bien vides (non null)
            assertThat(dashboard.getFeedbacks()).isEmpty();
            assertThat(dashboard.getNoteMoyenneComposants()).isEmpty();
            assertThat(dashboard.getNoteMoyenneDocumentation()).isEmpty();
            assertThat(dashboard.getNbAvis()).isEmpty();
        }
    }

    /**
     * Tests des getters et setters de la propriété {@code feedbacks}.
     * <p>
     * Vérifie la lecture, la modification, l'acceptation de {@code null}
     * et l'acceptation d'une liste vide pour la propriété {@code feedbacks}.
     * </p>
     */
    @Nested
    @DisplayName("Tests des feedbacks")
    class FeedbacksTests {

        /**
         * Vérifie que {@code setFeedbacks} et {@code getFeedbacks} fonctionnent
         * correctement lors d'une modification de la liste.
         * <p>
         * Après affectation d'une nouvelle liste de 3 éléments, le getter doit
         * retourner cette liste et sa taille doit être de 3.
         * </p>
         */
        @Test
        @DisplayName("04 - getFeedbacks et setFeedbacks devraient fonctionner correctement")
        void testFeedbacksGetterSetter_ShouldWorkCorrectly() {
            // Given - Nouvelle liste de feedbacks
            List<FeedbackDTO> newFeedbacks = createTestFeedbacks();
            newFeedbacks.add(new FeedbackDTO()); // Ajout d'un élément supplémentaire

            // When - Modification de la propriété feedbacks
            dashboardDTO.setFeedbacks(newFeedbacks);

            // Then - Vérification que la propriété a été modifiée
            assertThat(dashboardDTO.getFeedbacks()).isEqualTo(newFeedbacks);
            assertThat(dashboardDTO.getFeedbacks()).hasSize(3);
        }

        /**
         * Vérifie que {@code setFeedbacks} accepte {@code null} sans lever d'exception
         * et que {@code getFeedbacks} retourne bien {@code null} après l'appel.
         */
        @Test
        @DisplayName("05 - setFeedbacks avec null devrait accepter la valeur null")
        void testSetFeedbacks_WithNull_ShouldAcceptNull() {
            // When - Définition à null
            dashboardDTO.setFeedbacks(null);

            // Then - Vérification que la propriété est null
            assertThat(dashboardDTO.getFeedbacks()).isNull();
        }

        /**
         * Vérifie que {@code setFeedbacks} accepte une liste vide et que
         * {@code getFeedbacks} retourne une liste vide non {@code null} après l'appel.
         */
        @Test
        @DisplayName("06 - setFeedbacks avec liste vide devrait accepter la liste vide")
        void testSetFeedbacks_WithEmptyList_ShouldAcceptEmptyList() {
            // Given - Liste vide
            List<FeedbackDTO> emptyList = new ArrayList<>();

            // When - Définition avec liste vide
            dashboardDTO.setFeedbacks(emptyList);

            // Then - Vérification que la propriété est une liste vide
            assertThat(dashboardDTO.getFeedbacks()).isEmpty();
            assertThat(dashboardDTO.getFeedbacks()).isNotNull();
        }
    }

    /**
     * Tests des getters et setters de la propriété {@code noteMoyenneComposants}.
     * <p>
     * Vérifie la lecture, la modification et l'acceptation de {@code null}
     * pour la propriété représentant les moyennes des notes de librairie.
     * </p>
     */
    @Nested
    @DisplayName("Tests des moyennes des notes de librairie")
    class NoteMoyenneComposantsTests {

        /**
         * Vérifie que {@code setNoteMoyenneComposants} et {@code getNoteMoyenneComposants} fonctionnent
         * correctement lors d'une modification de la liste.
         * <p>
         * Après affectation d'une nouvelle liste de 3 éléments, le getter doit
         * retourner cette liste et sa taille doit être de 3.
         * </p>
         */
        @Test
        @DisplayName("07 - getNoteMoyenneComposants et setNoteMoyenneComposants devraient fonctionner correctement")
        void testNoteMoyenneComposantsGetterSetter_ShouldWorkCorrectly() {
            // Given - Nouvelle liste de moyennes
            List<AverageDTO> newAverages = Arrays.asList(
                    new AverageDTO(),
                    new AverageDTO(),
                    new AverageDTO()
            );

            // When - Modification de la propriété noteMoyenneComposants
            dashboardDTO.setNoteMoyenneComposants(newAverages);

            // Then - Vérification que la propriété a été modifiée
            assertThat(dashboardDTO.getNoteMoyenneComposants()).isEqualTo(newAverages);
            assertThat(dashboardDTO.getNoteMoyenneComposants()).hasSize(3);
        }

        /**
         * Vérifie que {@code setNoteMoyenneComposants} accepte {@code null} sans lever d'exception
         * et que {@code getNoteMoyenneComposants} retourne bien {@code null} après l'appel.
         */
        @Test
        @DisplayName("08 - setNoteMoyenneComposants avec null devrait accepter la valeur null")
        void testSetNoteMoyenneComposants_WithNull_ShouldAcceptNull() {
            // When - Définition à null
            dashboardDTO.setNoteMoyenneComposants(null);

            // Then - Vérification que la propriété est null
            assertThat(dashboardDTO.getNoteMoyenneComposants()).isNull();
        }
    }

    /**
     * Tests des getters et setters de la propriété {@code noteMoyenneDocumentation}.
     * <p>
     * Vérifie la lecture, la modification et l'acceptation de {@code null}
     * pour la propriété représentant les moyennes des notes de documentation.
     * </p>
     */
    @Nested
    @DisplayName("Tests des moyennes des notes de documentation")
    class NoteMoyenneDocumentationTests {

        /**
         * Vérifie que {@code setNoteMoyenneDocumentation} et {@code getNoteMoyenneDocumentation} fonctionnent
         * correctement lors d'une modification de la liste.
         * <p>
         * Après affectation d'une nouvelle liste de 2 éléments, le getter doit
         * retourner cette liste et sa taille doit être de 2.
         * </p>
         */
        @Test
        @DisplayName("09 - getNoteMoyenneDocumentation et setNoteMoyenneDocumentation devraient fonctionner correctement")
        void testNoteMoyenneDocumentationGetterSetter_ShouldWorkCorrectly() {
            // Given - Nouvelle liste de moyennes de documentation
            List<AverageDTO> newDocAverages = Arrays.asList(
                    new AverageDTO(),
                    new AverageDTO()
            );

            // When - Modification de la propriété noteMoyenneDocumentation
            dashboardDTO.setNoteMoyenneDocumentation(newDocAverages);

            // Then - Vérification que la propriété a été modifiée
            assertThat(dashboardDTO.getNoteMoyenneDocumentation()).isEqualTo(newDocAverages);
            assertThat(dashboardDTO.getNoteMoyenneDocumentation()).hasSize(2);
        }

        /**
         * Vérifie que {@code setNoteMoyenneDocumentation} accepte {@code null} sans lever d'exception
         * et que {@code getNoteMoyenneDocumentation} retourne bien {@code null} après l'appel.
         */
        @Test
        @DisplayName("10 - setNoteMoyenneDocumentation avec null devrait accepter la valeur null")
        void testSetNoteMoyenneDocumentation_WithNull_ShouldAcceptNull() {
            // When - Définition à null
            dashboardDTO.setNoteMoyenneDocumentation(null);

            // Then - Vérification que la propriété est null
            assertThat(dashboardDTO.getNoteMoyenneDocumentation()).isNull();
        }
    }

    /**
     * Tests des getters et setters de la propriété {@code nbAvis}.
     * <p>
     * Vérifie la lecture, la modification et l'acceptation de {@code null}
     * pour la propriété représentant les statistiques du nombre d'avis.
     * </p>
     */
    @Nested
    @DisplayName("Tests du nombre d'avis")
    class NbAvisTests {

        /**
         * Vérifie que {@code setNbAvis} et {@code getNbAvis} fonctionnent
         * correctement lors d'une modification de la liste.
         * <p>
         * Après affectation d'une nouvelle liste de 4 éléments avec des données
         * mensuelles réalistes, le getter doit retourner cette liste et sa taille
         * doit être de 4.
         * </p>
         */
        @Test
        @DisplayName("11 - getNbAvis et setNbAvis devraient fonctionner correctement")
        void testNbAvisGetterSetter_ShouldWorkCorrectly() {
            // Given - Nouvelle liste de statistiques avec les constructeurs appropriés
            List<NbFeedbackDTO> newNbAvis = Arrays.asList(
                    new NbFeedbackDTO(2, 5, 7, "2024-03"),
                    new NbFeedbackDTO(4, 6, 10, "2024-04"),
                    new NbFeedbackDTO(1, 3, 4, "2024-05"),
                    new NbFeedbackDTO(6, 9, 15, "2024-06")
            );

            // When - Modification de la propriété nbAvis
            dashboardDTO.setNbAvis(newNbAvis);

            // Then - Vérification que la propriété a été modifiée
            assertThat(dashboardDTO.getNbAvis()).isEqualTo(newNbAvis);
            assertThat(dashboardDTO.getNbAvis()).hasSize(4);
        }

        /**
         * Vérifie que {@code setNbAvis} accepte {@code null} sans lever d'exception
         * et que {@code getNbAvis} retourne bien {@code null} après l'appel.
         */
        @Test
        @DisplayName("12 - setNbAvis avec null devrait accepter la valeur null")
        void testSetNbAvis_WithNull_ShouldAcceptNull() {
            // When - Définition à null
            dashboardDTO.setNbAvis(null);

            // Then - Vérification que la propriété est null
            assertThat(dashboardDTO.getNbAvis()).isNull();
        }
    }

    /**
     * Tests d'intégrité et de comportement avancé de {@link DashboardDTO}.
     * <p>
     * Vérifie que les propriétés sont indépendantes les unes des autres,
     * que les modifications successives sont toutes prises en compte, que
     * les références d'objets sont conservées sans copie défensive, et
     * qu'un dashboard initialement vide peut être enrichi par la suite.
     * </p>
     */
    @Nested
    @DisplayName("Tests d'intégrité")
    class IntegrityTests {

        /**
         * Vérifie que la modification d'une propriété n'affecte pas les autres
         * propriétés du {@link DashboardDTO}.
         * <p>
         * Après avoir remplacé {@code feedbacks} par une liste vide, les propriétés
         * {@code noteMoyenneComposants}, {@code noteMoyenneDocumentation} et {@code nbAvis} doivent
         * conserver leurs valeurs d'origine.
         * </p>
         */
        @Test
        @DisplayName("13 - Les modifications d'une propriété ne devraient pas affecter les autres")
        void testPropertyIndependence_ShouldMaintainOtherProperties() {
            // Given - État initial connu
            List<AverageDTO> originalLibAverages = dashboardDTO.getNoteMoyenneComposants();
            List<AverageDTO> originalDocAverages = dashboardDTO.getNoteMoyenneDocumentation();
            List<NbFeedbackDTO> originalNbAvis = dashboardDTO.getNbAvis();

            // When - Modification d'une seule propriété
            dashboardDTO.setFeedbacks(new ArrayList<>());

            // Then - Vérification que les autres propriétés sont inchangées
            assertThat(dashboardDTO.getFeedbacks()).isEmpty();
            assertThat(dashboardDTO.getNoteMoyenneComposants()).isEqualTo(originalLibAverages);
            assertThat(dashboardDTO.getNoteMoyenneDocumentation()).isEqualTo(originalDocAverages);
            assertThat(dashboardDTO.getNbAvis()).isEqualTo(originalNbAvis);
        }

        /**
         * Vérifie que des modifications successives sur toutes les propriétés
         * sont toutes correctement appliquées.
         * <p>
         * Chaque propriété est remplacée l'une après l'autre ; à la fin,
         * chaque getter doit retourner la nouvelle valeur affectée.
         * </p>
         */
        @Test
        @DisplayName("14 - Les modifications successives devraient toutes être prises en compte")
        void testSuccessiveModifications_ShouldAllBeApplied() {
            // Given - Nouvelles données pour chaque propriété
            List<FeedbackDTO> newFeedbacks = Arrays.asList(new FeedbackDTO());
            List<AverageDTO> newLibAverages = Arrays.asList(new AverageDTO());
            List<AverageDTO> newDocAverages = Arrays.asList(new AverageDTO());
            List<NbFeedbackDTO> newNbAvis = Arrays.asList(new NbFeedbackDTO(7, 11, 18, "2024-07"));

            // When - Modification successive de toutes les propriétés
            dashboardDTO.setFeedbacks(newFeedbacks);
            dashboardDTO.setNoteMoyenneComposants(newLibAverages);
            dashboardDTO.setNoteMoyenneDocumentation(newDocAverages);
            dashboardDTO.setNbAvis(newNbAvis);

            // Then - Vérification que toutes les modifications sont prises en compte
            assertThat(dashboardDTO.getFeedbacks()).isEqualTo(newFeedbacks);
            assertThat(dashboardDTO.getNoteMoyenneComposants()).isEqualTo(newLibAverages);
            assertThat(dashboardDTO.getNoteMoyenneDocumentation()).isEqualTo(newDocAverages);
            assertThat(dashboardDTO.getNbAvis()).isEqualTo(newNbAvis);
        }

        /**
         * Vérifie que le DTO conserve la référence exacte de la liste passée
         * en paramètre, sans effectuer de copie défensive.
         * <p>
         * Toute modification ultérieure de la liste originale doit être
         * immédiatement reflétée dans le DTO, confirmant l'absence de copie.
         * </p>
         */
        @Test
        @DisplayName("15 - Les références d'objets devraient être conservées")
        void testObjectReferences_ShouldBePreserved() {
            // Given - Nouvelle liste de feedbacks
            List<FeedbackDTO> newFeedbacks = new ArrayList<>();
            newFeedbacks.add(new FeedbackDTO());

            // When - Assignation de la liste
            dashboardDTO.setFeedbacks(newFeedbacks);

            // Then - Vérification que c'est la même référence d'objet
            assertThat(dashboardDTO.getFeedbacks()).isSameAs(newFeedbacks);

            // When - Modification de la liste originale
            newFeedbacks.add(new FeedbackDTO());

            // Then - Vérification que la modification est reflétée dans le DTO
            assertThat(dashboardDTO.getFeedbacks()).hasSize(2);
        }

        /**
         * Vérifie qu'un {@link DashboardDTO} initialisé avec des listes vides
         * peut être enrichi par des modifications ultérieures.
         * <p>
         * Après création avec quatre listes vides, les propriétés {@code feedbacks}
         * et {@code noteMoyenneComposants} sont remplacées par des données de test.
         * Les propriétés {@code noteMoyenneDocumentation} et {@code nbAvis} doivent rester
         * vides, confirmant l'indépendance des propriétés.
         * </p>
         */
        @Test
        @DisplayName("16 - Un dashboard vide devrait pouvoir être créé et modifié")
        void testEmptyDashboard_ShouldBeCreatableAndModifiable() {
            // Given - Dashboard avec listes vides
            DashboardDTO emptyDashboard = new DashboardDTO(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            // When - Vérification de l'état initial
            assertThat(emptyDashboard.getFeedbacks()).isEmpty();
            assertThat(emptyDashboard.getNoteMoyenneComposants()).isEmpty();
            assertThat(emptyDashboard.getNoteMoyenneDocumentation()).isEmpty();
            assertThat(emptyDashboard.getNbAvis()).isEmpty();

            // When - Ajout de données
            emptyDashboard.setFeedbacks(testFeedbacks);
            emptyDashboard.setNoteMoyenneComposants(testNoteMoyenneComposants);

            // Then - Vérification que les modifications sont prises en compte
            assertThat(emptyDashboard.getFeedbacks()).isEqualTo(testFeedbacks);
            assertThat(emptyDashboard.getNoteMoyenneComposants()).isEqualTo(testNoteMoyenneComposants);
            assertThat(emptyDashboard.getNoteMoyenneDocumentation()).isEmpty(); // Toujours vide
            assertThat(emptyDashboard.getNbAvis()).isEmpty(); // Toujours vide
        }
    }
}
