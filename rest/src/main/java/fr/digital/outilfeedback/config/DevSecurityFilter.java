package fr.bpce.digital.outilfeedback.config;

import static fr.bpce.b3c.framework.common.enums.Channel.INTERNET;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextListener;

import fr.bpce.b3c.framework.common.models.UserEnvironment;
import fr.bpce.b3c.framework.user.context.context.impl.UserEnvironmentImpl;
import fr.bpce.b3c.framework.user.context.filter.AbstractSecurityFilter;
import fr.bpce.b3c.framework.user.context.filter.BapiJwtSecurityFilter;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

import org.springframework.util.AntPathMatcher;


/**
 * Filtre de sécurité de substitution actif uniquement sur le profil {@code test}.
 *
 * <p>Remplace le filtre JWT BAPI ({@link BapiJwtSecurityFilter}) en environnement de test
 * afin de simuler un contexte utilisateur sans nécessiter de token JWT valide.
 * À l'initialisation ({@link #init()}), le filtre JWT est désactivé via son
 * {@link FilterRegistrationBean}.</p>
 *
 * <p>Logique de traitement dans {@link #doFilter} :</p>
 * <ul>
 *   <li>Si l'en-tête {@code X-Downstream-JWT-Token} est présent, le traitement est
 *       délégué au {@link BapiJwtSecurityFilter} réel</li>
 *   <li>Sinon, un {@link UserEnvironment} de test est construit à partir de l'en-tête
 *       {@value #USER_CONTEXT_HEADER} (format {@code cid;bid}), ou de l'en-tête
 *       {@code ProspectUserId} en cas d'échec, ou d'un identifiant par défaut</li>
 * </ul>
 *
 * @see AbstractSecurityFilter
 * @see BapiJwtSecurityFilter
 */
@Component
@Profile("test") //For test profiles only
public class DevSecurityFilter extends AbstractSecurityFilter {

    /**
     * Nom de l'en-tête HTTP utilisé pour transmettre le contexte utilisateur en mode test.
     * Format attendu : {@code <cid>;<bid>} (identifiant client ; identifiant établissement).
     */
    public static final String USER_CONTEXT_HEADER = "User-Context";

    /**
     * Filtre JWT BAPI invoqué directement lorsque l'en-tête {@code X-Downstream-JWT-Token} est présent.
     * Optionnel : absent du contexte si le profil jetonJWT n'est pas actif.
     */
    @Autowired(required = false)
    BapiJwtSecurityFilter bapiJwtSecurityFilter;

    /**
     * Bean d'enregistrement du {@link BapiJwtSecurityFilter}, désactivé en mode test.
     * Optionnel : le socle le crée via {@code @Profile("jetonJWT")} ; s'il est absent
     * (profil non actif), on l'ignore silencieusement.
     */
    @Autowired(required = false)
    FilterRegistrationBean<BapiJwtSecurityFilter> bapiJwtRegistration;

    /**
     * Désactive le {@link BapiJwtSecurityFilter} après initialisation du contexte Spring.
     *
     * <p>Appelé automatiquement par Spring après injection des dépendances.
     * Empêche le filtre JWT de s'exécuter en parallèle de ce filtre de substitution.
     * Sans effet si le bean d'enregistrement n'est pas présent dans le contexte.</p>
     */
    @PostConstruct
    public void init() {
        if (bapiJwtRegistration != null) {
            bapiJwtRegistration.setEnabled(false);
        }
    }

