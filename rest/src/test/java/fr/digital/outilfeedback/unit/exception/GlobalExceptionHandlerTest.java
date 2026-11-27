package fr.bpce.digital.outilfeedback.unit.exception;

import fr.bpce.digital.outilfeedback.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests unitaires pour {@link GlobalExceptionHandler}.
 */
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    /**
     * Construit une {@link MethodArgumentNotValidException} à partir d'une liste de {@link FieldError}.
     */
    private MethodArgumentNotValidException buildException(FieldError... fieldErrors) throws NoSuchMethodException {
        Method method = Object.class.getMethod("toString");
        MethodParameter param = new MethodParameter(method, -1);
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        for (FieldError fe : fieldErrors) {
            bindingResult.addError(fe);
        }
        return new MethodArgumentNotValidException(param, bindingResult);
    }

    // -------------------------------------------------------------------------
    // handleValidationErrors
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("handleValidationErrors(MethodArgumentNotValidException)")
    class HandleValidationErrors {

        @Test
        @DisplayName("doit retourner 400 avec le message de validation")
        void doitRetourner400AvecMessageValidation() throws Exception {
            FieldError fieldError = new FieldError("target", "commentaire", "ne doit pas être nul");
            MethodArgumentNotValidException ex = buildException(fieldError);

            ResponseEntity<Map<String, String>> response = handler.handleValidationErrors(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody()).containsKey("message");
            assertThat(response.getBody().get("message")).isEqualTo("ne doit pas être nul");
        }

        @Test
        @DisplayName("doit concaténer plusieurs erreurs de validation avec '; '")
        void doitConcatenerPlusieursErreurs() throws Exception {
            FieldError fieldError1 = new FieldError("target", "librairie", "ne doit pas être nulle ou vide");
            FieldError fieldError2 = new FieldError("target", "noteLib", "doit être compris entre 0 et 5");
            MethodArgumentNotValidException ex = buildException(fieldError1, fieldError2);

            ResponseEntity<Map<String, String>> response = handler.handleValidationErrors(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            String message = response.getBody().get("message");
            assertThat(message).contains("ne doit pas être nulle ou vide");
            assertThat(message).contains("doit être compris entre 0 et 5");
            assertThat(message).contains("; ");
        }

        @Test
        @DisplayName("doit retourner un body non null même sans erreurs de champ")
        void doitRetournerBodyNonNullSansErreurs() throws Exception {
            MethodArgumentNotValidException ex = buildException();

            ResponseEntity<Map<String, String>> response = handler.handleValidationErrors(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody()).containsKey("message");
            assertThat(response.getBody().get("message")).isEmpty();
        }

        @Test
        @DisplayName("doit retourner uniquement la clé 'message' dans le corps")
        void doitRetournerUniquementCleMessage() throws Exception {
            FieldError fieldError = new FieldError("target", "field", "erreur");
            MethodArgumentNotValidException ex = buildException(fieldError);

            ResponseEntity<Map<String, String>> response = handler.handleValidationErrors(ex);

            assertThat(response.getBody()).hasSize(1);
            assertThat(response.getBody()).containsOnlyKeys("message");
        }
    }

    // -------------------------------------------------------------------------
    // handleIllegalArgument
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("handleIllegalArgument(IllegalArgumentException)")
    class HandleIllegalArgument {

        @Test
        @DisplayName("doit retourner 400 avec le message de l'exception")
        void doitRetourner400AvecMessage() {
            IllegalArgumentException ex = new IllegalArgumentException("argument invalide");

            ResponseEntity<Map<String, String>> response = handler.handleIllegalArgument(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody()).containsKey("message");
            assertThat(response.getBody().get("message")).isEqualTo("argument invalide");
        }

        @Test
        @DisplayName("doit retourner uniquement la clé 'message' dans le corps")
        void doitRetournerUniquementCleMessage() {
            IllegalArgumentException ex = new IllegalArgumentException("erreur");

            ResponseEntity<Map<String, String>> response = handler.handleIllegalArgument(ex);

            assertThat(response.getBody()).hasSize(1);
            assertThat(response.getBody()).containsOnlyKeys("message");
        }

        @Test
        @DisplayName("doit lever NullPointerException si le message est null (limitation de Map.of())")
        void doitLeverNPEsiMessageNull() {
            // Map.of() ne tolère pas les valeurs null : c'est le comportement actuel du handler
            IllegalArgumentException ex = new IllegalArgumentException((String) null);

            assertThatThrownBy(() -> handler.handleIllegalArgument(ex))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("doit gérer un message vide")
        void doitGererMessageVide() {
            IllegalArgumentException ex = new IllegalArgumentException("");

            ResponseEntity<Map<String, String>> response = handler.handleIllegalArgument(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().get("message")).isEmpty();
        }

        @Test
        @DisplayName("doit préserver le message exact de l'exception")
        void doitPreserverMessageExact() {
            String messageSpecifique = "Valeur 'xyz' invalide pour le champ noteLib : doit être entre 0 et 5";
            IllegalArgumentException ex = new IllegalArgumentException(messageSpecifique);

            ResponseEntity<Map<String, String>> response = handler.handleIllegalArgument(ex);

            assertThat(response.getBody().get("message")).isEqualTo(messageSpecifique);
        }
    }
}
