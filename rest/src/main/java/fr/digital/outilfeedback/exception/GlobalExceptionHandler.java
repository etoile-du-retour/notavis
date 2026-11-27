package fr.bpce.digital.outilfeedback.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.validation.FieldError;

/**
 * Gestionnaire global des exceptions Spring MVC pour tous les {@code @RestController}.
 *
 * <p>Intercepte les exceptions de validation Bean Validation ({@link MethodArgumentNotValidException})
 * et retourne une réponse JSON uniforme avec un champ {@code message} agrégeant
 * les messages d'erreur de validation.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère les erreurs de validation {@code @Valid} / Bean Validation.
     *
     * <p>Construit un message en concaténant tous les messages de contrainte
     * violées, séparés par {@code "; "}.</p>
     *
     * @param ex l'exception de validation levée par Spring MVC
     * @return une {@link ResponseEntity} HTTP 400 avec un corps JSON {@code {"message": "..."}}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", message));
    }

    /**
     * Gère les {@link IllegalArgumentException} non capturées par les contrôleurs.
     *
     * @param ex l'exception métier
     * @return une {@link ResponseEntity} HTTP 400 avec un corps JSON {@code {"message": "..."}}
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", ex.getMessage()));
    }
}
