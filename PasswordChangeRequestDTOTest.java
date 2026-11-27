package fr.bpce.digital.outilfeedback.unit.dto;

import fr.bpce.digital.outilfeedback.dto.PasswordChangeRequestDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de tests unitaires pour la classe {@link PasswordChangeRequestDTO}.
 * <p>
 * Cette classe teste tous les aspects de {@link PasswordChangeRequestDTO} incluant :
 * - La validation Bean Validation sur les champs {@code oldCode} et {@code newCode}
 * - Le comportement avec des valeurs vides, nulles ou valides
 * - Le constructeur sans argument généré par Lombok ({@code @NoArgsConstructor})
 *   ainsi que les getters et setters associés
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert) et est
 * accompagnée d'un {@link DisplayName} décrivant le scénario testé.
 * </p>
 *
 * @see PasswordChangeRequestDTO
 * @see jakarta.validation.Validator
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
class PasswordChangeRequestDTOTest {

    /**
     * Instance de {@link Validator} utilisée pour exécuter les règles de Bean Validation
     * sur les objets {@link PasswordChangeRequestDTO} dans l'ensemble de cette classe de tests.
     */
    private Validator validator;

    /**
     * Initialise le {@link Validator} Bean Validation avant chaque test
     * afin de garantir l'isolation entre les scénarios.
     */
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    /**
     * Teste qu'un {@link PasswordChangeRequestDTO} avec des valeurs valides
     * ne génère aucune violation de contrainte.
     * <p>
     * Vérifie que les champs {@code oldCode} et {@code newCode} renseignés
     * avec des valeurs non vides et non nulles passent la validation sans erreur.
     * </p>
     */
    @Test
    @DisplayName("Devrait valider un DTO valide")
    void shouldValidateValidDTO() {
        // Given
        PasswordChangeRequestDTO dto = new PasswordChangeRequestDTO("OldPass123!", "NewPass456!");

        // When
        Set<ConstraintViolation<PasswordChangeRequestDTO>> violations = validator.validate(dto);

        // Then
        assertTrue(violations.isEmpty());
    }

    /**
     * Teste qu'une violation est générée lorsque le champ {@code oldCode} est vide.
     * <p>
     * Vérifie que la contrainte {@code @NotBlank} (ou équivalente) appliquée sur
     * {@code oldCode} détecte une chaîne vide et produit un message contenant
     * {@code "ancien code"}.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si l'ancien code est vide")
    void shouldFailWhenOldPasswordIsBlank() {
        // Given
        PasswordChangeRequestDTO dto = new PasswordChangeRequestDTO("", "NewPass456!");

        // When
        Set<ConstraintViolation<PasswordChangeRequestDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                           .anyMatch(v -> v.getMessage().contains("ancien code")));
    }

    /**
     * Teste qu'une violation est générée lorsque le champ {@code newCode} est vide.
     * <p>
     * Vérifie que la contrainte {@code @NotBlank} (ou équivalente) appliquée sur
     * {@code newCode} détecte une chaîne vide et produit un message contenant
     * {@code "nouveau code"}.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si le nouveau code est vide")
    void shouldFailWhenNewPasswordIsBlank() {
        // Given
        PasswordChangeRequestDTO dto = new PasswordChangeRequestDTO("OldPass123!", "");

        // When
        Set<ConstraintViolation<PasswordChangeRequestDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                           .anyMatch(v -> v.getMessage().contains("nouveau code")));
    }

    /**
     * Teste que deux violations sont générées lorsque {@code oldCode} et {@code newCode}
     * sont tous les deux {@code null}.
     * <p>
     * Vérifie que le validateur détecte simultanément les deux violations de contrainte,
     * une par champ obligatoire non renseigné.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si les deux mots de passe sont null")
    void shouldFailWhenBothPasswordsAreNull() {
        // Given
        PasswordChangeRequestDTO dto = new PasswordChangeRequestDTO(null, null);

        // When
        Set<ConstraintViolation<PasswordChangeRequestDTO>> violations = validator.validate(dto);

        // Then
        assertEquals(2, violations.size());
    }

    /**
     * Teste le constructeur sans argument généré par Lombok ({@code @NoArgsConstructor})
     * ainsi que les getters et setters de {@code oldCode} et {@code newCode}.
     * <p>
     * Vérifie que l'instance créée sans argument peut être complétée via les setters
     * et que les valeurs assignées sont correctement restituées par les getters.
     * </p>
     */
    @Test
    @DisplayName("Devrait fonctionner avec le constructeur sans argument")
    void shouldWorkWithNoArgsConstructor() {
        // Given
        PasswordChangeRequestDTO dto = new PasswordChangeRequestDTO();

        // When
        dto.setOldCode("OldPass123!");
        dto.setNewCode("NewPass456!");

        // Then
        assertEquals("OldPass123!", dto.getOldCode());
        assertEquals("NewPass456!", dto.getNewCode());
    }
}

