package fr.digital.notavis.unit.dto;

import fr.digital.notavis.dto.FeedbackCreationDTO;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Classe de tests unitaires pour la classe FeedbackCreationDTO.
 * <p>
 * Cette classe teste tous les aspects de la classe FeedbackCreationDTO incluant :
 * - La construction avec différents paramètres
 * - Les validations Bean Validation sur tous les champs
 * - Les getters et setters de toutes les propriétés
 * - La sérialisation/désérialisation JSON
 * - La gestion des propriétés inconnues
 * - Les méthodes générées par Lombok
 * </p>
 * <p>
 * Les tests sont organisés par fonctionnalité et incluent des tests paramétrés
 * pour valider les contraintes de validation de manière exhaustive.
 * </p>
 *
 * @see FeedbackCreationDTO
 * @see jakarta.validation.Validator
 * @see com.fasterxml.jackson.databind.ObjectMapper
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
@TestMethodOrder(MethodOrderer.DisplayName.class)
@DisplayName("Tests unitaires pour FeedbackCreationDTO")
class FeedbackCreationDTOTest {

    /**
     * Instance de {@link Validator} utilisée pour exécuter les règles de Bean Validation
     * sur les objets {@link FeedbackCreationDTO} dans l'ensemble de cette classe de tests.
     */
    private Validator validator;

    /**
     * Instance d'{@link ObjectMapper} utilisée pour les tests de sérialisation et
     * de désérialisation JSON de {@link FeedbackCreationDTO}.
     */
    private ObjectMapper objectMapper;

    /**
     * Instance de {@link FeedbackCreationDTO} initialisée avec des valeurs valides
     * et utilisée comme base dans la majorité des scénarios de test.
     */
    private FeedbackCreationDTO validFeedback;

    /**
     * Configuration initiale des outils de test.
     * <p>
     * Cette méthode initialise le validateur Bean Validation, l'ObjectMapper
     * et crée une instance valide de FeedbackCreationDTO pour les tests.
     * </p>
     */
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        objectMapper = new ObjectMapper();

