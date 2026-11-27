package fr.bpce.digital.outilfeedback.unit.dto;

import fr.bpce.digital.outilfeedback.dto.UpdatePasswordRequestDTO;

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
 * Classe de tests unitaires pour la classe {@link UpdatePasswordRequestDTO}.
 * <p>
 * Cette classe teste tous les aspects de {@link UpdatePasswordRequestDTO} incluant :
 * - La validation Bean Validation sur les champs {@code oldCode} et {@code newCode}
 * - Le comportement avec des valeurs vides, composées d'espaces ou nulles
 * - La détection simultanée de plusieurs violations de contraintes
 * - Le constructeur sans argument et les setters associés
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert) et est
 * accompagnée d'un {@link DisplayName} décrivant le scénario testé.
 * </p>
 *
 * @see UpdatePasswordRequestDTO
 * @see jakarta.validation.Validator
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
class UpdatePasswordRequestDTOTest {

    /**
     * Instance de {@link Validator} utilisée pour exécuter les règles de Bean Validation
     * sur les objets {@link UpdatePasswordRequestDTO} dans l'ensemble de cette classe de tests.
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
     * Teste qu'un {@link UpdatePasswordRequestDTO} avec des valeurs valides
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
        UpdatePasswordRequestDTO dto = new UpdatePasswordRequestDTO();
        dto.setOldCode("OldPassword123!");
        dto.setNewCode("NewPassword456!");

        // When
        Set<ConstraintViolation<UpdatePasswordRequestDTO>> violations = validator.validate(dto);

        // Then
        assertTrue(violations.isEmpty());
    }

    /**
     * Teste qu'une violation est générée lorsque le champ {@code oldCode} est vide.
     * <p>
     * Vérifie que la contrainte appliquée sur {@code oldCode} détecte une chaîne
     * vide et produit exactement une violation, sans affecter le champ {@code newCode}
     * qui reste valide.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si l'ancien code est vide")
    void shouldFailWhenOldPasswordIsEmpty() {
        // Given
        UpdatePasswordRequestDTO dto = new UpdatePasswordRequestDTO();
        dto.setOldCode("");
        dto.setNewCode("NewPassword456!");

        // When
        Set<ConstraintViolation<UpdatePasswordRequestDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
        assertEquals(1, violations.size());
    }

    /**
     * Teste qu'une violation est générée lorsque le champ {@code newCode} est composé
     * uniquement d'espaces.
     * <p>
     * Vérifie que la contrainte appliquée sur {@code newCode} considère une chaîne
     * composée exclusivement d'espaces comme invalide (comportement de {@code @NotBlank}),
     * sans affecter le champ {@code oldCode} qui reste valide.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si le nouveau code est vide")
    void shouldFailWhenNewPasswordIsEmpty() {
        // Given
        UpdatePasswordRequestDTO dto = new UpdatePasswordRequestDTO();
        dto.setOldCode("OldPassword123!");
        dto.setNewCode("   ");

        // When
        Set<ConstraintViolation<UpdatePasswordRequestDTO>> violations = validator.validate(dto);

        // Then
        assertFalse(violations.isEmpty());
    }

    /**
     * Teste que deux violations sont générées lorsque {@code oldCode} et {@code newCode}
     * sont tous les deux {@code null} (valeurs par défaut après construction sans argument).
     * <p>
     * Vérifie que le validateur détecte simultanément les deux violations de contrainte,
     * une par champ obligatoire non renseigné.
     * </p>
     */
    @Test
    @DisplayName("Devrait échouer si les deux codes sont null")
    void shouldFailWhenBothPasswordsAreNull() {
        // Given
        UpdatePasswordRequestDTO dto = new UpdatePasswordRequestDTO();

        // When
        Set<ConstraintViolation<UpdatePasswordRequestDTO>> violations = validator.validate(dto);

        // Then
        assertEquals(2, violations.size());
    }
}

