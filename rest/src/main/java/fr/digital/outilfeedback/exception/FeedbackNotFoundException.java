package fr.bpce.digital.outilfeedback.exception;

/**
 * Exception levée lorsqu'un feedback recherché n'existe pas en base de données.
 * Sous-classe de {@link RuntimeException} (exception non vérifiée).
 */
public class FeedbackNotFoundException extends RuntimeException {

    /**
     * Construit une {@link FeedbackNotFoundException} sans message.
     */
    public FeedbackNotFoundException() {
        super();
    }

    /**
     * Construit une {@link FeedbackNotFoundException} avec le message d'erreur spécifié.
     *
     * @param message la description de l'erreur ; peut être {@code null}
     */
    public FeedbackNotFoundException(String message) {
        super(message);
    }

    /**
     * Construit une {@link FeedbackNotFoundException} avec le message d'erreur
     * et la cause sous-jacente.
     *
     * @param message la description de l'erreur ; peut être {@code null}
     * @param cause   la cause sous-jacente ; peut être {@code null}
     */
    public FeedbackNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Construit une {@link FeedbackNotFoundException} avec la cause sous-jacente,
     * sans message d'erreur spécifique.
     *
     * @param cause la cause sous-jacente ; peut être {@code null}
     */
    public FeedbackNotFoundException(Throwable cause) {
        super(cause);
    }
}
