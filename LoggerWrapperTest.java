package fr.bpce.digital.outilfeedback.unit.exception;

import fr.bpce.digital.outilfeedback.exception.UtilisateurCreationException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de tests unitaires pour la classe {@link UtilisateurCreationException}.
 * <p>
 * Cette classe teste tous les aspects de {@link UtilisateurCreationException} incluant :
 * - Le constructeur avec message seul : valide, {@code null} ou vide
 * - Le constructeur avec message et cause : toutes combinaisons de valeurs valides,
 *   {@code null} ou vides
 * - La hiérarchie d'héritage ({@link RuntimeException}, {@link Exception}, {@link Throwable})
 * - La compatibilité avec différents types de causes ({@link NullPointerException},
 *   {@link RuntimeException}, {@link Exception})
 * - La gestion de messages métier spécifiques
 * - La préservation d'une chaîne de causes imbriquées
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert).
 * </p>
 *
 * @see UtilisateurCreationException
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
class UtilisateurCreationExceptionTest {

    /**
     * Teste le constructeur avec message seul de {@link UtilisateurCreationException}.
     * <p>
     * Vérifie que le message est correctement assigné, non {@code null},
     * et que {@code getCause()} retourne {@code null} car aucune cause n'est fournie.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecMessage() {
        // Given
        String message = "Erreur lors de la création de l'utilisateur";

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message);

        // Then
        assertNotNull(exception.getMessage());
        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    /**
     * Teste le constructeur avec message et cause de {@link UtilisateurCreationException}.
     * <p>
     * Vérifie que le message et la cause sont correctement transmis au constructeur
     * parent et restituables via {@code getMessage()} et {@code getCause()},
     * et qu'aucun des deux n'est {@code null}.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecMessageEtCause() {
        // Given
        String message = "Erreur lors de la création de l'utilisateur";
        Throwable cause = new IllegalArgumentException("Argument invalide");

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message, cause);

        // Then
        assertNotNull(exception.getMessage());
        assertNotNull(exception.getCause());
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    /**
     * Teste le constructeur avec message seul lorsque le message est {@code null}.
     * <p>
     * Vérifie que {@code getMessage()} retourne {@code null} et que
     * {@code getCause()} retourne également {@code null} car aucune cause n'est fournie.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecMessageNull() {
        // Given
        String message = null;

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message);

        // Then
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    /**
     * Teste le constructeur avec message {@code null} et une cause valide.
     * <p>
     * Vérifie que {@code getMessage()} retourne {@code null} et que la cause
     * est correctement assignée et restituable via {@code getCause()}.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecMessageNullEtCause() {
        // Given
        String message = null;
        Throwable cause = new IllegalArgumentException("Argument invalide");

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message, cause);

        // Then
        assertNull(exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    /**
     * Teste le constructeur avec un message valide et une cause {@code null}.
     * <p>
     * Vérifie que le message est correctement assigné et que
     * {@code getCause()} retourne {@code null}.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecCauseNull() {
        // Given
        String message = "Erreur lors de la création de l'utilisateur";
        Throwable cause = null;

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message, cause);

        // Then
        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    /**
     * Teste le constructeur avec un message et une cause tous les deux {@code null}.
     * <p>
     * Vérifie que l'exception est instanciée sans erreur et que {@code getMessage()}
     * et {@code getCause()} retournent tous les deux {@code null}.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecMessageEtCauseNull() {
        // Given
        String message = null;
        Throwable cause = null;

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message, cause);

        // Then
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    /**
     * Teste la hiérarchie d'héritage de {@link UtilisateurCreationException}.
     * <p>
     * Vérifie que {@link UtilisateurCreationException} est bien une sous-classe de
     * {@link RuntimeException}, {@link Exception} et {@link Throwable}, garantissant
     * qu'elle peut être utilisée comme exception non vérifiée ({@code unchecked}).
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionHeritageRuntimeException() {
        // Given
        String message = "Erreur lors de la création de l'utilisateur";
        Throwable cause = new IllegalArgumentException("Argument invalide");

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message, cause);

        // Then
        assertTrue(exception instanceof RuntimeException);
        assertTrue(exception instanceof Exception);
        assertTrue(exception instanceof Throwable);
    }

    /**
     * Teste le constructeur avec message seul lorsque le message est une chaîne vide ({@code ""}).
     * <p>
     * Vérifie que la chaîne vide est acceptée et restituée telle quelle par
     * {@code getMessage()}, et que {@code getCause()} retourne {@code null}
     * car aucune cause n'est fournie.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecMessageVide() {
        // Given
        String message = "";

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message);

        // Then
        assertEquals("", exception.getMessage());
        assertNull(exception.getCause());
    }

    /**
     * Teste le constructeur avec un message vide ({@code ""}) et une cause valide.
     * <p>
     * Vérifie que la chaîne vide est acceptée et restituée telle quelle par
     * {@code getMessage()}, et que la cause est correctement assignée.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecMessageVideEtCause() {
        // Given
        String message = "";
        Throwable cause = new IllegalArgumentException("Argument invalide");

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message, cause);

        // Then
        assertEquals("", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    /**
     * Teste la construction de {@link UtilisateurCreationException} avec différents types
     * de causes : {@link NullPointerException}, {@link RuntimeException} et {@link Exception}
     * (exception vérifiée).
     * <p>
     * Vérifie que {@link UtilisateurCreationException} accepte n'importe quel sous-type
     * de {@link Throwable} comme cause et le restitue fidèlement via {@code getCause()},
     * indépendamment du type concret de l'exception encapsulée.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecDifferentTypesCause() {
        // Given
        String message = "Erreur lors de la création de l'utilisateur";
        NullPointerException npe = new NullPointerException("Valeur null inattendue");
        RuntimeException re = new RuntimeException("Erreur d'exécution");
        Exception sqlException = new Exception("Erreur de base de données");

        // When
        UtilisateurCreationException exceptionNPE = new UtilisateurCreationException(message, npe);
        UtilisateurCreationException exceptionRE = new UtilisateurCreationException(message, re);
        UtilisateurCreationException exceptionSQL = new UtilisateurCreationException(message, sqlException);

        // Then
        assertEquals(message, exceptionNPE.getMessage());
        assertEquals(npe, exceptionNPE.getCause());
        assertEquals(message, exceptionRE.getMessage());
        assertEquals(re, exceptionRE.getCause());
        assertEquals(message, exceptionSQL.getMessage());
        assertEquals(sqlException, exceptionSQL.getCause());
    }

    /**
     * Teste la construction de {@link UtilisateurCreationException} avec des messages
     * métier spécifiques aux opérations sur les utilisateurs.
     * <p>
     * Vérifie que des messages décrivant des erreurs de création, de modification
     * et de suppression sont correctement assignés, et que chaque instance est bien
     * de type {@link UtilisateurCreationException}.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecMessagesSpecifiques() {
        // Given
        String messageCreation = "Impossible de créer l'utilisateur : nom d'utilisateur déjà existant";
        String messageModification = "Erreur lors de la modification de l'utilisateur";
        String messageSuppression = "Impossible de supprimer l'utilisateur : utilisateur introuvable";

        // When
        UtilisateurCreationException exceptionCreation = new UtilisateurCreationException(messageCreation);
        UtilisateurCreationException exceptionModification = new UtilisateurCreationException(messageModification);
        UtilisateurCreationException exceptionSuppression = new UtilisateurCreationException(messageSuppression);

        // Then
        assertEquals(messageCreation, exceptionCreation.getMessage());
        assertEquals(messageModification, exceptionModification.getMessage());
        assertEquals(messageSuppression, exceptionSuppression.getMessage());
        assertTrue(exceptionCreation instanceof UtilisateurCreationException);
        assertTrue(exceptionModification instanceof UtilisateurCreationException);
        assertTrue(exceptionSuppression instanceof UtilisateurCreationException);
    }

    /**
     * Teste la préservation d'une chaîne de causes imbriquées dans
     * {@link UtilisateurCreationException}.
     * <p>
     * Vérifie que lorsqu'une cause intermédiaire encapsule elle-même une cause racine,
     * la chaîne complète est accessible via {@code getCause().getCause()}, permettant
     * une traçabilité complète de l'origine de l'erreur.
     * </p>
     */
    @Test
    void testUtilisateurCreationExceptionAvecCauseChainee() {
        // Given
        String message = "Erreur lors de la création de l'utilisateur";
        IllegalArgumentException causeRacine = new IllegalArgumentException("Paramètre invalide");
        RuntimeException causeIntermediaire = new RuntimeException("Erreur de traitement", causeRacine);

        // When
        UtilisateurCreationException exception = new UtilisateurCreationException(message, causeIntermediaire);

        // Then
        assertEquals(message, exception.getMessage());
        assertEquals(causeIntermediaire, exception.getCause());
        assertEquals(causeRacine, exception.getCause().getCause());
        assertEquals("Paramètre invalide", exception.getCause().getCause().getMessage());
    }
}
