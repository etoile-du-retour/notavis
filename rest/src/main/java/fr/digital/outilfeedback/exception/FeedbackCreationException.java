package fr.bpce.digital.outilfeedback.exception;

/**
 * Exception spécifique pour les erreurs lors de la création d'un feedback.
 * Cette exception est une sous-classe de {@link RuntimeException} et est utilisée
 * pour signaler des erreurs qui se produisent pendant le processus de création
 * d'un feedback dans l'application. Elle permet de distinguer clairement les erreurs
 * liées à la création des feedbacks des autres types d'erreurs.
 */
public class FeedbackCreationException extends RuntimeException {

    /**
     * Construit une {@link FeedbackCreationException} avec le message d'erreur
     * et la cause sous-jacente.
     *
     * @param message le message descriptif de l'erreur ; peut être {@code null}
     * @param cause   la cause de l'exception ; peut être {@code null}
     */
    public FeedbackCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
