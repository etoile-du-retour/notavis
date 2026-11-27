package fr.bpce.digital.outilfeedback.logger;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.stereotype.Component;

/**
 * Bean Spring encapsulant un {@link Logger} Java standard ({@code java.util.logging})
 * pour simplifier son utilisation dans les services et contrôleurs.
 *
 * <p>Expose trois méthodes de logging :</p>
 * <ul>
 *   <li>{@link #log(Level, String, Object[])} — message paramétré avec placeholders</li>
 *   <li>{@link #logException(Level, String, Exception)} — message avec stack trace d'exception</li>
 *   <li>{@link #logException(Level, String, Object)} — message avec représentation d'un objet</li>
 * </ul>
 *
 * @see Logger
 * @see Level
 * @since 1.0
 */
@Component
public class LoggerWrapper {

    /** Instance du {@link Logger} Java standard déléguée pour toutes les opérations de logging. */
    private final Logger logger;

    /**
     * Construit le wrapper avec le {@link Logger} à encapsuler.
     *
     * @param logger l'instance de {@link Logger} injectée par Spring ; ne doit pas être {@code null}
     */
    public LoggerWrapper(Logger logger) {
        this.logger = logger;
    }

    /**
     * Enregistre un message paramétré au niveau de journalisation spécifié.
     *
     * <p>Le message peut contenir des placeholders de style {@link java.text.MessageFormat}
     * ({@code {0}}, {@code {1}}, etc.) remplacés par les éléments de {@code params}.</p>
     *
     * @param level  le niveau de journalisation ({@link Level#INFO}, {@link Level#WARNING}, etc.)
     * @param msg    le message à enregistrer, avec ou sans placeholders
     * @param params les paramètres à insérer dans le message ; {@code null} si aucun placeholder
     * @see java.text.MessageFormat
     */
    public void log(Level level, String msg, Object[] params) {
        logger.log(level, msg, params);
    }

    /**
     * Enregistre une exception avec sa stack trace complète et un message de contexte.
     *
     * <p>Typiquement utilisé dans les blocs {@code catch} pour tracer les erreurs
     * avec du contexte supplémentaire. Niveaux recommandés :
     * {@link Level#WARNING} ou {@link Level#SEVERE}.</p>
     *
     * @param level   le niveau de journalisation
     * @param message le message décrivant le contexte de l'exception
     * @param e       l'exception à enregistrer avec sa stack trace
     */
    public void logException(Level level, String message, Exception e) {
        logger.log(level, message, e);
    }

    /**
     * Enregistre la représentation textuelle d'un objet avec un message de contexte,
     * sans exception associée.
     *
     * <p>Le message final est construit sous la forme {@code message + ": " + obj.toString()}
     * via un supplier évalué paresseusement. Utilisé pour tracer l'état d'objets
     * ou des valeurs contextuelles.</p>
     *
     * @param level   le niveau de journalisation
     * @param message le message décrivant l'objet ou le contexte
     * @param obj     l'objet dont {@code toString()} sera appelé ; ne doit pas être {@code null}
     * @throws NullPointerException si {@code obj} est {@code null}
     */
    public void logException(Level level, String message, Object obj) {
        logger.log(level, () -> message + ": " + obj.toString());
    }
}