        // Création d'un feedback valide pour les tests
        validFeedback = new FeedbackCreationDTO(
                "Application Test",
                "Commentaire de test valide",
                "JIRA-123",
                "Spring Boot",
                4,
                3
        );
    }

    /**
     * Regroupe les tests liés aux constructeurs de {@link FeedbackCreationDTO},
     * qu'il s'agisse du constructeur sans argument ou du constructeur avec
     * l'ensemble des propriétés.
     */
    @Nested
    @DisplayName("Tests des constructeurs")
    class ConstructorTests {

        /**
         * Teste le constructeur sans paramètres.
         * <p>
         * Vérifie que le constructeur par défaut généré par Lombok
         * initialise correctement l'objet avec des valeurs par défaut.
         * </p>
         */
        @Test
        @DisplayName("01 - Constructeur sans paramètres devrait créer un objet avec valeurs par défaut")
        void testNoArgsConstructor_ShouldCreateObjectWithDefaultValues() {
            // When - Création avec constructeur sans paramètres
            FeedbackCreationDTO feedback = new FeedbackCreationDTO();

            // Then - Vérification des valeurs par défaut
            assertThat(feedback.getApplicationUtilisatrice()).isNull();
            assertThat(feedback.getCommentaire()).isNull();
            assertThat(feedback.getIdTicketJira()).isNull();
            assertThat(feedback.getLibrairie()).isNull();
            assertThat(feedback.getNoteComposants()).isZero();
            assertThat(feedback.getNoteDocumentation()).isZero();
        }

        /**
         * Teste le constructeur avec tous les paramètres.
         * <p>
         * Vérifie que le constructeur complet généré par Lombok
         * initialise correctement toutes les propriétés.
         * </p>
         */
        @Test
        @DisplayName("02 - Constructeur avec tous les paramètres devrait initialiser toutes les propriétés")
        void testAllArgsConstructor_ShouldInitializeAllProperties() {
            // Given - Paramètres de test
            String app = "Test App";
            String commentaire = "Test commentaire";
            String jiraId = "TEST-456";
            String librairie = "React";
            int noteComposants = 5;
            int noteDocumentation = 4;

            // When - Création avec tous les paramètres
            FeedbackCreationDTO feedback = new FeedbackCreationDTO(
                    app, commentaire, jiraId, librairie, noteComposants, noteDocumentation
            );

            // Then - Vérification que toutes les propriétés sont correctement initialisées
            assertThat(feedback.getApplicationUtilisatrice()).isEqualTo(app);
            assertThat(feedback.getCommentaire()).isEqualTo(commentaire);
            assertThat(feedback.getIdTicketJira()).isEqualTo(jiraId);
            assertThat(feedback.getLibrairie()).isEqualTo(librairie);
            assertThat(feedback.getNoteComposants()).isEqualTo(noteComposants);
            assertThat(feedback.getNoteDocumentation()).isEqualTo(noteDocumentation);
        }
    }

    /**
     * Regroupe les tests vérifiant le bon fonctionnement de tous les getters
     * et setters de {@link FeedbackCreationDTO}.
     */
    @Nested
    @DisplayName("Tests des getters et setters")
    class GetterSetterTests {

        /**
         * Teste les getters et setters pour applicationUtilisatrice.
         * <p>
         * Vérifie que la propriété applicationUtilisatrice peut être
         * correctement modifiée et récupérée.
         * </p>
         */
        @Test
        @DisplayName("03 - Getters et setters applicationUtilisatrice devraient fonctionner")
        void testApplicationUtilisatriceGetterSetter_ShouldWork() {
            // Given - Nouvelle valeur
            String newApp = "Nouvelle Application";

            // When - Modification via setter
            validFeedback.setApplicationUtilisatrice(newApp);

            // Then - Vérification via getter
            assertThat(validFeedback.getApplicationUtilisatrice()).isEqualTo(newApp);
        }

        /**
         * Teste les getters et setters pour commentaire.
         * <p>
         * Vérifie que la propriété commentaire peut être
         * correctement modifiée et récupérée.
         * </p>
         */
        @Test
        @DisplayName("04 - Getters et setters commentaire devraient fonctionner")
        void testCommentaireGetterSetter_ShouldWork() {
            // Given - Nouveau commentaire
            String newCommentaire = "Nouveau commentaire de test";

            // When - Modification via setter
            validFeedback.setCommentaire(newCommentaire);

            // Then - Vérification via getter
            assertThat(validFeedback.getCommentaire()).isEqualTo(newCommentaire);
        }

        /**
         * Teste les getters et setters pour idTicketJira.
         * <p>
         * Vérifie que la propriété idTicketJira peut être
         * correctement modifiée et récupérée.
         * </p>
         */
        @Test
        @DisplayName("05 - Getters et setters idTicketJira devraient fonctionner")
        void testIdTicketJiraGetterSetter_ShouldWork() {
            // Given - Nouvel ID Jira
            String newJiraId = "NEW-789";

            // When - Modification via setter
            validFeedback.setIdTicketJira(newJiraId);

            // Then - Vérification via getter
            assertThat(validFeedback.getIdTicketJira()).isEqualTo(newJiraId);
        }

        /**
         * Teste les getters et setters pour librairie.
         * <p>
         * Vérifie que la propriété librairie peut être
         * correctement modifiée et récupérée.
         * </p>
         */
        @Test
        @DisplayName("06 - Getters et setters librairie devraient fonctionner")
        void testLibrairieGetterSetter_ShouldWork() {
            // Given - Nouvelle librairie
            String newLibrairie = "Angular";

            // When - Modification via setter
            validFeedback.setLibrairie(newLibrairie);

            // Then - Vérification via getter
            assertThat(validFeedback.getLibrairie()).isEqualTo(newLibrairie);
        }

        /**
         * Teste les getters et setters pour noteComposants.
         * <p>
         * Vérifie que la propriété noteComposants peut être
         * correctement modifiée et récupérée.
         * </p>
         */
        @Test
        @DisplayName("07 - Getters et setters noteComposants devraient fonctionner")
        void testNoteComposantsGetterSetter_ShouldWork() {
            // Given - Nouvelle note
            int newNote = 2;

            // When - Modification via setter
            validFeedback.setNoteComposants(newNote);

            // Then - Vérification via getter
            assertThat(validFeedback.getNoteComposants()).isEqualTo(newNote);
        }

        /**
         * Teste les getters et setters pour noteDocumentation.
         * <p>
         * Vérifie que la propriété noteDocumentation peut être
         * correctement modifiée et récupérée.
         * </p>
         */
        @Test
        @DisplayName("08 - Getters et setters noteDocumentation devraient fonctionner")
        void testNoteDocumentationGetterSetter_ShouldWork() {
            // Given - Nouvelle note
            int newNote = 1;

            // When - Modification via setter
            validFeedback.setNoteDocumentation(newNote);

            // Then - Vérification via getter
            assertThat(validFeedback.getNoteDocumentation()).isEqualTo(newNote);
        }
    }

    /**
     * Regroupe l'ensemble des tests relatifs aux contraintes Bean Validation
     * définies sur {@link FeedbackCreationDTO}.
     */
    @Nested
    @DisplayName("Tests de validation")
    class ValidationTests {

        /**
         * Teste la validation d'un objet entièrement valide.
         * <p>
         * Vérifie qu'un objet FeedbackCreationDTO avec toutes les propriétés
         * valides ne génère aucune violation de contrainte.
         * </p>
         */
        @Test
        @DisplayName("09 - Un feedback valide ne devrait avoir aucune violation")
        void testValidFeedback_ShouldHaveNoViolations() {
            // When - Validation d'un feedback valide
            Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);

            // Then - Aucune violation ne devrait être détectée
            assertThat(violations).isEmpty();
        }

        /**
         * Regroupe les scénarios de tests portant spécifiquement sur les
         * contraintes de validation du champ {@code commentaire}.
         */
        @Nested
        @DisplayName("Tests de validation du commentaire")
        class CommentaireValidationTests {

            /**
             * Teste la validation avec un commentaire null.
             * <p>
             * Vérifie que l'annotation @NotNull est correctement appliquée
             * sur le champ commentaire.
             * </p>
             */
            @Test
            @DisplayName("10 - Commentaire null devrait générer une violation")
            void testNullCommentaire_ShouldGenerateViolation() {
                // Given - Feedback avec commentaire null
                validFeedback.setCommentaire(null);

                // When - Validation
                Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);

                // Then - Une violation devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<FeedbackCreationDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath()).hasToString("commentaire");
                assertThat(violation.getMessage()).isEqualTo("Le commentaire est obligatoire");
            }

            /**
             * Teste la validation avec un commentaire dépassant 1000 caractères.
             * <p>
             * Vérifie que l'annotation @Size(max = 1000) est correctement appliquée
             * sur le champ commentaire.
             * </p>
             */
            @Test
            @DisplayName("11 - Commentaire trop long devrait générer une violation")
            void testTooLongCommentaire_ShouldGenerateViolation() {
                // Given - Commentaire de plus de 1000 caractères
                String longCommentaire = "a".repeat(1001);
                validFeedback.setCommentaire(longCommentaire);

                // When - Validation
                Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);

                // Then - Une violation devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<FeedbackCreationDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath()).hasToString("commentaire");
                assertThat(violation.getMessage()).isEqualTo("Le commentaire ne peut pas dépasser 1000 caractères");
            }

            /**
             * Teste la validation avec un commentaire de exactement 1000 caractères.
             * <p>
             * Vérifie que la limite maximale de 1000 caractères est inclusive.
             * </p>
             */
            @Test
            @DisplayName("12 - Commentaire de 1000 caractères exactement devrait être valide")
            void testMaxLengthCommentaire_ShouldBeValid() {
                // Given - Commentaire de exactement 1000 caractères
                String maxLengthCommentaire = "a".repeat(1000);
                validFeedback.setCommentaire(maxLengthCommentaire);

                // When - Validation
                Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);

                // Then - Aucune violation ne devrait être détectée
                assertThat(violations).isEmpty();
            }
        }

        /**
         * Regroupe les scénarios de tests portant spécifiquement sur les
         * contraintes de validation du champ {@code librairie}.
         */
        @Nested
        @DisplayName("Tests de validation de la librairie")
        class LibrairieValidationTests {

            /**
             * Teste la validation avec une librairie null.
             * <p>
             * Vérifie que l'annotation @NotNull est correctement appliquée
             * sur le champ librairie.
             * </p>
             */
            @Test
            @DisplayName("13 - Librairie null devrait générer une violation")
            void testNullLibrairie_ShouldGenerateViolation() {
                // Given - Feedback avec librairie null
                validFeedback.setLibrairie(null);

                // When - Validation
                Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);

                // Then - Une violation devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<FeedbackCreationDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath()).hasToString("librairie");
                assertThat(violation.getMessage()).isEqualTo("La librairie est obligatoire");
            }
        }

        /**
         * Regroupe les scénarios de tests portant sur les contraintes de
         * validation des champs {@code noteComposants} et {@code noteDocumentation}.
         */
        @Nested
        @DisplayName("Tests de validation des notes")
        class NotesValidationTests {

            /**
             * Teste la validation des notes librairie invalides.
             * <p>
             * Vérifie que les contraintes @Min et @Max sont correctement appliquées
             * sur le champ noteComposants.
             * </p>
             */
            @ParameterizedTest
            @DisplayName("14 - Notes librairie invalides devraient générer des violations")
            @ValueSource(ints = {-1, -5, 6, 10, 100})
            void testInvalidNoteComposants_ShouldGenerateViolation(int invalidNote) {
                // Given - Note librairie invalide
                validFeedback.setNoteComposants(invalidNote);

                // When - Validation
                Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);

                // Then - Une violation devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<FeedbackCreationDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath()).hasToString("noteComposants");
                assertThat(violation.getMessage()).contains("La note librairie doit être entre 0 et 5");
            }

            /**
             * Teste la validation des notes documentation invalides.
             * <p>
             * Vérifie que les contraintes @Min et @Max sont correctement appliquées
             * sur le champ noteDocumentation.
             * </p>
             */
            @ParameterizedTest
            @DisplayName("15 - Notes documentation invalides devraient générer des violations")
            @ValueSource(ints = {-1, -10, 6, 15, 50})
            void testInvalidNoteDocumentation_ShouldGenerateViolation(int invalidNote) {
                // Given - Note documentation invalide
                validFeedback.setNoteDocumentation(invalidNote);

                // When - Validation
                Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);

                // Then - Une violation devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<FeedbackCreationDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath()).hasToString("noteDocumentation");
                assertThat(violation.getMessage()).contains("La note documentation doit être entre 0 et 5");
            }

            /**
             * Teste la validation des notes valides.
             * <p>
             * Vérifie que toutes les notes dans la plage 0-5 sont acceptées.
             * </p>
             */
            @ParameterizedTest
            @DisplayName("16 - Notes valides ne devraient générer aucune violation")
            @CsvSource({
                    "0, 0",
                    "1, 1",
                    "2, 2",
                    "3, 3",
                    "4, 4",
                    "5, 5",
                    "0, 5",
                    "5, 0"
            })
            void testValidNotes_ShouldHaveNoViolations(int noteComposants, int noteDocumentation) {
                // Given - Notes valides
                validFeedback.setNoteComposants(noteComposants);
                validFeedback.setNoteDocumentation(noteDocumentation);

                // When - Validation
                Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);

                // Then - Aucune violation ne devrait être détectée
                assertThat(violations).isEmpty();
            }
        }

        /**
         * Teste la validation avec plusieurs violations simultanées.
         * <p>
         * Vérifie que le validateur peut détecter plusieurs erreurs
         * de validation en même temps.
         * </p>
         */
        @Test
        @DisplayName("17 - Plusieurs violations simultanées devraient être détectées")
        void testMultipleViolations_ShouldAllBeDetected() {
            // Given - Feedback avec plusieurs erreurs
            FeedbackCreationDTO invalidFeedback = new FeedbackCreationDTO();
            invalidFeedback.setCommentaire(null); // Violation NotNull
            invalidFeedback.setLibrairie(null); // Violation NotNull
            invalidFeedback.setNoteComposants(-1); // Violation Min
            invalidFeedback.setNoteDocumentation(6); // Violation Max

            // When - Validation
            Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(invalidFeedback);

            // Then - Quatre violations devraient être détectées
            assertThat(violations).hasSize(4);

            // Vérification que toutes les propriétés en erreur sont présentes
            Set<String> violatedProperties = violations.stream()
                    .map(v -> v.getPropertyPath().toString())
                    .collect(java.util.stream.Collectors.toSet());

            assertThat(violatedProperties).containsExactlyInAnyOrder(
                    "commentaire", "librairie", "noteComposants", "noteDocumentation"
            );
        }
    }

    /**
     * Regroupe les tests de sérialisation et de désérialisation JSON
     * de {@link FeedbackCreationDTO}.
     */
    @Nested
    @DisplayName("Tests de sérialisation JSON")
    class JsonSerializationTests {

        /**
         * Teste la sérialisation d'un objet FeedbackCreationDTO en JSON.
         * <p>
         * Vérifie que l'objet peut être correctement sérialisé en JSON
         * avec toutes ses propriétés.
         * </p>
         */
        @Test
        @DisplayName("18 - Sérialisation JSON devrait fonctionner correctement")
        void testJsonSerialization_ShouldWorkCorrectly() {
            // When - Sérialisation en JSON
            assertDoesNotThrow(() -> {
                String json = objectMapper.writeValueAsString(validFeedback);

                // Then - Vérification que le JSON contient les bonnes propriétés
                assertThat(json).contains("applicationUtilisatrice");
                assertThat(json).contains("commentaire");
                assertThat(json).contains("idTicketJira");
                assertThat(json).contains("librairie");
                assertThat(json).contains("noteComposants");
                assertThat(json).contains("noteDocumentation");
                assertThat(json).contains("Application Test");
                assertThat(json).contains("Spring Boot");
            });
        }

        /**
         * Teste la désérialisation d'un JSON en objet FeedbackCreationDTO.
         * <p>
         * Vérifie qu'un JSON valide peut être correctement désérialisé
         * en objet FeedbackCreationDTO.
         * </p>
         */
        @Test
        @DisplayName("19 - Désérialisation JSON devrait fonctionner correctement")
        void testJsonDeserialization_ShouldWorkCorrectly() throws Exception {
            // Given - JSON valide
            String json = """
                {
                    "applicationUtilisatrice": "Test App",
                    "commentaire": "Super librairie !",
                    "idTicketJira": "TEST-123",
                    "librairie": "Spring Boot",
                    "noteComposants": 5,
                    "noteDocumentation": 4
                }
                """;

            // When - Désérialisation
            FeedbackCreationDTO feedback = objectMapper.readValue(json, FeedbackCreationDTO.class);

            // Then - Vérification des propriétés désérialisées
            assertThat(feedback.getApplicationUtilisatrice()).isEqualTo("Test App");
            assertThat(feedback.getCommentaire()).isEqualTo("Super librairie !");
            assertThat(feedback.getIdTicketJira()).isEqualTo("TEST-123");
            assertThat(feedback.getLibrairie()).isEqualTo("Spring Boot");
            assertThat(feedback.getNoteComposants()).isEqualTo(5);
            assertThat(feedback.getNoteDocumentation()).isEqualTo(4);
        }

        /**
         * Teste la désérialisation avec des propriétés inconnues.
         * <p>
         * Vérifie que l'annotation @JsonIgnoreProperties(ignoreUnknown = true)
         * permet d'ignorer les propriétés non reconnues dans le JSON.
         * </p>
         */
        @Test
        @DisplayName("20 - Désérialisation avec propriétés inconnues devrait ignorer les propriétés supplémentaires")
        void testJsonDeserializationWithUnknownProperties_ShouldIgnoreExtra(){
            // Given - JSON avec propriétés inconnues
            String jsonWithUnknownProps = """
                {
                    "applicationUtilisatrice": "Test App",
                    "commentaire": "Bon feedback",
                    "librairie": "React",
                    "noteComposants": 3,
                    "noteDocumentation": 2,
                    "proprietéInconnue1": "valeur1",
                    "proprietéInconnue2": 123,
                    "objetInconnu": {
                        "nested": "value"
                    }
                }
                """;

            // When - Désérialisation (ne devrait pas lever d'exception)
            assertDoesNotThrow(() -> {
                FeedbackCreationDTO feedback = objectMapper.readValue(jsonWithUnknownProps, FeedbackCreationDTO.class);

                // Then - Vérification que seules les propriétés connues sont définies
                assertThat(feedback.getApplicationUtilisatrice()).isEqualTo("Test App");
                assertThat(feedback.getCommentaire()).isEqualTo("Bon feedback");
                assertThat(feedback.getLibrairie()).isEqualTo("React");
                assertThat(feedback.getNoteComposants()).isEqualTo(3);
                assertThat(feedback.getNoteDocumentation()).isEqualTo(2);
                assertThat(feedback.getIdTicketJira()).isNull(); // Non défini dans le JSON
            });
        }

        /**
         * Teste la désérialisation avec des valeurs null.
         * <p>
         * Vérifie que la désérialisation gère correctement les valeurs null
         * pour les propriétés optionnelles.
         * </p>
         */
        @Test
        @DisplayName("21 - Désérialisation avec valeurs null devrait fonctionner")
        void testJsonDeserializationWithNulls_ShouldWork() throws Exception {
            // Given - JSON avec certaines valeurs null
            String jsonWithNulls = """
                {
                    "applicationUtilisatrice": null,
                    "commentaire": "Commentaire valide",
                    "idTicketJira": null,
                    "librairie": "Vue.js",
                    "noteComposants": 2,
                    "noteDocumentation": 3
                }
                """;

            // When - Désérialisation
            FeedbackCreationDTO feedback = objectMapper.readValue(jsonWithNulls, FeedbackCreationDTO.class);

            // Then - Vérification des valeurs
            assertThat(feedback.getApplicationUtilisatrice()).isNull();
            assertThat(feedback.getCommentaire()).isEqualTo("Commentaire valide");
            assertThat(feedback.getIdTicketJira()).isNull();
            assertThat(feedback.getLibrairie()).isEqualTo("Vue.js");
            assertThat(feedback.getNoteComposants()).isEqualTo(2);
            assertThat(feedback.getNoteDocumentation()).isEqualTo(3);
        }
    }

    /**
     * Regroupe les tests des méthodes générées par Lombok pour
     * {@link FeedbackCreationDTO} (constructeurs, {@code equals},
     * {@code hashCode}, {@code toString}).
     */
    @Nested
    @DisplayName("Tests des méthodes Lombok")
    class LombokTests {

        /**
         * Teste la méthode equals générée par Lombok.
         * <p>
         * Vérifie que deux objets avec les mêmes valeurs sont considérés
         * comme égaux et que des objets différents ne le sont pas.
         * </p>
         */
        @Test
        @DisplayName("22 - equals devrait comparer correctement les objets")
        void testEquals_ShouldCompareObjectsCorrectly() {
            // Given - Deux objets identiques
            FeedbackCreationDTO feedback1 = new FeedbackCreationDTO(
                    "App", "Commentaire", "JIRA-1", "Lib", 3, 4
            );
            FeedbackCreationDTO feedback2 = new FeedbackCreationDTO(
                    "App", "Commentaire", "JIRA-1", "Lib", 3, 4
            );
            FeedbackCreationDTO feedback3 = new FeedbackCreationDTO(
                    "App", "Autre commentaire", "JIRA-1", "Lib", 3, 4
            );

            // Then - Tests d'égalité
            assertThat(feedback1)
                    .isEqualTo(feedback2)
                    .isNotEqualTo(feedback3)
                    .isNotEqualTo(null)
                    .isEqualTo(feedback1);
        }

        /**
         * Teste la méthode hashCode générée par Lombok.
         * <p>
         * Vérifie que des objets égaux ont le même hashCode et que
         * des objets différents ont des hashCodes différents (dans la mesure du possible).
         * </p>
         */
        @Test
        @DisplayName("23 - hashCode devrait être cohérent avec equals")
        void testHashCode_ShouldBeConsistentWithEquals() {
            // Given - Deux objets identiques
            FeedbackCreationDTO feedback1 = new FeedbackCreationDTO(
                    "App", "Commentaire", "JIRA-1", "Lib", 3, 4
            );
            FeedbackCreationDTO feedback2 = new FeedbackCreationDTO(
                    "App", "Commentaire", "JIRA-1", "Lib", 3, 4
            );

            // Then - HashCodes devraient être identiques pour des objets égaux
            assertThat(feedback1).hasSameHashCodeAs(feedback2);

            // Et le hashCode devrait être stable
            int originalHashCode = feedback1.hashCode();
            assertThat(feedback1.hashCode()).isEqualTo(originalHashCode);

            // Modification d'un objet devrait changer son hashCode
            feedback1.setCommentaire("Nouveau commentaire");
            assertThat(feedback1.hashCode()).isNotEqualTo(originalHashCode);
        }

        /**
         * Teste la méthode toString générée par Lombok.
         * <p>
         * Vérifie que la méthode toString génère une représentation textuelle
         * contenant toutes les propriétés de l'objet.
         * </p>
         */
        @Test
        @DisplayName("24 - toString devrait contenir toutes les propriétés")
        void testToString_ShouldContainAllProperties() {
            // When - Appel de toString
            String result = validFeedback.toString();

            // Then - Vérification que toutes les propriétés sont présentes
            assertThat(result)
                    .contains("FeedbackCreationDTO")
                    .contains("applicationUtilisatrice=Application Test")
                    .contains("commentaire=Commentaire de test valide")
                    .contains("idTicketJira=JIRA-123")
                    .contains("librairie=Spring Boot")
                    .contains("noteComposants=4")
                    .contains("noteDocumentation=3");
        }

        /**
         * Teste la méthode toString avec des valeurs null.
         * <p>
         * Vérifie que toString gère correctement les propriétés null.
         * </p>
         */
        @Test
        @DisplayName("25 - toString devrait gérer les valeurs null")
        void testToString_ShouldHandleNullValues() {
            // Given - Feedback avec certaines valeurs null
            FeedbackCreationDTO feedbackWithNulls = new FeedbackCreationDTO(
                    null, "Commentaire", null, "Librairie", 2, 1
            );

            // When - Appel de toString
            String result = feedbackWithNulls.toString();

            // Then - Vérification de la gestion des null
            assertThat(result)
                    .contains("applicationUtilisatrice=null")
                    .contains("idTicketJira=null")
                    .contains("commentaire=Commentaire")
                    .contains("librairie=Librairie");
        }
    }

    /**
     * Regroupe les tests d'intégrité et de comportement avancé visant à
     * vérifier la cohérence globale de {@link FeedbackCreationDTO} dans
     * différents scénarios d'utilisation.
     */
    @Nested
    @DisplayName("Tests d'intégrité")
    class IntegrityTests {

        /**
         * Teste l'immutabilité des validations après modification.
         * <p>
         * Vérifie qu'un objet initialement valide peut devenir invalide
         * après modification et vice versa.
         * </p>
         */
        @Test
        @DisplayName("26 - La validation devrait s'adapter aux modifications")
        void testValidationAfterModification_ShouldAdaptToChanges() {
            // Given - Feedback initialement valide
            assertThat(validator.validate(validFeedback)).isEmpty();

            // When - Modification rendant l'objet invalide
            validFeedback.setCommentaire(null);
            validFeedback.setNoteComposants(-1);

            // Then - L'objet devrait maintenant être invalide
            Set<ConstraintViolation<FeedbackCreationDTO>> violations = validator.validate(validFeedback);
            assertThat(violations).hasSize(2);

            // When - Correction des erreurs
            validFeedback.setCommentaire("Commentaire corrigé");
            validFeedback.setNoteComposants(3);

            // Then - L'objet devrait redevenir valide
            violations = validator.validate(validFeedback);
            assertThat(violations).isEmpty();
        }

        /**
         * Teste la cohérence entre sérialisation et validation.
         * <p>
         * Vérifie qu'un objet sérialisé puis désérialisé conserve
         * ses propriétés de validation.
         * </p>
         */
        @Test
        @DisplayName("27 - La cohérence devrait être maintenue après sérialisation/désérialisation")
        void testConsistencyAfterSerialization_ShouldBeMaintained() throws Exception {
            // Given - Feedback valide original
            assertThat(validator.validate(validFeedback)).isEmpty();

            // When - Sérialisation puis désérialisation
            String json = objectMapper.writeValueAsString(validFeedback);
            FeedbackCreationDTO deserializedFeedback = objectMapper.readValue(json, FeedbackCreationDTO.class);

            // Then - L'objet désérialisé devrait être égal à l'original
            assertThat(deserializedFeedback).isEqualTo(validFeedback);

            // Et devrait également être valide
            assertThat(validator.validate(deserializedFeedback)).isEmpty();
        }

        /**
         * Teste le comportement avec des chaînes vides.
         * <p>
         * Vérifie que les chaînes vides sont acceptées pour les champs
         * optionnels et gérées correctement pour les champs obligatoires.
         * </p>
         */
        @Test
        @DisplayName("28 - Les chaînes vides devraient être gérées correctement")
        void testEmptyStrings_ShouldBeHandledCorrectly() {
            // Given - Feedback avec chaînes vides
            FeedbackCreationDTO feedbackWithEmptyStrings = new FeedbackCreationDTO(
                    "", // Application vide (optionnel)
                    "Commentaire valide", // Commentaire valide
                    "", // Jira ID vide (optionnel)
                    "Librairie valide", // Librairie valide
                    2, 3
            );

            // When - Validation
            Set<ConstraintViolation<FeedbackCreationDTO>> violations =
                    validator.validate(feedbackWithEmptyStrings);

            // Then - Aucune violation (les chaînes vides sont acceptées)
            assertThat(violations).isEmpty();

            // When - Commentaire vide (obligatoire mais vide accepté par @NotNull)
            feedbackWithEmptyStrings.setCommentaire("");
            violations = validator.validate(feedbackWithEmptyStrings);

            // Then - Toujours valide (@NotNull accepte les chaînes vides)
            assertThat(violations).isEmpty();
        }

        /**
         * Teste le comportement avec des valeurs extrêmes pour les notes.
         * <p>
         * Vérifie que les valeurs limites (0 et 5) sont correctement acceptées
         * pour les deux types de notes.
         * </p>
         */
        @Test
        @DisplayName("29 - Les valeurs extrêmes des notes devraient être gérées correctement")
        void testExtremeNoteValues_ShouldBeHandledCorrectly() {
            // Test avec notes minimales (0)
            validFeedback.setNoteComposants(0);
            validFeedback.setNoteDocumentation(0);
            assertThat(validator.validate(validFeedback)).isEmpty();

            // Test avec notes maximales (5)
            validFeedback.setNoteComposants(5);
            validFeedback.setNoteDocumentation(5);
            assertThat(validator.validate(validFeedback)).isEmpty();

            // Test avec combinaisons extrêmes
            validFeedback.setNoteComposants(0);
            validFeedback.setNoteDocumentation(5);
            assertThat(validator.validate(validFeedback)).isEmpty();

            validFeedback.setNoteComposants(5);
            validFeedback.setNoteDocumentation(0);
            assertThat(validator.validate(validFeedback)).isEmpty();
        }
    }
}
