package fr.bpce.digital.outilfeedback.unit.exception;

import fr.bpce.digital.outilfeedback.exception.FeedbackCreationException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de tests unitaires pour la classe {@link FeedbackCreationException}.
 * <p>
 * Cette classe teste tous les aspects de {@link FeedbackCreationException} incluant :
 * - La construction avec un message et une cause valides
 * - La gestion des valeurs {@code null} pour le message, la cause, ou les deux
 * - La gestion d'un message vide
 * - La vérification de la hiérarchie d'héritage ({@link RuntimeException},
 *   {@link Exception}, {@link Throwable})
 * - La compatibilité avec différents types de causes ({@link NullPointerException},
 *   {@link RuntimeException})
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert).
 * </p>
 *
 * @see FeedbackCreationException
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
class FeedbackCreationExceptionTest {

    /**
     * Teste la construction de {@link FeedbackCreationException} avec un message
     * et une cause valides.
     * <p>
     * Vérifie que le message et la cause sont correctement transmis au constructeur
     * parent ({@link RuntimeException}) et restituables via {@code getMessage()}
     * et {@code getCause()}.
     * </p>
     */
    @Test
    void testFeedbackCreationExceptionAvecMessageEtCause() {
        // Given
        String message = "Erreur lors de la création du feedback";
        Throwable cause = new IllegalArgumentException("Argument invalide");

        // When
        FeedbackCreationException exception = new FeedbackCreationException(message, cause);

        // Then
        assertNotNull(exception.getMessage());
        assertNotNull(exception.getCause());
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    /**
     * Teste la construction de {@link FeedbackCreationException} avec un message {@code null}
     * et une cause valide.
     * <p>
     * Vérifie que {@code getMessage()} retourne {@code null} et que la cause
     * est correctement assignée.
     * </p>
     */
    @Test
    void testFeedbackCreationExceptionAvecMessageNull() {
        // Given
        String message = null;
        Throwable cause = new IllegalArgumentException("Argument invalide");

        // When
        FeedbackCreationException exception = new FeedbackCreationException(message, cause);

        // Then
        assertNull(exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    /**
     * Teste la construction de {@link FeedbackCreationException} avec un message valide
     * et une cause {@code null}.
     * <p>
     * Vérifie que le message est correctement assigné et que {@code getCause()}
     * retourne {@code null}.
     * </p>
     */
    @Test
    void testFeedbackCreationExceptionAvecCauseNull() {
        // Given
        String message = "Erreur lors de la création du feedback";
        Throwable cause = null;

        // When
        FeedbackCreationException exception = new FeedbackCreationException(message, cause);

        // Then
        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    /**
     * Teste la construction de {@link FeedbackCreationException} avec un message
     * et une cause tous les deux {@code null}.
     * <p>
     * Vérifie que l'exception est instanciée sans erreur et que {@code getMessage()}
     * et {@code getCause()} retournent tous les deux {@code null}.
     * </p>
     */
    @Test
    void testFeedbackCreationExceptionAvecMessageEtCauseNull() {
        // Given
        String message = null;
        Throwable cause = null;

        // When
        FeedbackCreationException exception = new FeedbackCreationException(message, cause);

        // Then
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    /**
     * Teste la hiérarchie d'héritage de {@link FeedbackCreationException}.
     * <p>
     * Vérifie que {@link FeedbackCreationException} est bien une sous-classe de
     * {@link RuntimeException}, {@link Exception} et {@link Throwable}, garantissant
     * qu'elle peut être utilisée comme exception non vérifiée ({@code unchecked}).
     * </p>
     */
    @Test
    void testFeedbackCreationExceptionHeritageRuntimeException() {
        // Given
        String message = "Erreur lors de la création du feedback";
        Throwable cause = new IllegalArgumentException("Argument invalide");

        // When
        FeedbackCreationException exception = new FeedbackCreationException(message, cause);

        // Then
        assertTrue(exception instanceof RuntimeException);
        assertTrue(exception instanceof Exception);
        assertTrue(exception instanceof Throwable);
    }

    /**
     * Teste la construction de {@link FeedbackCreationException} avec un message vide
     * ({@code ""}) et une cause valide.
     * <p>
     * Vérifie que la chaîne vide est acceptée et restituée telle quelle par
     * {@code getMessage()}, et que la cause est correctement assignée.
     * </p>
     */
    @Test
    void testFeedbackCreationExceptionAvecMessageVide() {
        // Given
        String message = "";
        Throwable cause = new IllegalArgumentException("Argument invalide");

        // When
        FeedbackCreationException exception = new FeedbackCreationException(message, cause);

        // Then
        assertEquals("", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    /**
     * Teste la construction de {@link FeedbackCreationException} avec différents types
     * de causes ({@link NullPointerException} et {@link RuntimeException}).
     * <p>
     * Vérifie que {@link FeedbackCreationException} accepte n'importe quel sous-type
     * de {@link Throwable} comme cause et le restitue fidèlement via {@code getCause()},
     * indépendamment du type concret de l'exception encapsulée.
     * </p>
     */
    @Test
    void testFeedbackCreationExceptionAvecDifferentTypesCause() {
        // Given
        String message = "Erreur lors de la création du feedback";
        NullPointerException npe = new NullPointerException("Valeur null inattendue");
        RuntimeException re = new RuntimeException("Erreur d'exécution");

        // When
        FeedbackCreationException exceptionNPE = new FeedbackCreationException(message, npe);
        FeedbackCreationException exceptionRE = new FeedbackCreationException(message, re);

        // Then
        assertEquals(message, exceptionNPE.getMessage());
        assertEquals(npe, exceptionNPE.getCause());
        assertEquals(message, exceptionRE.getMessage());
        assertEquals(re, exceptionRE.getCause());
    }
}
