package fr.digital.outilfeedback.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;


/**
 * Filtre actif uniquement sur le profil {@code test}, qui simule un contexte utilisateur.
 *
 * <p>Pour chaque requête, il construit un {@link UserEnvironment} de test et le stocke
 * comme attribut de la requête sous la clé {@link #USER_ENVIRONMENT_REQUEST_ATTRIBUTE}.
 * Aucun token JWT n'est nécessaire ni vérifié.</p>
 *
 * <p>L'identifiant client et le code établissement proviennent, par ordre de priorité :</p>
 * <ol>
 *   <li>de l'en-tête {@value #USER_CONTEXT_HEADER}, au format {@code <cid>;<bid>}</li>
 *   <li>de l'en-tête {@value #PROSPECT_USER_ID_HEADER} pour l'identifiant client, avec le
 *       code établissement {@value #DEFAULT_COMPANY_CODE}</li>
 *   <li>des valeurs par défaut {@value #DEFAULT_USER_ID} et {@value #DEFAULT_COMPANY_CODE}</li>
 * </ol>
 *
 * @see UserEnvironment
 */
@Component
@Profile("test") //For test profiles only
public class DevSecurityFilter extends OncePerRequestFilter {

    /**
     * Nom de l'en-tête HTTP utilisé pour transmettre le contexte utilisateur en mode test.
     * Format attendu : {@code <cid>;<bid>} (identifiant client ; identifiant établissement).
     */
    public static final String USER_CONTEXT_HEADER = "User-Context";

    /**
     * Nom de l'en-tête HTTP de repli portant l'identifiant client.
     */
    public static final String PROSPECT_USER_ID_HEADER = "ProspectUserId";

    /**
     * Clé de l'attribut de requête sous laquelle le {@link UserEnvironment} est stocké.
     */
    public static final String USER_ENVIRONMENT_REQUEST_ATTRIBUTE = UserEnvironment.class.getName();

    /** Identifiant client utilisé quand aucun en-tête ne le fournit. */
    static final String DEFAULT_USER_ID = "135694379";

    /** Code établissement utilisé quand l'en-tête {@value #USER_CONTEXT_HEADER} est absent ou mal formé. */
    static final String DEFAULT_COMPANY_CODE = "11315";

    /**
     * Enregistre ce filtre dans la chaîne de filtres du conteneur de servlet.
     *
     * <p>Crée un {@link FilterRegistrationBean} explicitement activé ({@code enabled = true})
     * pour garantir que ce filtre de substitution est bien pris en compte par Spring Boot.</p>
     *
     * @param filter l'instance de {@link DevSecurityFilter} à enregistrer
     * @return un {@link FilterRegistrationBean} configuré et activé
     */
    @Bean
    public FilterRegistrationBean<DevSecurityFilter> devSecurityFilterRegistration(final DevSecurityFilter filter) {
        final FilterRegistrationBean<DevSecurityFilter> devSecurityFilterRegistration = new FilterRegistrationBean<>(
                filter);
        devSecurityFilterRegistration.setEnabled(true);
        return devSecurityFilterRegistration;
    }

    /**
     * Construit le contexte utilisateur de test, le stocke dans la requête puis
     * transmet la requête à la suite de la chaîne.
     *
     * @param request  la requête entrante
     * @param response la réponse HTTP
     * @param chain    la chaîne de filtres à invoquer après traitement
     * @throws IOException      si une erreur d'E/S survient
     * @throws ServletException si une erreur servlet survient
     */
    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response,
                                    final FilterChain chain) throws ServletException, IOException {
        request.setAttribute(USER_ENVIRONMENT_REQUEST_ATTRIBUTE, resolveUserEnvironment(request));
        chain.doFilter(request, response);
    }

    /**
     * Détermine l'identifiant client et le code établissement à partir des en-têtes de la requête.
     *
     * <p>Un en-tête {@value #USER_CONTEXT_HEADER} sans deux valeurs séparées par {@code ;}
     * est considéré comme mal formé : on passe alors à l'en-tête {@value #PROSPECT_USER_ID_HEADER}.</p>
     *
     * @param request la requête entrante
     * @return le {@link UserEnvironment} de test correspondant
     */
    private UserEnvironment resolveUserEnvironment(final HttpServletRequest request) {
        final String userContext = request.getHeader(USER_CONTEXT_HEADER);
        if (userContext != null) {
            final String[] parts = userContext.split(";");
            if (parts.length >= 2) {
                return buildUserEnvironment(parts[0], parts[1]);
            }
        }
        final String prospectUserId = request.getHeader(PROSPECT_USER_ID_HEADER);
        return buildUserEnvironment(prospectUserId != null ? prospectUserId : DEFAULT_USER_ID, DEFAULT_COMPANY_CODE);
    }

    /**
     * Construit un {@link UserEnvironment} de test avec des valeurs statiques prédéfinies.
     *
     * <p>Toutes les propriétés techniques (issuer, audience, applicationId, etc.) sont
     * initialisées avec des valeurs de test. Seuls l'identifiant client ({@code userId})
     * et le code établissement ({@code envCobp} / {@code companyCode}) sont paramétrés.
     * Le canal est systématiquement {@link UserEnvironment.Channel#INTERNET}.</p>
     *
     * @param cid l'identifiant client (CID)
     * @param bid le code établissement (BID), utilisé pour {@code envCobp} et {@code companyCode}
     * @return le {@link UserEnvironment} de test
     */
    private UserEnvironment buildUserEnvironment(final String cid, final String bid) {
        return new UserEnvironment(
                cid,
                bid,
                bid,
                UserEnvironment.Channel.INTERNET,
                "testIssuer",
                "testAudience",
                "testAppId",
                "testViewId",
                "test-1.0",
                "https://rs-ex-ath-recdev-groupe.hpr.f.bbg",
                "testCorrelationId",
                Map.of("FromHeader", USER_CONTEXT_HEADER));
    }
}
