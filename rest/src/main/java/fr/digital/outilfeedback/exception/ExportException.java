package fr.bpce.digital.outilfeedback.exception;

/**
 * Exception levée lors d'un échec survenu pendant une opération d'exportation
 * (préparation, génération ou transmission des données exportées).
 */
public class ExportException extends Exception {

    /**
     * Construit une {@link ExportException} avec le message d'erreur spécifié.
     *
     * @param message la description de l'erreur ; peut être {@code null}
     */
    public ExportException(String message) {
        super(message);
    }

    /**
     * Construit une {@link ExportException} avec le message d'erreur et la cause sous-jacente.
     *
     * @param message la description de l'erreur ; peut être {@code null}
     * @param cause   la cause sous-jacente ; peut être {@code null}
     */
    public ExportException(String message, Throwable cause) {
        super(message, cause);
    }
}
