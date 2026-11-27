package fr.bpce.digital.outilfeedback.exception;

/**
 * Exception levée lorsqu'une erreur survient pendant la récupération d'un feedback
 * (lecture en base de données ou opérations connexes).
 * Sous-classe de {@link RuntimeException} (exception non vérifiée).
 */
public class FeedbackRetrievalException extends RuntimeException {

    /**
     * Construit une {@link FeedbackRetrievalException} avec le message d'erreur
     * et la cause sous-jacente.
     *
     * @param message la description de l'erreur ; peut être {@code null}
     * @param cause   la cause sous-jacente ; peut être {@code null}
     */
    public FeedbackRetrievalException(String message, Throwable cause) {
        super(message, cause);
    }
}
