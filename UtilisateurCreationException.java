package fr.bpce.digital.outilfeedback.exception;

/**
 * Exception levée lorsqu'une erreur survient lors de la création, de la modification
 * ou de la suppression d'un utilisateur.
 * Sous-classe de {@link RuntimeException} (exception non vérifiée).
 */
public class UtilisateurCreationException extends RuntimeException {

    /**
     * Construit une {@link UtilisateurCreationException} avec le message d'erreur spécifié.
     *
     * @param message la description de l'erreur ; peut être {@code null}
     */
    public UtilisateurCreationException(String message) {
        super(message);
    }

    /**
     * Construit une {@link UtilisateurCreationException} avec le message d'erreur
     * et la cause sous-jacente.
     *
     * @param message la description de l'erreur ; peut être {@code null}
     * @param cause   la cause sous-jacente ; peut être {@code null}
     */
    public UtilisateurCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
