package fr.bpce.digital.outilfeedback.unit.dto;

import fr.bpce.digital.outilfeedback.dto.ChangePasswordFormDTO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires pour la classe {@link ChangePasswordFormDTO}.
 * <p>
 * Cette classe vérifie le comportement complet du DTO de changement de mot de passe,
 * couvrant la validation des contraintes Bean Validation, la gestion sécurisée des
 * codes en mémoire, les conversions {@code String}/{@code char[]}, ainsi que les
 * cas limites liés aux longueurs et aux valeurs nulles ou vides.
 * </p>
 * <p>
 * <strong>Domaines fonctionnels testés :</strong>
 * </p>
 * <ul>
 *   <li><strong>Validation :</strong> Contraintes {@code @NotBlank} et {@code @Size}
 *       sur {@code newCode} et {@code confirmCode}</li>
 *   <li><strong>Accesseurs :</strong> Stockage et récupération des codes via getters/setters</li>
 *   <li><strong>Conversion sécurisée :</strong> Méthodes {@code getNewCodeAsCharArray()}
 *       et {@code getConfirmCodeAsCharArray()} retournant des copies indépendantes</li>
 *   <li><strong>Nettoyage mémoire :</strong> Méthode {@code clearCodes()} pour effacer
 *       les données sensibles de la mémoire</li>
 *   <li><strong>Cas limites :</strong> Longueurs minimale et maximale exactes, valeurs
 *       {@code null}, chaînes vides et chaînes composées uniquement d'espaces</li>
 * </ul>
 * <p>
 * <strong>Stratégie de sécurité :</strong> La méthode {@code clearCodes()} est
 * systématiquement appelée dans {@code @AfterEach} pour garantir qu'aucune donnée
 * sensible ne persiste en mémoire entre les tests.
 * </p>
 * <p>
 * <strong>Outils utilisés :</strong>
 * </p>
 * <ul>
 *   <li><strong>JUnit 5 :</strong> Cycle de vie des tests et assertions</li>
 *   <li><strong>Bean Validation :</strong> Validation des contraintes via
 *       {@link jakarta.validation.Validator}</li>
 * </ul>
 *
 * @see ChangePasswordFormDTO
 * @since 1.0
 */
class ChangePasswordFormDTOTest {

    /**
     * Validateur Bean Validation utilisé pour vérifier les contraintes déclarées
     * sur {@link ChangePasswordFormDTO}.
     * <p>
     * Initialisé via la factory par défaut avant chaque test.
     * </p>
     */
    private Validator validator;

    /**
     * Instance du DTO testé, réinitialisée avant chaque test.
     * <p>
     * Nettoyée via {@code clearCodes()} après chaque test pour éviter
     * toute persistance de données sensibles en mémoire.
     * </p>
     */
    private ChangePasswordFormDTO dto;

