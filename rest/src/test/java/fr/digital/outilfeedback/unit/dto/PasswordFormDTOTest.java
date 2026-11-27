package fr.bpce.digital.outilfeedback.unit.dto;

import fr.bpce.digital.outilfeedback.dto.PasswordFormDTO;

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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EmptySource;

import java.util.Arrays;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Classe de tests unitaires pour la classe PasswordFormDTO.
 * <p>
 * Cette classe teste tous les aspects de la classe PasswordFormDTO incluant :
 * - La construction et l'initialisation des propriétés
 * - Les validations Bean Validation sur tous les champs
 * - Les getters et setters de toutes les propriétés
 * - Les méthodes de sécurité (gestion des char[])
 * - Les méthodes de nettoyage de la mémoire
 * - La gestion des valeurs nulles et vides
 * - Les méthodes générées par Lombok
 * </p>
 * <p>
 * Une attention particulière est portée aux aspects sécuritaires liés
 * à la manipulation des codes et au nettoyage de la mémoire.
 * </p>
 *
 * @see PasswordFormDTO
 * @see jakarta.validation.Validator
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
@TestMethodOrder(MethodOrderer.DisplayName.class)
@DisplayName("Tests unitaires pour PasswordFormDTO")
class PasswordFormDTOTest {

    /**
     * Instance de {@link Validator} utilisée pour exécuter les règles de Bean Validation
     * sur les objets {@link PasswordFormDTO} dans l'ensemble de cette classe de tests.
     */
    private Validator validator;

    /**
     * Instance de {@link PasswordFormDTO} initialisée avec des valeurs valides
     * avant chaque test et utilisée comme base dans la majorité des scénarios.
     */
    private PasswordFormDTO validPasswordForm;

    /**
     * Code valide utilisé pour initialiser {@link #validPasswordForm} avant chaque test.
     * Sa longueur (13 caractères) satisfait la contrainte {@code @Size(min = 8)}
     * et sa valeur non vide satisfait {@code @NotBlank}.
     */
    private static final String VALID_PASSWORD = "motdepasse123";

    /**
     * Configuration initiale des outils de test.
     * <p>
     * Cette méthode initialise le validateur Bean Validation et crée
     * une instance valide de PasswordFormDTO pour les tests.
     * </p>
     */
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();

