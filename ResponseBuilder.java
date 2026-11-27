package fr.bpce.digital.outilfeedback.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Classe utilitaire de construction de réponses HTTP standardisées.
 *
 * <p>Fournit des méthodes de fabrique pour créer des {@link ResponseEntity}
 * contenant une map avec les clés {@code success} (booléen) et {@code message} (chaîne),
 * ainsi que des champs supplémentaires optionnels.</p>
 *
 * <p>Cette classe ne peut pas être instanciée.</p>
 */
public final class ResponseBuilder {

    private static final String SUCCESS_KEY = "success";
    private static final String MESSAGE_KEY = "message";

    private ResponseBuilder() {
        // Classe utilitaire — pas d'instanciation
    }

    /**
     * Construit une réponse {@code 200 OK} de succès.
     *
     * @param message le message descriptif à inclure dans la réponse
     * @return une {@link ResponseEntity} avec statut {@code 200 OK},
     *         {@code success=true} et le message fourni
     */
    public static ResponseEntity<Map<String, Object>> ok(String message) {
        return build(HttpStatus.OK, true, message);
    }

    /**
     * Construit une réponse d'erreur avec le statut HTTP fourni.
     *
     * @param status  le statut HTTP de l'erreur (ex. {@code 400 Bad Request})
     * @param message le message d'erreur à inclure dans la réponse
     * @return une {@link ResponseEntity} avec {@code success=false} et le message fourni
     */
    public static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return build(status, false, message);
    }

    /**
     * Construit une réponse HTTP avec le statut, le flag de succès et le message fournis.
     *
     * @param status  le statut HTTP de la réponse
     * @param success {@code true} pour une réponse de succès, {@code false} pour une erreur
     * @param message le message descriptif à inclure dans la réponse
     * @return une {@link ResponseEntity} contenant une map avec les clés {@code success} et {@code message}
     */
    public static ResponseEntity<Map<String, Object>> build(HttpStatus status, boolean success, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put(SUCCESS_KEY, success);
        body.put(MESSAGE_KEY, message);
        return ResponseEntity.status(status).body(body);
    }

    /**
     * Construit une réponse {@code 200 OK} de succès avec des champs supplémentaires.
     *
     * @param message le message descriptif à inclure dans la réponse
     * @param extras  une map de champs supplémentaires à fusionner dans le corps de la réponse
     * @return une {@link ResponseEntity} avec statut {@code 200 OK},
     *         {@code success=true}, le message et les champs supplémentaires
     */
    public static ResponseEntity<Map<String, Object>> ok(String message, Map<String, Object> extras) {
        Map<String, Object> body = new HashMap<>();
        body.put(SUCCESS_KEY, true);
        body.put(MESSAGE_KEY, message);
        body.putAll(extras);
        return ResponseEntity.ok(body);
    }
}