    /**
     * Enregistre un {@link RequestContextListener} pour exposer la requête HTTP courante
     * au contexte Spring (nécessaire pour les beans de portée {@code request}).
     *
     * @return une instance de {@link RequestContextListener}
     */
    @Bean
    public RequestContextListener requestContextListener() {
        return new RequestContextListener();
    }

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
     * Intercepte chaque requête et construit un contexte utilisateur de test.
     *
     * <p>Comportement :</p>
     * <ol>
     *   <li>Si l'en-tête {@code X-Downstream-JWT-Token} est présent, délègue au
     *       {@link BapiJwtSecurityFilter} réel et sort</li>
     *   <li>Sinon, tente de lire l'en-tête {@value #USER_CONTEXT_HEADER} au format
     *       {@code <cid>;<bid>} pour construire le {@link UserEnvironment}</li>
     *   <li>En cas d'échec (en-tête absent ou mal formé), utilise l'en-tête
     *       {@code ProspectUserId} comme identifiant client, ou {@code "135694379"}
     *       par défaut, avec le code établissement {@code "11315"}</li>
     *   <li>Stocke le {@link UserEnvironment} construit et transmet la requête à la chaîne</li>
     * </ol>
     *
     * @param pRequest  la requête entrante
     * @param pResponse la réponse HTTP
     * @param pChain    la chaîne de filtres à invoquer après traitement
     * @throws IOException      si une erreur d'E/S survient
     * @throws ServletException si une erreur servlet survient
     */
    @Override
    public void doFilter(final ServletRequest pRequest, final ServletResponse pResponse, final FilterChain pChain)
            throws IOException, ServletException {
        HttpServletRequest httpServletRequest = ((HttpServletRequest) pRequest);

        // En profil test, bapiJwtSecurityFilter est null.
        // On ne délègue au filtre JWT que si le header est présent ET que le filtre est disponible.
        // Les endpoints /feedback/stepup/** reçoivent le token en header pour leur propre logique :
        // on ne doit pas les intercepter ici mais les laisser passer directement au contrôleur.
        boolean hasJwtHeader = httpServletRequest.getHeader("X-Downstream-JWT-Token") != null;
        // Utilisation d'AntPathMatcher pour éviter un contournement via substring (path traversal)
        boolean isStepupPath = new AntPathMatcher().match("/feedback-dev/stepup/**", httpServletRequest.getServletPath());

        if (hasJwtHeader && bapiJwtSecurityFilter != null && !isStepupPath) {
            bapiJwtSecurityFilter.doFilter(pRequest, pResponse, pChain);
        } else {
            UserEnvironment userEnvironment;
            try {
                final String header = httpServletRequest.getHeader(USER_CONTEXT_HEADER);
                if (header == null || !header.contains(";")) {
                    throw new IllegalArgumentException("Header absent ou mal formé : " + USER_CONTEXT_HEADER);
                }
                final String[] strings = header.split(";");
                userEnvironment = getUserEnvironment(strings[0], strings[1]);
                storeUserEnvironment(userEnvironment);
            } catch (final IllegalArgumentException ex) {
                String s = httpServletRequest.getHeader("ProspectUserId"); // Host
                if (s == null) {
                    s = "135694379";
                }
                userEnvironment = getUserEnvironment(s, "11315");
            }
            storeUserEnvironment(userEnvironment);
            pChain.doFilter(pRequest, pResponse);
        }
    }

    /**
     * Construit un {@link UserEnvironment} de test avec des valeurs statiques prédéfinies.
     *
     * <p>Toutes les propriétés techniques (issuer, audience, applicationId, etc.) sont
     * initialisées avec des valeurs de test. Seuls l'identifiant client ({@code userId})
     * et le code établissement ({@code envCobp} / {@code companyCode}) sont paramétrés.
     * Le canal est systématiquement positionné à {@link fr.bpce.b3c.framework.common.enums.Channel#INTERNET}.</p>
     *
     * @param cid l'identifiant client (CID) à positionner dans le contexte utilisateur
     * @param bid le code établissement (BID) utilisé pour {@code envCobp} et {@code companyCode}
     * @return un {@link UserEnvironment} prêt à être stocké dans le contexte de sécurité
     */
    private UserEnvironment getUserEnvironment(final String cid, final String bid) {

        final UserEnvironmentImpl userEnvironment = new UserEnvironmentImpl();
        userEnvironment.setIssuer("testIssuer");
        userEnvironment.setAudience("testAudience");
        userEnvironment.setApplicationId("testAppId");
        userEnvironment.setIdView("testViewId");
        userEnvironment.setVersionId("test-1.0");
        userEnvironment.setRoot("https://rs-ex-ath-recdev-groupe.hpr.f.bbg");
        userEnvironment.setCorrelationId("testCorrelationId");
        userEnvironment.setUserId(cid);
        userEnvironment.setEnvCobp(bid);
        userEnvironment.setChannel(INTERNET);
        userEnvironment.setCompanyCode(bid);
        userEnvironment.addData("FromHeader", USER_CONTEXT_HEADER);
        return userEnvironment;
    }
}