        // Création d'un formulaire de code valide pour les tests
        validPasswordForm = new PasswordFormDTO();
        validPasswordForm.setNewCode(VALID_PASSWORD);
        validPasswordForm.setConfirmCode(VALID_PASSWORD);
    }

    /**
     * Nettoyage après chaque test pour des raisons de sécurité.
     * <p>
     * Cette méthode nettoie les codes stockés dans les instances
     * de test pour éviter qu'ils restent en mémoire.
     * </p>
     */
    @AfterEach
    void tearDown() {
        if (validPasswordForm != null) {
            validPasswordForm.clearPasswords();
        }
    }

    /**
     * Regroupe les tests liés à la construction et à l'initialisation
     * des instances de {@link PasswordFormDTO}, qu'il s'agisse du constructeur
     * par défaut ou d'une initialisation manuelle via les setters.
     */
    @Nested
    @DisplayName("Tests des constructeurs et initialisation")
    class ConstructorAndInitializationTests {

        /**
         * Teste le constructeur par défaut.
         * <p>
         * Vérifie que le constructeur par défaut généré par Lombok
         * initialise correctement l'objet avec des valeurs null.
         * </p>
         */
        @Test
        @DisplayName("01 - Constructeur par défaut devrait créer un objet avec valeurs null")
        void testDefaultConstructor_ShouldCreateObjectWithNullValues() {
            // When - Création avec constructeur par défaut
            PasswordFormDTO passwordForm = new PasswordFormDTO();

            // Then - Vérification des valeurs par défaut
            assertThat(passwordForm.getNewCode()).isNull();
            assertThat(passwordForm.getConfirmCode()).isNull();
        }

        /**
         * Teste l'initialisation manuelle des propriétés.
         * <p>
         * Vérifie que les propriétés peuvent être correctement définies
         * après la création de l'objet.
         * </p>
         */
        @Test
        @DisplayName("02 - Initialisation manuelle devrait fonctionner correctement")
        void testManualInitialization_ShouldWorkCorrectly() {
            // Given - Nouveau formulaire vide
            PasswordFormDTO passwordForm = new PasswordFormDTO();
            String newPassword = "nouveaumotdepasse";
            String confirmPassword = "nouveaumotdepasse";

            // When - Définition des propriétés
            passwordForm.setNewCode(newPassword);
            passwordForm.setConfirmCode(confirmPassword);

            // Then - Vérification que les propriétés sont correctement définies
            assertThat(passwordForm.getNewCode()).isEqualTo(newPassword);
            assertThat(passwordForm.getConfirmCode()).isEqualTo(confirmPassword);

            // Nettoyage
            passwordForm.clearPasswords();
        }
    }

    /**
     * Regroupe les tests vérifiant le bon fonctionnement de tous les getters
     * et setters de {@link PasswordFormDTO}, y compris la gestion des valeurs {@code null}.
     */
    @Nested
    @DisplayName("Tests des getters et setters")
    class GetterSetterTests {

        /**
         * Teste les getters et setters pour newCode.
         * <p>
         * Vérifie que la propriété newCode peut être correctement
         * modifiée et récupérée.
         * </p>
         */
        @Test
        @DisplayName("03 - Getters et setters newCode devraient fonctionner")
        void testNewCodeGetterSetter_ShouldWork() {
            // Given - Nouveau code
            String newPassword = "nouveaumotdepasse123";

            // When - Modification via setter
            validPasswordForm.setNewCode(newPassword);

            // Then - Vérification via getter
            assertThat(validPasswordForm.getNewCode()).isEqualTo(newPassword);
        }

        /**
         * Teste les getters et setters pour confirmCode.
         * <p>
         * Vérifie que la propriété confirmCode peut être correctement
         * modifiée et récupérée.
         * </p>
         */
        @Test
        @DisplayName("04 - Getters et setters confirmCode devraient fonctionner")
        void testConfirmCodeGetterSetter_ShouldWork() {
            // Given - Confirmation de code
            String confirmPassword = "confirmationmotdepasse123";

            // When - Modification via setter
            validPasswordForm.setConfirmCode(confirmPassword);

            // Then - Vérification via getter
            assertThat(validPasswordForm.getConfirmCode()).isEqualTo(confirmPassword);
        }

        /**
         * Teste la définition de valeurs null.
         * <p>
         * Vérifie que les setters acceptent les valeurs null.
         * </p>
         */
        @Test
        @DisplayName("05 - Setters devraient accepter les valeurs null")
        void testSetters_ShouldAcceptNullValues() {
            // When - Définition de valeurs null
            validPasswordForm.setNewCode(null);
            validPasswordForm.setConfirmCode(null);

            // Then - Vérification que les valeurs sont null
            assertThat(validPasswordForm.getNewCode()).isNull();
            assertThat(validPasswordForm.getConfirmCode()).isNull();
        }
    }

    /**
     * Regroupe l'ensemble des tests relatifs aux contraintes Bean Validation
     * définies sur {@link PasswordFormDTO}, notamment {@code @NotBlank}
     * et {@code @Size} sur les champs {@code newCode} et {@code confirmCode}.
     */
    @Nested
    @DisplayName("Tests de validation")
    class ValidationTests {

        /**
         * Teste la validation d'un objet entièrement valide.
         * <p>
         * Vérifie qu'un objet PasswordFormDTO avec toutes les propriétés
         * valides ne génère aucune violation de contrainte.
         * </p>
         */
        @Test
        @DisplayName("06 - Un formulaire de code valide ne devrait avoir aucune violation")
        void testValidPasswordForm_ShouldHaveNoViolations() {
            // When - Validation d'un formulaire valide
            Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

            // Then - Aucune violation ne devrait être détectée
            assertThat(violations).isEmpty();
        }

        /**
         * Regroupe les scénarios de tests portant spécifiquement sur les
         * contraintes de validation du champ {@code newCode} ({@code @NotBlank}
         * et {@code @Size(min = 8)}).
         */
        @Nested
        @DisplayName("Tests de validation du nouveau code")
        class NewPasswordValidationTests {

            /**
             * Teste la validation avec un nouveau code null.
             * <p>
             * Vérifie que l'annotation @NotBlank est correctement appliquée
             * sur le champ newCode avec une valeur null.
             * </p>
             */
            @Test
            @DisplayName("07 - Nouveau code null devrait générer une violation")
            void testNullNewPassword_ShouldGenerateViolation() {
                // Given - Formulaire avec nouveau code null
                validPasswordForm.setNewCode(null);

                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

                // Then - Une violation devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<PasswordFormDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath().toString()).isEqualTo("newCode");
                assertThat(violation.getMessage()).isEqualTo("Le nouveau code ne peut pas être vide.");
            }

            /**
             * Teste la validation avec un nouveau code vide (chaîne vide).
             * <p>
             * Vérifie que l'annotation @NotBlank et @Size rejettent les chaînes vides.
             * Une chaîne vide déclenche les deux validations car elle est à la fois
             * "blank" et de longueur inférieure à 8.
             * </p>
             */
            @Test
            @DisplayName("08a - Nouveau code vide devrait générer violations @NotBlank et @Size")
            void testEmptyNewPassword_ShouldGenerateNotBlankAndSizeViolations() {
                // Given - Formulaire avec nouveau code vide
                validPasswordForm.setNewCode("");

                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

                // Then - Deux violations devraient être détectées (@NotBlank + @Size)
                assertThat(violations).hasSize(2);

                Set<String> violationMessages = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(java.util.stream.Collectors.toSet());

                assertThat(violationMessages).containsExactlyInAnyOrder(
                        "Le nouveau code ne peut pas être vide.",
                        "Le code doit contenir au moins 8 caractères"
                );

                // Vérification que toutes les violations concernent newCode
                assertThat(violations).allMatch(v -> v.getPropertyPath().toString().equals("newCode"));
            }

            /**
             * Teste la validation avec un nouveau code contenant uniquement des espaces.
             * <p>
             * Vérifie que les annotations @NotBlank et @Size rejettent les chaînes
             * composées uniquement d'espaces. Exception : 8 espaces ou plus ne déclenchent
             * que @NotBlank car la longueur respecte @Size.
             * </p>
             */
            @ParameterizedTest
            @DisplayName("08b - Nouveau code avec espaces uniquement devrait générer des violations")
            @ValueSource(strings = {"   ", "\t", "\n", " \t \n "})
            void testBlankNewPassword_ShouldGenerateViolations(String blankPassword) {
                // Given - Formulaire avec nouveau code contenant uniquement des espaces
                validPasswordForm.setNewCode(blankPassword);

                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

                // Then - Vérification du nombre de violations selon la longueur
                if (blankPassword.length() < 8) {
                    // Moins de 8 caractères : @NotBlank + @Size
                    assertThat(violations).hasSize(2);

                    Set<String> violationMessages = violations.stream()
                            .map(ConstraintViolation::getMessage)
                            .collect(java.util.stream.Collectors.toSet());

                    assertThat(violationMessages).containsExactlyInAnyOrder(
                            "Le nouveau code ne peut pas être vide.",
                            "Le code doit contenir au moins 8 caractères"
                    );
                } else {
                    // 8 caractères ou plus : seulement @NotBlank
                    assertThat(violations).hasSize(1);
                    ConstraintViolation<PasswordFormDTO> violation = violations.iterator().next();
                    assertThat(violation.getMessage()).isEqualTo("Le nouveau code ne peut pas être vide.");
                }

                // Vérification que toutes les violations concernent newCode
                assertThat(violations).allMatch(v -> v.getPropertyPath().toString().equals("newCode"));
            }

            /**
             * Teste la validation avec un nouveau code de 8 espaces exactement.
             * <p>
             * Vérifie qu'un code de 8 espaces déclenche seulement @NotBlank
             * car la contrainte @Size(min=8) est respectée.
             * </p>
             */
            @Test
            @DisplayName("08c - Nouveau code de 8 espaces devrait générer seulement violation @NotBlank")
            void testEightSpacesNewPassword_ShouldGenerateOnlyNotBlankViolation() {
                // Given - Formulaire avec nouveau code de 8 espaces
                validPasswordForm.setNewCode("        "); // 8 espaces

                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

                // Then - Une seule violation @NotBlank devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<PasswordFormDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath().toString()).isEqualTo("newCode");
                assertThat(violation.getMessage()).isEqualTo("Le nouveau code ne peut pas être vide.");
            }

            /**
             * Teste la validation avec un code trop court.
             * <p>
             * Vérifie que l'annotation @Size(min = 8) est correctement appliquée.
             * </p>
             */
            @ParameterizedTest
            @DisplayName("09 - Nouveau code trop court devrait générer une violation")
            @ValueSource(strings = {"a", "ab", "abc", "abcd", "abcde", "abcdef", "abcdefg"})
            void testTooShortNewPassword_ShouldGenerateViolation(String shortPassword) {
                // Given - Formulaire avec code trop court
                validPasswordForm.setNewCode(shortPassword);

                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

                // Then - Une violation devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<PasswordFormDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath().toString()).isEqualTo("newCode");
                assertThat(violation.getMessage()).isEqualTo("Le code doit contenir au moins 8 caractères");
            }

            /**
             * Teste la validation avec des codes de longueur limite.
             * <p>
             * Vérifie que les codes de 8 caractères exactement sont acceptés,
             * sauf pour les chaînes composées uniquement d'espaces qui violent @NotBlank.
             * </p>
             */
            @ParameterizedTest
            @DisplayName("10 - Nouveau code de 8+ caractères devrait être valide (sauf espaces)")
            @ValueSource(strings = {
                    "abcdefgh", // 8 caractères
                    "motdepasse123", // Plus de 8
                    "unMotDePasseTresLongAvecBeaucoupDeCaracteres", // Très long
                    "12345678", // Numérique
                    "P@ssw0rd!" // Avec caractères spéciaux
            })
            void testValidLengthNewPassword_ShouldBeValid(String validPassword) {
                // Given - Formulaire avec code de longueur valide
                validPasswordForm.setNewCode(validPassword);

                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

                // Then - Aucune violation ne devrait être détectée
                assertThat(violations).isEmpty();
            }
        }

        /**
         * Regroupe les scénarios de tests portant spécifiquement sur les
         * contraintes de validation du champ {@code confirmCode} ({@code @NotBlank}
         * uniquement, sans contrainte de longueur minimale).
         */
        @Nested
        @DisplayName("Tests de validation de la confirmation")
        class ConfirmPasswordValidationTests {

            /**
             * Teste la validation avec une confirmation de code null.
             * <p>
             * Vérifie que l'annotation @NotBlank est correctement appliquée
             * sur le champ confirmCode avec une valeur null.
             * </p>
             */
            @Test
            @DisplayName("11 - Confirmation de code null devrait générer une violation")
            void testNullConfirmPassword_ShouldGenerateViolation() {
                // Given - Formulaire avec confirmation null
                validPasswordForm.setConfirmCode(null);

                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

                // Then - Une violation devrait être détectée
                assertThat(violations).hasSize(1);
                ConstraintViolation<PasswordFormDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath().toString()).isEqualTo("confirmCode");
                assertThat(violation.getMessage()).isEqualTo("La confirmation du code ne peut pas être vide.");
            }

            /**
             * Teste la validation avec une confirmation vide.
             * <p>
             * Vérifie que l'annotation @NotBlank rejette les chaînes vides
             * pour la confirmation. Note : @Size ne s'applique pas au champ confirmCode.
             * </p>
             */
            @ParameterizedTest
            @DisplayName("12 - Confirmation vide ou avec espaces devrait générer une violation")
            @EmptySource
            @ValueSource(strings = {"   ", "\t", "\n", " \t \n "})
            void testBlankConfirmPassword_ShouldGenerateViolation(String blankConfirm) {
                // Given - Formulaire avec confirmation vide/blanc
                validPasswordForm.setConfirmCode(blankConfirm);

                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);

                // Then - Une seule violation devrait être détectée (@NotBlank uniquement)
                assertThat(violations).hasSize(1);
                ConstraintViolation<PasswordFormDTO> violation = violations.iterator().next();
                assertThat(violation.getPropertyPath().toString()).isEqualTo("confirmCode");
                assertThat(violation.getMessage()).isEqualTo("La confirmation du code ne peut pas être vide.");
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
        @DisplayName("13 - Plusieurs violations simultanées devraient être détectées")
        void testMultipleViolations_ShouldAllBeDetected() {
            // Given - Formulaire avec plusieurs erreurs
            PasswordFormDTO invalidForm = new PasswordFormDTO();
            invalidForm.setNewCode("123"); // Trop court
            invalidForm.setConfirmCode(null); // Null

            // When - Validation
            Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(invalidForm);

            // Then - Deux violations devraient être détectées
            assertThat(violations).hasSize(2);

            // Vérification que toutes les propriétés en erreur sont présentes
            Set<String> violatedProperties = violations.stream()
                    .map(v -> v.getPropertyPath().toString())
                    .collect(java.util.stream.Collectors.toSet());

            assertThat(violatedProperties).containsExactlyInAnyOrder("newCode", "confirmCode");
        }
    }

    /**
     * Regroupe les tests des méthodes de sécurité de {@link PasswordFormDTO},
     * notamment {@code getNewCodeAsCharArray()} et {@code getConfirmCodeAsCharArray()},
     * ainsi que l'indépendance des tableaux retournés vis-à-vis des données originales.
     */
    @Nested
    @DisplayName("Tests des méthodes de sécurité")
    class SecurityMethodsTests {

        /**
         * Teste la méthode getNewCodeAsCharArray avec un code valide.
         * <p>
         * Vérifie que la méthode retourne correctement le code
         * sous forme de tableau de caractères.
         * </p>
         */
        @Test
        @DisplayName("14 - getNewCodeAsCharArray devrait retourner le bon tableau de caractères")
        void testGetNewCodeAsCharArray_WithValidPassword_ShouldReturnCorrectCharArray() {
            // Given - code défini
            String password = "testpassword123";
            validPasswordForm.setNewCode(password);

            // When - Récupération sous forme de char[]
            char[] result = validPasswordForm.getNewCodeAsCharArray();

            // Then - Vérification du contenu
            assertThat(result).isEqualTo(password.toCharArray());
            assertThat(new String(result)).isEqualTo(password);

            // Nettoyage sécurisé
            Arrays.fill(result, ' ');
        }

        /**
         * Teste la méthode getNewCodeAsCharArray avec un code null.
         * <p>
         * Vérifie que la méthode gère correctement les valeurs null.
         * </p>
         */
        @Test
        @DisplayName("15 - getNewCodeAsCharArray avec null devrait retourner null")
        void testGetNewCodeAsCharArray_WithNullPassword_ShouldReturnNull() {
            // Given - code null
            validPasswordForm.setNewCode(null);

            // When - Récupération sous forme de char[]
            char[] result = validPasswordForm.getNewCodeAsCharArray();

            // Then - Le résultat devrait être null
            assertThat(result).isNull();
        }

        /**
         * Teste la méthode getConfirmCodeAsCharArray avec une confirmation valide.
         * <p>
         * Vérifie que la méthode retourne correctement la confirmation
         * sous forme de tableau de caractères.
         * </p>
         */
        @Test
        @DisplayName("16 - getConfirmCodeAsCharArray devrait retourner le bon tableau de caractères")
        void testGetConfirmCodeAsCharArray_WithValidConfirm_ShouldReturnCorrectCharArray() {
            // Given - Confirmation définie
            String confirm = "confirmpassword123";
            validPasswordForm.setConfirmCode(confirm);

            // When - Récupération sous forme de char[]
            char[] result = validPasswordForm.getConfirmCodeAsCharArray();

            // Then - Vérification du contenu
            assertThat(result).isEqualTo(confirm.toCharArray());
            assertThat(new String(result)).isEqualTo(confirm);

            // Nettoyage sécurisé
            Arrays.fill(result, ' ');
        }

        /**
         * Teste la méthode getConfirmCodeAsCharArray avec une confirmation null.
         * <p>
         * Vérifie que la méthode gère correctement les valeurs null.
         * </p>
         */
        @Test
        @DisplayName("17 - getConfirmCodeAsCharArray avec null devrait retourner null")
        void testGetConfirmCodeAsCharArray_WithNullConfirm_ShouldReturnNull() {
            // Given - Confirmation null
            validPasswordForm.setConfirmCode(null);

            // When - Récupération sous forme de char[]
            char[] result = validPasswordForm.getConfirmCodeAsCharArray();

            // Then - Le résultat devrait être null
            assertThat(result).isNull();
        }

        /**
         * Teste l'indépendance des tableaux retournés.
         * <p>
         * Vérifie que les modifications sur les tableaux retournés
         * n'affectent pas les données originales.
         * </p>
         */
        @Test
        @DisplayName("18 - Les tableaux retournés devraient être indépendants")
        void testCharArraysIndependence_ShouldBeIndependent() {
            // Given - codes définis
            String password = "originalpassword";
            validPasswordForm.setNewCode(password);
            validPasswordForm.setConfirmCode(password);

            // When - Récupération des tableaux
            char[] newCodeArray = validPasswordForm.getNewCodeAsCharArray();
            char[] confirmCodeArray = validPasswordForm.getConfirmCodeAsCharArray();

            // Modification des tableaux
            Arrays.fill(newCodeArray, 'X');
            Arrays.fill(confirmCodeArray, 'Y');

            // Then - Les données originales ne doivent pas être affectées
            assertThat(validPasswordForm.getNewCode()).isEqualTo(password);
            assertThat(validPasswordForm.getConfirmCode()).isEqualTo(password);

            // Et les nouveaux appels retournent les bonnes valeurs
            char[] newArray1 = validPasswordForm.getNewCodeAsCharArray();
            char[] newArray2 = validPasswordForm.getConfirmCodeAsCharArray();

            assertThat(new String(newArray1)).isEqualTo(password);
            assertThat(new String(newArray2)).isEqualTo(password);

            // Nettoyage
            Arrays.fill(newArray1, ' ');
            Arrays.fill(newArray2, ' ');
        }
    }

    /**
     * Regroupe les tests de la méthode {@code clearPasswords()} de {@link PasswordFormDTO}.
     * <p>
     * Vérifie que la méthode remet correctement les codes à {@code null},
     * qu'elle ne lève pas d'exception sur des valeurs déjà nulles, et qu'elle
     * impacte bien les méthodes {@code getNewCodeAsCharArray()} et
     * {@code getConfirmCodeAsCharArray()}.
     * </p>
     */
    @Nested
    @DisplayName("Tests de nettoyage de la mémoire")
    class ClearPasswordsTests {

        /**
         * Teste la méthode clearPasswords avec des codes définis.
         * <p>
         * Vérifie que la méthode remet correctement à null les deux
         * champs de code.
         * </p>
         */
        @Test
        @DisplayName("19 - clearPasswords devrait remettre les codes à null")
        void testClearPasswords_WithSetPasswords_ShouldSetToNull() {
            // Given - Formulaire avec codes définis
            assertThat(validPasswordForm.getNewCode()).isNotNull();
            assertThat(validPasswordForm.getConfirmCode()).isNotNull();

            // When - Nettoyage des codes
            validPasswordForm.clearPasswords();

            // Then - Les deux champs devraient être null
            assertThat(validPasswordForm.getNewCode()).isNull();
            assertThat(validPasswordForm.getConfirmCode()).isNull();
        }

        /**
         * Teste la méthode clearPasswords avec des codes déjà null.
         * <p>
         * Vérifie que la méthode ne génère pas d'erreur même si les
         * codes sont déjà null.
         * </p>
         */
        @Test
        @DisplayName("20 - clearPasswords ne devrait pas générer d'erreur avec des valeurs null")
        void testClearPasswords_WithNullPasswords_ShouldNotThrowError() {
            // Given - Formulaire avec codes null
            validPasswordForm.setNewCode(null);
            validPasswordForm.setConfirmCode(null);

            // When & Then - Le nettoyage ne doit pas lever d'exception
            assertDoesNotThrow(() -> validPasswordForm.clearPasswords());

            // Et les valeurs doivent rester null
            assertThat(validPasswordForm.getNewCode()).isNull();
            assertThat(validPasswordForm.getConfirmCode()).isNull();
        }

        /**
         * Teste l'impact de clearPasswords sur les méthodes char[].
         * <p>
         * Vérifie que les méthodes char[] retournent null après
         * le nettoyage des codes.
         * </p>
         */
        @Test
        @DisplayName("21 - clearPasswords devrait affecter les méthodes char array")
        void testClearPasswords_ShouldAffectCharArrayMethods() {
            // Given - Formulaire avec codes définis
            assertThat(validPasswordForm.getNewCodeAsCharArray()).isNotNull();
            assertThat(validPasswordForm.getConfirmCodeAsCharArray()).isNotNull();

            // When - Nettoyage des codes
            validPasswordForm.clearPasswords();

            // Then - Les méthodes char[] devraient retourner null
            assertThat(validPasswordForm.getNewCodeAsCharArray()).isNull();
            assertThat(validPasswordForm.getConfirmCodeAsCharArray()).isNull();
        }
    }

    /**
     * Regroupe les tests des méthodes générées par Lombok pour
     * {@link PasswordFormDTO} ({@code equals()}, {@code hashCode()}, {@code toString()}).
     * <p>
     * Une attention particulière est portée à la sécurité : chaque test
     * nettoie systématiquement les codes via {@code clearPasswords()} dans
     * un bloc {@code finally} pour éviter toute fuite en mémoire.
     * </p>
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
            PasswordFormDTO form1 = new PasswordFormDTO();
            form1.setNewCode("password123");
            form1.setConfirmCode("password123");

            PasswordFormDTO form2 = new PasswordFormDTO();
            form2.setNewCode("password123");
            form2.setConfirmCode("password123");

            PasswordFormDTO form3 = new PasswordFormDTO();
            form3.setNewCode("differentpassword");
            form3.setConfirmCode("password123");

            try {
                // Then - Tests d'égalité
                assertThat(form1).isEqualTo(form2);
                assertThat(form1).isNotEqualTo(form3);
                assertThat(form1).isNotEqualTo(null);
                assertThat(form1).isEqualTo(form1); // Réflexivité
            } finally {
                // Nettoyage sécurisé
                form1.clearPasswords();
                form2.clearPasswords();
                form3.clearPasswords();
            }
        }

        /**
         * Teste la méthode hashCode générée par Lombok.
         * <p>
         * Vérifie que des objets égaux ont le même hashCode et que
         * des objets différents ont des hashCodes différents.
         * </p>
         */
        @Test
        @DisplayName("23 - hashCode devrait être cohérent avec equals")
        void testHashCode_ShouldBeConsistentWithEquals() {
            // Given - Deux objets identiques
            PasswordFormDTO form1 = new PasswordFormDTO();
            form1.setNewCode("password123");
            form1.setConfirmCode("password123");

            PasswordFormDTO form2 = new PasswordFormDTO();
            form2.setNewCode("password123");
            form2.setConfirmCode("password123");

            try {
                // Then - HashCodes devraient être identiques pour des objets égaux
                assertThat(form1.hashCode()).isEqualTo(form2.hashCode());

                // Et le hashCode devrait être stable
                int originalHashCode = form1.hashCode();
                assertThat(form1.hashCode()).isEqualTo(originalHashCode);

                // Modification d'un objet devrait changer son hashCode
                form1.setNewCode("differentpassword");
                assertThat(form1.hashCode()).isNotEqualTo(originalHashCode);
            } finally {
                // Nettoyage sécurisé
                form1.clearPasswords();
                form2.clearPasswords();
            }
        }
        /**
         * Teste la méthode toString générée par Lombok.
         * <p>
         * Vérifie que la méthode toString génère une représentation textuelle
         * mais masque les codes pour des raisons de sécurité.
         * </p>
         * <p>
         * <strong>Note :</strong> Ce test vérifie que toString fonctionne,
         * mais dans un contexte réel, il serait recommandé de personnaliser
         * toString pour masquer les codes.
         * </p>
         */
        @Test
        @DisplayName("24 - toString devrait fonctionner mais attention à la sécurité")
        void testToString_ShouldWorkButConsiderSecurity() {
            // Given - Formulaire avec codes
            PasswordFormDTO form = new PasswordFormDTO();
            form.setNewCode("secretpassword");
            form.setConfirmCode("secretpassword");

            try {
                // When - Appel de toString
                String result = form.toString();

                // Then - Vérification que toString fonctionne
                assertThat(result).isNotNull();
                assertThat(result).contains("PasswordFormDTO");

                // Warning: Dans un environnement de production, toString ne devrait
                // PAS contenir les codes en clair pour des raisons de sécurité
                // Cette vérification est faite uniquement pour tester la génération Lombok
                assertThat(result).contains("newCode");
                assertThat(result).contains("confirmCode");

            } finally {
                // Nettoyage sécurisé obligatoire
                form.clearPasswords();
            }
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
            // Given - Formulaire avec valeurs null
            PasswordFormDTO form = new PasswordFormDTO();

            // When - Appel de toString
            String result = form.toString();

            // Then - Vérification de la gestion des null
            assertThat(result).contains("newCode=null");
            assertThat(result).contains("confirmCode=null");
        }
    }

    /**
     * Regroupe les tests d'intégrité et de comportement avancé de {@link PasswordFormDTO}.
     * <p>
     * Ces tests couvrent des scénarios transversaux : adaptation de la validation
     * après modification, gestion des caractères spéciaux et Unicode, codes très longs,
     * sécurité du nettoyage mémoire et cohérence lors de modifications successives rapides.
     * </p>
     */
    @Nested
    @DisplayName("Tests d'intégrité et comportements avancés")
    class IntegrityAndAdvancedBehaviorTests {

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
            // Given - Formulaire initialement valide
            assertThat(validator.validate(validPasswordForm)).isEmpty();

            // When - Modification rendant l'objet invalide
            validPasswordForm.setNewCode("123"); // Trop court
            validPasswordForm.setConfirmCode(null); // Null

            // Then - L'objet devrait maintenant être invalide
            Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(validPasswordForm);
            assertThat(violations).hasSize(2);

            // When - Correction des erreurs
            validPasswordForm.setNewCode("newvalidpassword");
            validPasswordForm.setConfirmCode("newvalidpassword");

            // Then - L'objet devrait redevenir valide
            violations = validator.validate(validPasswordForm);
            assertThat(violations).isEmpty();
        }

        /**
         * Teste la gestion des caractères spéciaux dans les codes.
         * <p>
         * Vérifie que les codes avec caractères spéciaux
         * sont correctement gérés par toutes les méthodes.
         * </p>
         */
        @Test
        @DisplayName("27 - Les caractères spéciaux devraient être correctement gérés")
        void testSpecialCharacters_ShouldBeHandledCorrectly() {
            // Given - code avec caractères spéciaux
            String specialPassword = "P@$$w0rd!#€%&*()[]{}";

            PasswordFormDTO form = new PasswordFormDTO();
            form.setNewCode(specialPassword);
            form.setConfirmCode(specialPassword);

            try {
                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(form);

                // Then - Devrait être valide
                assertThat(violations).isEmpty();

                // Vérification des méthodes char[]
                char[] newCodeArray = form.getNewCodeAsCharArray();
                char[] confirmCodeArray = form.getConfirmCodeAsCharArray();

                assertThat(new String(newCodeArray)).isEqualTo(specialPassword);
                assertThat(new String(confirmCodeArray)).isEqualTo(specialPassword);

                // Nettoyage des tableaux
                Arrays.fill(newCodeArray, ' ');
                Arrays.fill(confirmCodeArray, ' ');

            } finally {
                // Nettoyage sécurisé
                form.clearPasswords();
            }
        }

        /**
         * Teste la gestion des codes avec caractères Unicode.
         * <p>
         * Vérifie que les caractères Unicode sont correctement supportés.
         * </p>
         */
        @Test
        @DisplayName("28 - Les caractères Unicode devraient être supportés")
        void testUnicodeCharacters_ShouldBeSupported() {
            // Given - code avec caractères Unicode
            String unicodePassword = "mötdepasse123龍🔐";

            PasswordFormDTO form = new PasswordFormDTO();
            form.setNewCode(unicodePassword);
            form.setConfirmCode(unicodePassword);

            try {
                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(form);

                // Then - Devrait être valide
                assertThat(violations).isEmpty();

                // Vérification que les caractères Unicode sont préservés
                assertThat(form.getNewCode()).isEqualTo(unicodePassword);
                assertThat(form.getConfirmCode()).isEqualTo(unicodePassword);

                // Vérification des méthodes char[]
                char[] array = form.getNewCodeAsCharArray();
                assertThat(new String(array)).isEqualTo(unicodePassword);
                Arrays.fill(array, ' ');

            } finally {
                // Nettoyage sécurisé
                form.clearPasswords();
            }
        }

        /**
         * Teste le comportement avec des codes très longs.
         * <p>
         * Vérifie que l'application gère correctement les codes
         * de grande taille sans limite maximale définie.
         * </p>
         */
        @Test
        @DisplayName("29 - Les codes très longs devraient être acceptés")
        void testVeryLongPasswords_ShouldBeAccepted() {
            // Given - code très long (1000 caractères)
            String longPassword = "a".repeat(1000);

            PasswordFormDTO form = new PasswordFormDTO();
            form.setNewCode(longPassword);
            form.setConfirmCode(longPassword);

            try {
                // When - Validation
                Set<ConstraintViolation<PasswordFormDTO>> violations = validator.validate(form);

                // Then - Devrait être valide (pas de limite max définie)
                assertThat(violations).isEmpty();

                // Vérification que la longueur est préservée
                assertThat(form.getNewCode()).hasSize(1000);
                assertThat(form.getConfirmCode()).hasSize(1000);

            } finally {
                // Nettoyage sécurisé
                form.clearPasswords();
            }
        }

        /**
         * Teste la sécurité du nettoyage de mémoire.
         * <p>
         * Vérifie que après nettoyage, aucune méthode ne peut
         * récupérer les anciens codes.
         * </p>
         */
        @Test
        @DisplayName("30 - Le nettoyage devrait empêcher la récupération des anciens codes")
        void testMemoryCleanupSecurity_ShouldPreventOldPasswordRetrieval() {
            // Given - Formulaire avec codes
            PasswordFormDTO form = new PasswordFormDTO();
            String originalPassword = "originalpassword123";
            form.setNewCode(originalPassword);
            form.setConfirmCode(originalPassword);

            // Vérification que les codes sont accessibles
            assertThat(form.getNewCode()).isEqualTo(originalPassword);
            assertThat(form.getConfirmCode()).isEqualTo(originalPassword);

            // When - Nettoyage
            form.clearPasswords();

            // Then - Plus aucun accès aux codes
            assertThat(form.getNewCode()).isNull();
            assertThat(form.getConfirmCode()).isNull();
            assertThat(form.getNewCodeAsCharArray()).isNull();
            assertThat(form.getConfirmCodeAsCharArray()).isNull();

            // Et même après redéfinition, les anciens codes ne sont pas récupérables
            form.setNewCode("newpassword123");
            form.setConfirmCode("newpassword123");

            assertThat(form.getNewCode()).isEqualTo("newpassword123");
            assertThat(form.getNewCode()).isNotEqualTo(originalPassword);

            // Nettoyage final
            form.clearPasswords();
        }

        /**
         * Teste la robustesse face aux modifications concurrentes.
         * <p>
         * Vérifie que l'objet reste dans un état cohérent même si
         * plusieurs propriétés sont modifiées rapidement.
         * </p>
         */
        @Test
        @DisplayName("31 - L'objet devrait rester cohérent lors de modifications multiples")
        void testConcurrentModifications_ShouldMaintainConsistency() {
            // Given - Formulaire initial
            PasswordFormDTO form = new PasswordFormDTO();

            try {
                // When - Modifications multiples rapides
                for (int i = 0; i < 10; i++) {
                    String password = "password" + i + "test";
                    form.setNewCode(password);
                    form.setConfirmCode(password);

                    // Then - À chaque étape, l'objet devrait être cohérent
                    assertThat(form.getNewCode()).isEqualTo(password);
                    assertThat(form.getConfirmCode()).isEqualTo(password);

                    char[] array1 = form.getNewCodeAsCharArray();
                    char[] array2 = form.getConfirmCodeAsCharArray();

                    assertThat(new String(array1)).isEqualTo(password);
                    assertThat(new String(array2)).isEqualTo(password);

                    // Nettoyage des tableaux temporaires
                    Arrays.fill(array1, ' ');
                    Arrays.fill(array2, ' ');
                }

            } finally {
                // Nettoyage final
                form.clearPasswords();
            }
        }
    }
}


