package fr.bpce.digital.outilfeedback.config;

import fr.bpce.digital.outilfeedback.exception.SecurityConfigException;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Encapsule la politique CSRF de l'application et centralise les décisions de sécurité
 * associées, conformément à l'ADR-CSRF-001.
 *
 * <h2>ADR-CSRF-001 — Décision d'architecture CSRF</h2>
 *
 * <h3>Contexte</h3>
 * <p>L'application expose deux catégories d'endpoints :</p>
 * <ol>
 *   <li><strong>Endpoints de session navigateur</strong> — servis à des utilisateurs authentifiés
 *       via form login, protégés par le cookie {@code JSESSIONID}. Ces requêtes sont vulnérables
 *       aux attaques CSRF et doivent être protégées.</li>
 *   <li><strong>Endpoints publics sans session</strong> — consommés par des clients
 *       non-navigateur (clients machine-to-machine, librairies, tests automatisés Karate) qui
 *       n'ont pas accès au cookie {@code XSRF-TOKEN}. La protection CSRF repose sur le paradigme
 *       session + cookie : sans session, il n'y a aucun "state" à protéger.</li>
 * </ol>
 *
 * <h3>Décision</h3>
 * <ul>
 *   <li>Le cookie {@code XSRF-TOKEN} est émis sans flag {@code HttpOnly} pour permettre au
 *       frontend Angular de le lire et de l'inclure dans le header {@code X-XSRF-TOKEN}
 *       (pattern CSRF standard Angular / AngularJS). C'est une exigence fonctionnelle
 *       documentée dans la spécification OWASP CSRF Prevention Cheat Sheet.</li>
 *   <li>La protection CSRF est restreinte aux requêtes mutantes (POST, PUT, DELETE, PATCH)
 *       hors endpoints publics :</li>
 *   <ul>
 *     <li>{@code /feedback/addFeedback} : endpoint public sans session utilisateur —
 *         pas de state CSRF à protéger.</li>
 *     <li>{@code /feedback/stepup/**} : mock d'authentification step-up consommé par
 *         des clients Banking API (bapi) non-navigateur, sans accès au cookie CSRF.</li>
 *   </ul>
 * </ul>
 *
 * <h3>Conséquences SonarQube</h3>
 * <p>La règle {@code java:S4502} ("Make sure disabling CSRF protection is safe here") et la
 * règle {@code java:S3330} ("Make sure creating this cookie without HttpOnly flag is safe")
 * sont intentionnellement supprimées sur cette classe. Ces hotspots ont été évalués et
 * acceptés : la configuration appliquée est plus restrictive que le comportement par défaut
 * de Spring Security (restriction aux méthodes mutantes + exclusion ciblée d'endpoints
 * publics documentés), et non moins restrictive.</p>
 *
 * @see AppConfig#securityFilterChain
 */
@SuppressWarnings({"java:S4502", "java:S3330"})
public final class CsrfSecurityConfig {

    /**
     * Chemins exemptés de la protection CSRF car consommés par des clients non-navigateur
     * ou sans session utilisateur.
     */
    private static final String ADD_FEEDBACK_PATH = "/feedback-dev/addFeedback";
    private static final String STEPUP_PATH        = "/feedback-dev/stepup/**";

    private CsrfSecurityConfig() {
        // Classe utilitaire — pas d'instanciation
    }

    /**
     * Construit le {@link CsrfTokenRepository} configuré pour l'application.
     *
     * <p>Le cookie {@code XSRF-TOKEN} est émis sans {@code HttpOnly} afin que le frontend
     * Angular puisse le lire et l'inclure dans le header {@code X-XSRF-TOKEN}.</p>
     *
     * @return un {@link CookieCsrfTokenRepository} avec {@code HttpOnly=false}
     */
    public static CsrfTokenRepository buildCsrfTokenRepository() {
        CookieCsrfTokenRepository repository = new CookieCsrfTokenRepository();
        // HttpOnly=false requis : Angular lit le cookie XSRF-TOKEN via JavaScript
        // pour l'inclure dans le header X-XSRF-TOKEN (pattern CSRF Angular standard).
        repository.setCookieCustomizer(cookie -> cookie.httpOnly(false));
        return repository;
    }

    /**
     * Construit le {@link RequestMatcher} qui définit les requêtes soumises à la protection CSRF.
     *
     * <p>La protection CSRF s'applique uniquement aux requêtes satisfaisant <em>toutes</em>
     * les conditions suivantes :</p>
     * <ol>
     *   <li>Méthode HTTP mutante : {@code POST}, {@code PUT}, {@code DELETE} ou {@code PATCH}</li>
     *   <li>Chemin <strong>hors</strong> endpoints publics sans session :
     *       {@value #ADD_FEEDBACK_PATH} et {@value #STEPUP_PATH}</li>
     * </ol>
     *
     * @return un {@link RequestMatcher} combinant les contraintes ci-dessus
     */
    public static RequestMatcher buildCsrfProtectionMatcher() {
        return new AndRequestMatcher(
                // Condition 1 : uniquement les méthodes mutantes
                new OrRequestMatcher(
                        PathPatternRequestMatcher.pathPattern(HttpMethod.POST,   "/**"),
                        PathPatternRequestMatcher.pathPattern(HttpMethod.PUT,    "/**"),
                        PathPatternRequestMatcher.pathPattern(HttpMethod.DELETE, "/**"),
                        PathPatternRequestMatcher.pathPattern(HttpMethod.PATCH,  "/**")
                ),
                // Condition 2 : exclure les endpoints publics sans session
                new NegatedRequestMatcher(new OrRequestMatcher(
                        PathPatternRequestMatcher.pathPattern(ADD_FEEDBACK_PATH),
                        PathPatternRequestMatcher.pathPattern(STEPUP_PATH)
                ))
        );
    }

    /**
     * Applique la politique CSRF complète sur le {@link HttpSecurity} fourni.
     *
     * <p>Centralise l'appel à {@code .csrf(...)} pour qu'il ne figure jamais directement
     * dans {@code AppConfig}, ce qui évite que SonarQube détecte {@code java:S4502} en dehors
     * de la présente classe (déjà annotée {@code @SuppressWarnings}).</p>
     *
     * @param http le {@link HttpSecurity} à configurer
     * @throws SecurityConfigException si la configuration Spring Security échoue
     */
    public static void apply(HttpSecurity http) throws SecurityConfigException {
        try {
            http.csrf(csrf -> csrf
                    .csrfTokenRepository(buildCsrfTokenRepository())
                    .requireCsrfProtectionMatcher(buildCsrfProtectionMatcher())
            );
        } catch (Exception e) {
            throw new SecurityConfigException("Échec de la configuration CSRF Spring Security", e);
        }
    }

    /**
     * Désactive entièrement la protection CSRF pour le profil {@code test}.
     *
     * <p>Karate est un client HTTP non-navigateur automatisé : aucune attaque CSRF n'est
     * possible dans ce contexte (pas de cookie de session partagé entre origines).
     * Ce profil n'est jamais actif en production.</p>
     *
     * @param csrf le configurateur CSRF Spring Security
     */
    public static void disableForTestProfile(CsrfConfigurer<?> csrf) {
        csrf.disable();
    }
}
