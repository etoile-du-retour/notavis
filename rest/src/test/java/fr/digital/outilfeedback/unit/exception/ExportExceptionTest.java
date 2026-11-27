package fr.bpce.digital.outilfeedback.unit.exception;

import fr.bpce.digital.outilfeedback.exception.ExportException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ExportException")
class ExportExceptionTest {

    private static final String ERROR_MESSAGE = "Échec de l'exportation";

    // -------------------------------------------------------------------------
    // Constructeur (String message)
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constructeur(String message)")
    class ConstructeurAvecMessage {

        @Test
        @DisplayName("doit conserver le message fourni")
        void doitConserverLeMessage() {
            ExportException exception = new ExportException(ERROR_MESSAGE);

            assertThat(exception.getMessage()).isEqualTo(ERROR_MESSAGE);
        }

        @Test
        @DisplayName("doit avoir une cause nulle par défaut")
        void doitAvoirUneCauseNulle() {
            ExportException exception = new ExportException(ERROR_MESSAGE);

            assertThat(exception.getCause()).isNull();
        }

        @Test
        @DisplayName("doit accepter un message null")
        void doitAccepterUnMessageNull() {
            ExportException exception = new ExportException(null);

            assertThat(exception.getMessage()).isNull();
        }

        @Test
        @DisplayName("doit être une instance de Exception")
        void doitEtreUneInstanceDeException() {
            ExportException exception = new ExportException(ERROR_MESSAGE);

            assertThat(exception).isInstanceOf(Exception.class);
        }
    }

    // -------------------------------------------------------------------------
    // Constructeur (String message, Throwable cause)
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constructeur(String message, Throwable cause)")
    class ConstructeurAvecMessageEtCause {

        @Test
        @DisplayName("doit conserver le message fourni")
        void doitConserverLeMessage() {
            Throwable cause = new RuntimeException("cause originelle");
            ExportException exception = new ExportException(ERROR_MESSAGE, cause);

            assertThat(exception.getMessage()).isEqualTo(ERROR_MESSAGE);
        }

        @Test
        @DisplayName("doit conserver la cause fournie")
        void doitConserverLaCause() {
            Throwable cause = new RuntimeException("cause originelle");
            ExportException exception = new ExportException(ERROR_MESSAGE, cause);

            assertThat(exception.getCause()).isSameAs(cause);
        }

        @Test
        @DisplayName("doit accepter une cause null")
        void doitAccepterUneCauseNull() {
            ExportException exception = new ExportException(ERROR_MESSAGE, null);

            assertThat(exception.getCause()).isNull();
        }

        @Test
        @DisplayName("doit accepter un message null avec une cause")
        void doitAccepterUnMessageNullAvecUneCause() {
            Throwable cause = new IllegalStateException("état illégal");
            ExportException exception = new ExportException(null, cause);

            assertThat(exception.getMessage()).isNull();
            assertThat(exception.getCause()).isSameAs(cause);
        }

        @Test
        @DisplayName("doit conserver le message de la cause")
        void doitConserverLeMessageDeLaCause() {
            Throwable cause = new RuntimeException("message de la cause");
            ExportException exception = new ExportException(ERROR_MESSAGE, cause);

            assertThat(exception.getCause().getMessage()).isEqualTo("message de la cause");
        }

        @Test
        @DisplayName("doit être une instance de Exception")
        void doitEtreUneInstanceDeException() {
            ExportException exception = new ExportException(ERROR_MESSAGE, new RuntimeException());

            assertThat(exception).isInstanceOf(Exception.class);
        }
    }
}
