package fr.bpce.digital.outilfeedback.exception;

/**
 * Exception spécifique pour les erreurs de configuration de la sécurité Spring Security.
 * Cette exception est levée lorsqu'une erreur survient lors de la construction
 * d'une {@link org.springframework.security.web.SecurityFilterChain}.
 */
public class SecurityConfigException extends Exception {

    /**
     * Construit une {@link SecurityConfigException} avec le message d'erreur
     * et la cause sous-jacente.
     *
     * @param message le message descriptif de l'erreur ; peut être {@code null}
     * @param cause   la cause de l'exception ; peut être {@code null}
     */
    public SecurityConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
