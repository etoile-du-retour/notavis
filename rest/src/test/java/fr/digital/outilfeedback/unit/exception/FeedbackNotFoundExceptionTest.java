package fr.bpce.digital.outilfeedback.unit.exception;

import fr.bpce.digital.outilfeedback.exception.FeedbackNotFoundException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Classe de tests unitaires pour la classe {@link FeedbackNotFoundException}.
 * <p>
 * Cette classe teste tous les constructeurs de {@link FeedbackNotFoundException} incluant :
 * - Le constructeur sans argument : vérifie que l'instance est créée avec un message {@code null}
 * - Le constructeur avec message : vérifie que le message est correctement assigné
 * - Le constructeur avec cause : vérifie que la cause est correctement assignée
 * - Le constructeur avec message et cause : vérifie que les deux sont correctement assignés
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert).
 * </p>
 *
 * @see FeedbackNotFoundException
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
class FeedbackNotFoundExceptionTest {

    /**
     * Teste le constructeur sans argument de {@link FeedbackNotFoundException}.
     * <p>
     * Vérifie que l'instance est correctement créée et que {@code getMessage()}
     * retourne {@code null}, aucun message n'étant fourni à la construction.
     * </p>
     */
    @Test
    void testDefaultConstructor() {
        // Act
        FeedbackNotFoundException exception = new FeedbackNotFoundException();

        // Assert
        assertNotNull(exception);
        assertNull(exception.getMessage());
    }

    /**
     * Teste le constructeur avec message de {@link FeedbackNotFoundException}.
     * <p>
     * Vérifie que l'instance est correctement créée et que {@code getMessage()}
     * retourne exactement le message passé en paramètre.
     * </p>
     */
    @Test
    void testMessageConstructor() {
        // Arrange
        String message = "Feedback not found";

        // Act
        FeedbackNotFoundException exception = new FeedbackNotFoundException(message);

        // Assert
        assertNotNull(exception);
        assertEquals(message, exception.getMessage());
    }

    /**
     * Teste le constructeur avec cause de {@link FeedbackNotFoundException}.
     * <p>
     * Vérifie que l'instance est correctement créée et que {@code getCause()}
     * retourne exactement le {@link Throwable} passé en paramètre.
     * </p>
     */
    @Test
    void testCauseConstructor() {
        // Arrange
        Throwable cause = new Throwable("Some cause");

        // Act
        FeedbackNotFoundException exception = new FeedbackNotFoundException(cause);

        // Assert
        assertNotNull(exception);
        assertEquals(cause, exception.getCause());
    }

    /**
     * Teste le constructeur avec message et cause de {@link FeedbackNotFoundException}.
     * <p>
     * Vérifie que l'instance est correctement créée, que {@code getMessage()} retourne
     * exactement le message passé en paramètre et que {@code getCause()} retourne
     * exactement le {@link Throwable} passé en paramètre.
     * </p>
     */
    @Test
    void testMessageAndCauseConstructor() {
        // Arrange
        String message = "Feedback not found";
        Throwable cause = new Throwable("Some cause");

        // Act
        FeedbackNotFoundException exception = new FeedbackNotFoundException(message, cause);

        // Assert
        assertNotNull(exception);
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }
}