    /**
     * Initialise les ressources communes avant chaque test.
     * <p>
     * Configure le {@link Validator} Bean Validation via la factory par défaut
     * et instancie un nouveau {@link ChangePasswordFormDTO} vierge.
     * </p>
     */
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        dto = new ChangePasswordFormDTO();
    }

    /**
     * Nettoie les données sensibles après chaque test.
     * <p>
     * Appelle {@code clearCodes()} sur le DTO si celui-ci est non nul,
     * garantissant qu'aucun code ne persiste en mémoire entre les tests.
     * </p>
     */
    @AfterEach
    void tearDown() {
        if (dto != null) {
            dto.clearCodes();
        }
    }

    /**
     * Vérifie qu'un code respectant toutes les contraintes ne génère aucune violation.
     * <p>
     * Un code valide doit être non nul, non vide et contenir entre 8 et 100 caractères.
     * </p>
     */
    @Test
    @DisplayName("Devrait valider un code valide")
    void shouldValidateValidPassword() {
        // Given
        String validPassword = "Password123!";
        dto.setNewCode(validPassword);
        dto.setConfirmCode(validPassword);

        // When
        Set<ConstraintViolation<ChangePasswordFormDTO>> violations = validator.validate(dto);

        // Then
        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie qu'un code inférieur à 8 caractères génère des violations sur les deux champs.
     * <p>
     * La contrainte {@code @Size(min = 8)} doit produire une violation pour
     * {@code newCode} et une pour {@code confirmCode}, avec le message attendu.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si le code est trop court")
    void shouldFailWhenPasswordTooShort() {
        // Given
        String shortPassword = "Pass1!";
        dto.setNewCode(shortPassword);
        dto.setConfirmCode(shortPassword);

        // When
        Set<ConstraintViolation<ChangePasswordFormDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
        assertEquals(2, violations.size());

        // Vérifier les messages d'erreur
        violations.forEach(violation ->
                                   assertEquals("Le code doit contenir au moins 8 caractères.",
                                                violation.getMessage())
        );
    }

    /**
     * Vérifie qu'un code {@code null} génère des violations sur les deux champs.
     * <p>
     * La contrainte {@code @NotBlank} doit produire une violation pour
     * {@code newCode} et une pour {@code confirmCode}, avec un message
     * contenant {@code "est requis"} ou {@code "est requise"}.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si le code est null")
    void shouldFailWhenPasswordIsNull() {
        // Given
        dto.setNewCode(null);
        dto.setConfirmCode(null);

        // When
        Set<ConstraintViolation<ChangePasswordFormDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
        assertEquals(2, violations.size());

        // Vérifier les messages d'erreur
        violations.forEach(violation ->
                                   assertTrue(violation.getMessage().contains("est requis") ||
                                              violation.getMessage().contains("est requise"))
        );
    }

    /**
     * Vérifie qu'une chaîne vide génère 4 violations au total (2 par champ).
     * <p>
     * Une chaîne vide ({@code ""}) déclenche simultanément {@code @NotBlank}
     * et {@code @Size(min = 8)} sur chacun des deux champs, soit 4 violations
     * au total. Les champs {@code newCode} et {@code confirmCode} doivent
     * tous deux apparaître parmi les chemins de propriété violés.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si le code est vide")
    void shouldFailWhenPasswordIsEmpty() {
        // Given
        dto.setNewCode("");
        dto.setConfirmCode("");

        // When
        Set<ConstraintViolation<ChangePasswordFormDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
        assertEquals(4, violations.size()); // 2 violations par champ : @NotBlank + @Size

        // Vérifier que les violations concernent bien les bons champs
        Set<String> violatedFields = violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertTrue(violatedFields.contains("newCode"));
        assertTrue(violatedFields.contains("confirmCode"));
    }

    /**
     * Vérifie qu'une chaîne composée uniquement d'espaces génère 4 violations au total.
     * <p>
     * Une chaîne blanche ({@code "   "}) est traitée comme vide par {@code @NotBlank}
     * et comme trop courte par {@code @Size(min = 8)}, produisant 2 violations
     * par champ, soit 4 au total. Les champs {@code newCode} et {@code confirmCode}
     * doivent tous deux apparaître parmi les chemins de propriété violés.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si le code ne contient que des espaces")
    void shouldFailWhenPasswordIsBlank() {
        // Given
        dto.setNewCode("   ");
        dto.setConfirmCode("   ");

        // When
        Set<ConstraintViolation<ChangePasswordFormDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
        assertEquals(4, violations.size()); // 2 violations par champ : @NotBlank + @Size

        // Vérifier que les violations concernent bien les bons champs
        Set<String> violatedFields = violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertTrue(violatedFields.contains("newCode"));
        assertTrue(violatedFields.contains("confirmCode"));
    }

    /**
     * Vérifie qu'un code dépassant 100 caractères génère des violations sur les deux champs.
     * <p>
     * La contrainte {@code @Size(max = 100)} doit produire une violation pour
     * {@code newCode} et une pour {@code confirmCode} lorsque la longueur
     * dépasse la limite autorisée.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si le code est trop long")
    void shouldFailWhenPasswordTooLong() {
        // Given
        String longPassword = "a".repeat(101); // 101 caractères
        dto.setNewCode(longPassword);
        dto.setConfirmCode(longPassword);

        // When
        Set<ConstraintViolation<ChangePasswordFormDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
        assertEquals(2, violations.size());
    }

    /**
     * Vérifie que les setters et getters stockent et restituent correctement les codes.
     * <p>
     * Valide que {@code setNewCode} / {@code getNewCode} et
     * {@code setConfirmCode} / {@code getConfirmCode} fonctionnent
     * de manière cohérente et indépendante l'un de l'autre.
     * </p>
     */
    @Test
    @DisplayName("Devrait stocker et récupérer les mots de passe correctement")
    void shouldStoreAndRetrievePasswords() {
        // Given
        String newPassword = "NewPassword123!";
        String confirmPassword = "ConfirmPassword123!";

        // When
        dto.setNewCode(newPassword);
        dto.setConfirmCode(confirmPassword);

        // Then
        assertEquals(newPassword, dto.getNewCode());
        assertEquals(confirmPassword, dto.getConfirmCode());
    }

    /**
     * Vérifie que {@code getNewCodeAsCharArray()} retourne un tableau de caractères
     * correspondant au code défini via {@code setNewCode()}.
     * <p>
     * Le tableau retourné doit être non nul et contenir les mêmes caractères
     * que la représentation {@code char[]} de la chaîne d'origine.
     * </p>
     */
    @Test
    @DisplayName("Devrait retourner char[] via getNewCodeAsCharArray()")
    void shouldReturnCharArrayForNewPassword() {
        // Given
        String password = "Password123!";
        dto.setNewCode(password);

        // When
        char[] charArray = dto.getNewCodeAsCharArray();

        // Then
        assertNotNull(charArray);
        assertArrayEquals(password.toCharArray(), charArray);
    }

    /**
     * Vérifie que {@code getConfirmCodeAsCharArray()} retourne un tableau de caractères
     * correspondant au code défini via {@code setConfirmCode()}.
     * <p>
     * Le tableau retourné doit être non nul et contenir les mêmes caractères
     * que la représentation {@code char[]} de la chaîne d'origine.
     * </p>
     */
    @Test
    @DisplayName("Devrait retourner char[] via getConfirmCodeAsCharArray()")
    void shouldReturnCharArrayForConfirmPassword() {
        // Given
        String password = "Password123!";
        dto.setConfirmCode(password);

        // When
        char[] charArray = dto.getConfirmCodeAsCharArray();

        // Then
        assertNotNull(charArray);
        assertArrayEquals(password.toCharArray(), charArray);
    }

    /**
     * Vérifie que les méthodes de conversion en {@code char[]} retournent {@code null}
     * lorsque le code source est {@code null}.
     * <p>
     * {@code getNewCodeAsCharArray()} et {@code getConfirmCodeAsCharArray()} doivent
     * propager le {@code null} sans lever d'exception.
     * </p>
     */
    @Test
    @DisplayName("Devrait retourner null pour char[] si le code String est null")
    void shouldReturnNullCharArrayWhenStringIsNull() {
        // Given
        dto.setNewCode(null);
        dto.setConfirmCode(null);

        // When
        char[] newCodeArray = dto.getNewCodeAsCharArray();
        char[] confirmCodeArray = dto.getConfirmCodeAsCharArray();

        // Then
        assertNull(newCodeArray);
        assertNull(confirmCodeArray);
    }

    /**
     * Vérifie que {@code clearCodes()} efface les codes de la mémoire en les mettant à {@code null}.
     * <p>
     * Après l'appel à {@code clearCodes()}, les getters {@code getNewCode()},
     * {@code getConfirmCode()}, {@code getNewCodeAsCharArray()} et
     * {@code getConfirmCodeAsCharArray()} doivent tous retourner {@code null},
     * garantissant qu'aucune donnée sensible ne subsiste en mémoire.
     * </p>
     */
    @Test
    @DisplayName("Devrait nettoyer les mots de passe de la mémoire (mise à null)")
    void shouldClearPasswordsFromMemory() {
        // Given
        String newPassword = "Password123!";
        String confirmPassword = "Password123!";
        dto.setNewCode(newPassword);
        dto.setConfirmCode(confirmPassword);

        // Vérifier que les mots de passe sont bien stockés
        assertNotNull(dto.getNewCode());
        assertNotNull(dto.getConfirmCode());

        // When
        dto.clearCodes();

        // Then
        assertNull(dto.getNewCode());
        assertNull(dto.getConfirmCode());
        assertNull(dto.getNewCodeAsCharArray());
        assertNull(dto.getConfirmCodeAsCharArray());
    }

    /**
     * Vérifie que {@code clearCodes()} ne lève pas d'exception lorsque les codes
     * sont déjà {@code null}.
     * <p>
     * La méthode doit gérer gracieusement le cas où {@code newCode} et
     * {@code confirmCode} sont {@code null} avant l'appel, et laisser
     * les champs à {@code null} après exécution.
     * </p>
     */
    @Test
    @DisplayName("Devrait gérer null lors du nettoyage")
    void shouldHandleNullWhenClearing() {
        // Given
        dto.setNewCode(null);
        dto.setConfirmCode(null);

        // When/Then - Ne devrait pas lever d'exception
        assertDoesNotThrow(() -> dto.clearCodes());

        // Vérifier que les valeurs restent null
        assertNull(dto.getNewCode());
        assertNull(dto.getConfirmCode());
    }

    /**
     * Vérifie qu'un code de exactement 8 caractères (longueur minimale) est valide.
     * <p>
     * Teste la borne inférieure de la contrainte {@code @Size(min = 8)} :
     * un code de 8 caractères ne doit générer aucune violation.
     * </p>
     */
    @Test
    @DisplayName("Devrait supporter la longueur minimale exacte (8 caractères)")
    void shouldSupportMinimumLengthExactly() {
        // Given
        String minPassword = "Pass123!"; // Exactement 8 caractères
        dto.setNewCode(minPassword);
        dto.setConfirmCode(minPassword);

        // When
        Set<ConstraintViolation<ChangePasswordFormDTO>> violations = validator.validate(dto);

        // Then
        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie qu'un code de exactement 100 caractères (longueur maximale) est valide.
     * <p>
     * Teste la borne supérieure de la contrainte {@code @Size(max = 100)} :
     * un code de 100 caractères ne doit générer aucune violation.
     * </p>
     */
    @Test
    @DisplayName("Devrait supporter la longueur maximale exacte (100 caractères)")
    void shouldSupportMaximumLengthExactly() {
        // Given
        String maxPassword = "a".repeat(100); // Exactement 100 caractères
        dto.setNewCode(maxPassword);
        dto.setConfirmCode(maxPassword);

        // When
        Set<ConstraintViolation<ChangePasswordFormDTO>> violations = validator.validate(dto);

        // Then
        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie que chaque appel à {@code getNewCodeAsCharArray()} retourne une copie
     * indépendante du tableau de caractères.
     * <p>
     * Deux appels successifs doivent retourner des références distinctes ({@code assertNotSame})
     * avec un contenu identique ({@code assertArrayEquals}). La modification d'une copie
     * ne doit pas affecter l'autre, garantissant l'isolation des données sensibles.
     * </p>
     */
    @Test
    @DisplayName("Les char[] retournés doivent être des copies indépendantes")
    void shouldReturnIndependentCharArrayCopies() {
        // Given
        String password = "Password123!";
        dto.setNewCode(password);

        // When
        char[] firstCall = dto.getNewCodeAsCharArray();
        char[] secondCall = dto.getNewCodeAsCharArray();

        // Then
        assertNotSame(firstCall, secondCall); // Références différentes
        assertArrayEquals(firstCall, secondCall); // Contenu identique

        // Modifier une copie ne doit pas affecter l'autre
        firstCall[0] = 'X';
        assertNotEquals(firstCall[0], secondCall[0]);
    }
}
