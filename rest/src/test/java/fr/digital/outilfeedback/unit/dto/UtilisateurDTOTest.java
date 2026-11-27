package fr.bpce.digital.outilfeedback.unit.dto;

import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de tests unitaires pour la classe {@link UtilisateurDTO}.
 * <p>
 * Cette classe teste tous les aspects de {@link UtilisateurDTO} incluant :
 * - Le constructeur sans argument généré par Lombok ({@code @NoArgsConstructor})
 *   et les valeurs par défaut de chaque champ
 * - Le constructeur avec tous les arguments généré par Lombok ({@code @AllArgsConstructor})
 *   et l'autoboxing Java entre {@code int} et {@link Integer}
 * - Les valeurs par défaut des champs booléens ({@code admin} et {@code mustChangeCode})
 *   et des champs référence ({@code idUtilisateur}, {@code username}, {@code code})
 * </p>
 * <p>
 * <strong>Note :</strong> Le champ {@code idUtilisateur} est de type {@link Integer}
 * (objet) et non {@code int} (primitif) ; sa valeur par défaut après construction
 * sans argument est donc {@code null} et non {@code 0}.
 * </p>
 * <p>
 * Chaque méthode de test est accompagnée d'un {@link DisplayName} décrivant
 * le scénario testé.
 * </p>
 *
 * @see UtilisateurDTO
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
@DisplayName("Tests pour UtilisateurDTO")
class UtilisateurDTOTest {

    /**
     * Regroupe les tests liés aux constructeurs de {@link UtilisateurDTO}.
     * <p>
     * Couvre le constructeur sans argument ({@code @NoArgsConstructor}) et le constructeur
     * avec tous les arguments ({@code @AllArgsConstructor}), en vérifiant notamment
     * l'autoboxing Java entre {@code int} et {@link Integer} pour {@code idUtilisateur}.
     * </p>
     */
    @Nested
    @DisplayName("Tests des constructeurs")
    class ConstructorTests {

        /**
         * Teste le constructeur sans argument généré par Lombok ({@code @NoArgsConstructor}).
         * <p>
         * Vérifie que :
         * <ul>
         *   <li>{@code idUtilisateur} est {@code null} (type {@link Integer}, pas de valeur par défaut).</li>
         *   <li>{@code username} et {@code code} sont {@code null}.</li>
         *   <li>{@code admin} vaut {@code false} (valeur par défaut d'un booléen).</li>
         *   <li>{@code mustChangeCode} vaut {@code true} (valeur par défaut définie dans la classe).</li>
         * </ul>
         * </p>
         */
        @Test
        @DisplayName("Constructeur sans arguments")
        void testNoArgsConstructor() {
            // Act
            UtilisateurDTO dto = new UtilisateurDTO();

            // Assert - idUtilisateur est un Integer : sa valeur par défaut est null (et non 0).
            assertNull(dto.getIdUtilisateur());
            assertNull(dto.getUsername());
            assertNull(dto.getCode());
            assertFalse(dto.isAdmin());
            assertTrue(dto.isMustChangeCode());
        }

        /**
         * Teste le constructeur avec tous les arguments généré par Lombok ({@code @AllArgsConstructor}).
         * <p>
         * Vérifie que chaque champ est correctement initialisé avec la valeur passée en paramètre.
         * L'autoboxing Java convertit automatiquement le littéral {@code int} {@code 1}
         * en {@link Integer} pour {@code idUtilisateur}, et l'unboxing est appliqué
         * lors de la comparaison dans {@code assertEquals}.
         * </p>
         */
        @Test
        @DisplayName("Constructeur avec tous les arguments")
        void testAllArgsConstructor() {
            // Act - autoboxing de 1 (int) vers Integer pour idUtilisateur.
            UtilisateurDTO dto = new UtilisateurDTO(1, "testuser", "code123", true, false);

            // Assert - unboxing de Integer vers int lors de la comparaison avec assertEquals.
            assertEquals(1, dto.getIdUtilisateur());
            assertEquals("testuser", dto.getUsername());
            assertEquals("code123", dto.getCode());
            assertTrue(dto.isAdmin());
            assertFalse(dto.isMustChangeCode());
        }
    }

    /**
     * Regroupe les tests vérifiant les valeurs par défaut de chaque champ
     * de {@link UtilisateurDTO} après construction sans argument.
     * <p>
     * Ces tests complètent {@link ConstructorTests#testNoArgsConstructor()} en isolant
     * chaque valeur par défaut dans un scénario dédié pour une meilleure lisibilité
     * des échecs éventuels.
     * </p>
     */
    @Nested
    @DisplayName("Tests des valeurs par défaut")
    class DefaultValuesTests {

        /**
         * Teste que {@code mustChangeCode} vaut {@code true} par défaut
         * après construction sans argument.
         * <p>
         * Cette valeur par défaut force le changement de code à la première connexion
         * pour tout nouvel utilisateur créé sans paramètres.
         * </p>
         */
        @Test
        @DisplayName("Valeur par défaut de mustChangePassword")
        void testMustChangePasswordDefaultValue() {
            // Act
            UtilisateurDTO dto = new UtilisateurDTO();

            // Assert
            assertTrue(dto.isMustChangeCode());
        }

        /**
         * Teste que {@code admin} vaut {@code false} par défaut
         * après construction sans argument.
         * <p>
         * Garantit qu'un utilisateur créé sans paramètres n'a pas les droits
         * administrateur par défaut.
         * </p>
         */
        @Test
        @DisplayName("Valeur par défaut de admin")
        void testAdminDefaultValue() {
            // Act
            UtilisateurDTO dto = new UtilisateurDTO();

            // Assert
            assertFalse(dto.isAdmin());
        }

        /**
         * Teste que les champs de type référence ({@code idUtilisateur}, {@code username}
         * et {@code code}) sont {@code null} par défaut après construction sans argument.
         * <p>
         * {@code idUtilisateur} est de type {@link Integer} (objet) et non {@code int}
         * (primitif) : sa valeur par défaut est donc {@code null} et non {@code 0}.
         * </p>
         */
        @Test
        @DisplayName("Valeurs par défaut des champs null")
        void testNullFieldsDefaultValues() {
            // Act
            UtilisateurDTO dto = new UtilisateurDTO();

            // Assert - idUtilisateur est un Integer : sa valeur par défaut est null (et non 0).
            assertNull(dto.getIdUtilisateur());
            assertNull(dto.getUsername());
            assertNull(dto.getCode());
        }
    }
}
