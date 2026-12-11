package fr.digital.notavis.unit.logger;

import fr.digital.notavis.logger.LoggerWrapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour {@link LoggerWrapper}.
 *
 * <p>Le wrapper est branché sur un {@link Logger} java.util.logging réel, auquel
 * est attaché un {@link Handler} qui capture les {@link LogRecord} émis.</p>
 */
@DisplayName("LoggerWrapper")
class LoggerWrapperTest {

    private final List<LogRecord> records = new ArrayList<>();

    @Test
    @DisplayName("log() doit transmettre le niveau, le message et les paramètres")
    void logDoitTransmettreNiveauMessageEtParametres() {
        Object[] params = {"feedback", 42};

        wrapper(Level.ALL).log(Level.INFO, "Création de {0} n°{1}", params);

        assertThat(records).hasSize(1);
        LogRecord logRecord = records.getFirst();
        assertThat(logRecord.getLevel()).isEqualTo(Level.INFO);
        assertThat(logRecord.getMessage()).isEqualTo("Création de {0} n°{1}");
        assertThat(logRecord.getParameters()).containsExactly("feedback", 42);
    }

    @Test
    @DisplayName("logException(Level, String, Exception) doit attacher l'exception")
    void logExceptionDoitAttacherLException() {
        IllegalStateException exception = new IllegalStateException("boom");

        wrapper(Level.ALL).logException(Level.SEVERE, "Erreur de traitement", exception);

        assertThat(records).hasSize(1);
        LogRecord logRecord = records.getFirst();
        assertThat(logRecord.getLevel()).isEqualTo(Level.SEVERE);
        assertThat(logRecord.getMessage()).isEqualTo("Erreur de traitement");
        assertThat(logRecord.getThrown()).isSameAs(exception);
    }

    @Test
    @DisplayName("logException(Level, String, Object) doit concaténer le message et l'objet")
    void logExceptionAvecObjetDoitConcatenerLeMessage() {
        Object detail = new Object() {
            @Override
            public String toString() {
                return "détail";
            }
        };

        wrapper(Level.ALL).logException(Level.WARNING, "Avertissement", detail);

        assertThat(records).hasSize(1);
        LogRecord logRecord = records.getFirst();
        assertThat(logRecord.getLevel()).isEqualTo(Level.WARNING);
        assertThat(logRecord.getMessage()).isEqualTo("Avertissement: détail");
        assertThat(logRecord.getThrown()).isNull();
    }

    @Test
    @DisplayName("aucun message ne doit être émis sous le niveau du logger")
    void aucunMessageSousLeNiveauDuLogger() {
        wrapper(Level.WARNING).log(Level.INFO, "ignoré", new Object[0]);

        assertThat(records).isEmpty();
    }

    /**
     * Crée un {@link LoggerWrapper} sur un logger anonyme de niveau {@code level},
     * dont les messages sont capturés dans {@link #records}.
     */
    private LoggerWrapper wrapper(Level level) {
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.setLevel(level);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                records.add(logRecord);
            }

            @Override
            public void flush() {
                // rien à vider
            }

            @Override
            public void close() {
                // rien à fermer
            }
        });
        return new LoggerWrapper(logger);
    }
}
