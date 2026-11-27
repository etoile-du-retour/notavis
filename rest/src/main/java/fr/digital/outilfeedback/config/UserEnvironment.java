package fr.digital.outilfeedback.config;

import java.util.Map;

/**
 * Contexte utilisateur simulé, construit par {@link DevSecurityFilter} en profil {@code test}.
 *
 * <p>Record Java immuable qui reprend les informations de l'ancien {@code UserEnvironment}
 * du socle BPCE. Il est stocké comme attribut de la requête HTTP sous la clé
 * {@link DevSecurityFilter#USER_ENVIRONMENT_REQUEST_ATTRIBUTE}.</p>
 *
 * @param userId        identifiant client (CID)
 * @param envCobp       code établissement (BID)
 * @param companyCode   code société, égal au code établissement
 * @param channel       canal d'accès de l'utilisateur
 * @param issuer        émetteur du contexte
 * @param audience      audience du contexte
 * @param applicationId identifiant de l'application appelante
 * @param idView        identifiant de la vue
 * @param versionId     version de l'application appelante
 * @param root          URL racine de l'environnement
 * @param correlationId identifiant de corrélation des appels
 * @param data          données complémentaires (copie immuable, jamais {@code null})
 */
public record UserEnvironment(
        String userId,
        String envCobp,
        String companyCode,
        Channel channel,
        String issuer,
        String audience,
        String applicationId,
        String idView,
        String versionId,
        String root,
        String correlationId,
        Map<String, String> data) {

    /**
     * Canal d'accès de l'utilisateur.
     */
    public enum Channel {
        /** Accès par Internet. */
        INTERNET
    }

    /**
     * Rend la map {@code data} immuable et remplace {@code null} par une map vide.
     */
    public UserEnvironment {
        data = data == null ? Map.of() : Map.copyOf(data);
    }
}
