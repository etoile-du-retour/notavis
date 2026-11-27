package fr.bpce.digital.outilfeedback.unit.exception;

import fr.bpce.digital.outilfeedback.exception.FeedbackRetrievalException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Classe de tests unitaires pour la classe {@link FeedbackRetrievalException}.
 * <p>
 * Cette classe teste le constructeur de {@link FeedbackRetrievalException}
 * acceptant un message et une cause, en vérifiant :
 * - La transmission correcte du message et de la cause au constructeur parent
 * - Que {@code getMessage()} ne retourne pas {@code null}
 * - Que {@code getCause()} ne retourne pas {@code null}
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert).
 * </p>
 *
 * @see FeedbackRetrievalException
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
class FeedbackRetrievalExceptionTest {

    /**
     * Teste la construction de {@link FeedbackRetrievalException} avec un message
     * et une cause valides.
     * <p>
     * Vérifie que le message et la cause sont correctement transmis au constructeur
     * parent et restituables via {@code getMessage()} et {@code getCause()}.
     * </p>
     */
    @Test
    void testFeedbackRetrievalExceptionAvecMessageEtCause() {
        // Given
        String message = "Erreur lors de la récupération du feedback";
        Throwable cause = new NullPointerException("Feedback introuvable");

        // When
        FeedbackRetrievalException exception = new FeedbackRetrievalException(message, cause);

        // Then
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    /**
     * Teste que {@code getMessage()} ne retourne pas {@code null} après construction
     * de {@link FeedbackRetrievalException} avec un message valide.
     * <p>
     * Complète {@link #testFeedbackRetrievalExceptionAvecMessageEtCause()} en isolant
     * la vérification de non-nullité du message dans un scénario dédié.
     * </p>
     */
    @Test
    void testFeedbackRetrievalExceptionMessageNonNull() {
        // Given
        String message = "Erreur lors de la récupération du feedback";
        Throwable cause = new NullPointerException("Feedback introuvable");

        // When
        FeedbackRetrievalException exception = new FeedbackRetrievalException(message, cause);

        // Then
        assertNotNull(exception.getMessage());
    }

    /**
     * Teste que {@code getCause()} ne retourne pas {@code null} après construction
     * de {@link FeedbackRetrievalException} avec une cause valide.
     * <p>
     * Complète {@link #testFeedbackRetrievalExceptionAvecMessageEtCause()} en isolant
     * la vérification de non-nullité de la cause dans un scénario dédié.
     * </p>
     */
    @Test
    void testFeedbackRetrievalExceptionCauseNonNull() {
        // Given
        String message = "Erreur lors de la récupération du feedback";
        Throwable cause = new NullPointerException("Feedback introuvable");

        // When
        FeedbackRetrievalException exception = new FeedbackRetrievalException(message, cause);

        // Then
        assertNotNull(exception.getCause());
    }
}
