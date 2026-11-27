package fr.bpce.digital.outilfeedback.unit.exception;

import fr.bpce.digital.outilfeedback.exception.SecurityConfigException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour {@link SecurityConfigException}.
 */
@DisplayName("SecurityConfigException")
class SecurityConfigExceptionTest {

    private static final String ERROR_MESSAGE = "Erreur de configuration de la sécurité";

    // -------------------------------------------------------------------------
    // Constructeur (String message, Throwable cause)
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constructeur(String message, Throwable cause)")
    class ConstructeurAvecMessageEtCause {

        @Test
        @DisplayName("doit conserver le message fourni")
        void doitConserverLeMessage() {
            Throwable cause = new RuntimeException("cause originale");
            SecurityConfigException exception = new SecurityConfigException(ERROR_MESSAGE, cause);

            assertThat(exception.getMessage()).isEqualTo(ERROR_MESSAGE);
        }

        @Test
        @DisplayName("doit conserver la cause fournie")
        void doitConserverLaCause() {
            Throwable cause = new RuntimeException("cause originale");
            SecurityConfigException exception = new SecurityConfigException(ERROR_MESSAGE, cause);

            assertThat(exception.getCause()).isSameAs(cause);
        }

        @Test
        @DisplayName("doit accepter un message null")
        void doitAccepterUnMessageNull() {
            Throwable cause = new RuntimeException("cause");
            SecurityConfigException exception = new SecurityConfigException(null, cause);

            assertThat(exception.getMessage()).isNull();
            assertThat(exception.getCause()).isSameAs(cause);
        }

        @Test
        @DisplayName("doit accepter une cause null")
        void doitAccepterUneCauseNull() {
            SecurityConfigException exception = new SecurityConfigException(ERROR_MESSAGE, null);

            assertThat(exception.getMessage()).isEqualTo(ERROR_MESSAGE);
            assertThat(exception.getCause()).isNull();
        }

        @Test
        @DisplayName("doit être une instance de Exception")
        void doitEtreUneException() {
            SecurityConfigException exception = new SecurityConfigException(ERROR_MESSAGE, null);

            assertThat(exception).isInstanceOf(Exception.class);
        }
    }
}
