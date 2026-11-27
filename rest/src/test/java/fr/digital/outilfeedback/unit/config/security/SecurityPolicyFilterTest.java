package fr.bpce.digital.outilfeedback.unit.config.security;

import fr.bpce.digital.outilfeedback.config.security.SecurityPolicyFilter;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Tests unitaires pour {@link SecurityPolicyFilter}.
 *
 * <p>Vérifie que le filtre ajoute correctement les en-têtes de sécurité HTTP
 * sur chaque réponse et transmet la requête à la chaîne de filtres :</p>
 * <ul>
 *   <li>{@code Content-Security-Policy} — protection XSS et injection de contenu</li>
 *   <li>{@code X-Frame-Options: DENY} — protection contre le clickjacking</li>
 *   <li>{@code X-Content-Type-Options: nosniff} — prévention du MIME sniffing</li>
 *   <li>{@code X-XSS-Protection: 1; mode=block} — protection XSS navigateur</li>
 *   <li>{@code Referrer-Policy} — contrôle des informations de référent</li>
 *   <li>{@code Strict-Transport-Security} — forçage HTTPS (HSTS)</li>
 * </ul>
 *
 * <p>Les collaborateurs ({@link HttpServletRequest}, {@link HttpServletResponse},
 * {@link FilterChain}) sont mockés manuellement via Mockito.</p>
 *
 * @see SecurityPolicyFilter
 * @since 1.0
 */
class SecurityPolicyFilterTest {

    /** Instance du filtre sous test, recréée avant chaque test pour garantir l'isolation. */
    private SecurityPolicyFilter securityPolicyFilter;

    /** Mock de {@link HttpServletRequest} requis par la signature de {@code doFilterInternal}. */
    private HttpServletRequest request;

    /** Mock de {@link HttpServletResponse} utilisé pour vérifier les en-têtes ajoutés. */
    private HttpServletResponse response;

    /** Mock de {@link FilterChain} utilisé pour vérifier la transmission de la requête. */
    private FilterChain filterChain;

    /**
     * Initialise une nouvelle instance de {@link SecurityPolicyFilter} et des mocks
     * frais avant chaque test.
     */
    @BeforeEach
    void setUp() {
        securityPolicyFilter = new SecurityPolicyFilter();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        filterChain = mock(FilterChain.class);
    }

    /**
     * Vérifie que l'en-tête {@code Content-Security-Policy} est ajouté
     * avec la politique complète attendue (9 directives).
     *
     * @throws ServletException si une erreur servlet survient lors du filtrage
     * @throws IOException      si une erreur d'E/S survient lors du filtrage
     */
    @Test
    void testDoFilterInternalAddsCSPHeader() throws ServletException, IOException {
        // Exécute le filtre
        securityPolicyFilter.doFilterInternal(request, response, filterChain);

        // Vérifie que l'en-tête Content-Security-Policy a été ajouté avec la politique exacte
        verify(response).setHeader("Content-Security-Policy",
                                   "default-src 'self'; " +
                                   "script-src 'self' 'unsafe-inline'; " +
                                   "style-src 'self' 'unsafe-inline'; " +
                                   "img-src 'self' data: https:; " +
                                   "font-src 'self'; " +
                                   "connect-src 'self'; " +
                                   "media-src 'self'; " +
                                   "object-src 'none'; " +
                                   "frame-src 'self'");
    }

    /**
     * Vérifie que l'en-tête {@code X-Frame-Options: DENY} est ajouté
     * (protection contre le clickjacking).
     *
     * @throws ServletException si une erreur servlet survient lors du filtrage
     * @throws IOException      si une erreur d'E/S survient lors du filtrage
     */
    @Test
    void testDoFilterInternalAddsXFrameOptionsHeader() throws ServletException, IOException {
        // Exécute le filtre
        securityPolicyFilter.doFilterInternal(request, response, filterChain);

        // Vérifie que l'en-tête X-Frame-Options a été ajouté
        verify(response).setHeader("X-Frame-Options", "DENY");
    }

    /**
     * Vérifie que l'en-tête {@code X-Content-Type-Options: nosniff} est ajouté
     * (prévention du MIME sniffing).
     *
     * @throws ServletException si une erreur servlet survient lors du filtrage
     * @throws IOException      si une erreur d'E/S survient lors du filtrage
     */
    @Test
    void testDoFilterInternalAddsXContentTypeOptionsHeader() throws ServletException, IOException {
        // Exécute le filtre
        securityPolicyFilter.doFilterInternal(request, response, filterChain);

        // Vérifie que l'en-tête X-Content-Type-Options a été ajouté
        verify(response).setHeader("X-Content-Type-Options", "nosniff");
    }

    /**
     * Vérifie que l'en-tête {@code X-XSS-Protection: 1; mode=block} est ajouté
     * (activation de la protection XSS navigateur en mode blocage).
     *
     * @throws ServletException si une erreur servlet survient lors du filtrage
     * @throws IOException      si une erreur d'E/S survient lors du filtrage
     */
    @Test
    void testDoFilterInternalAddsXXSSProtectionHeader() throws ServletException, IOException {
        // Exécute le filtre
        securityPolicyFilter.doFilterInternal(request, response, filterChain);

        // Vérifie que l'en-tête X-XSS-Protection a été ajouté
        verify(response).setHeader("X-XSS-Protection", "1; mode=block");
    }

    /**
     * Vérifie que l'en-tête {@code Referrer-Policy: strict-origin-when-cross-origin}
     * est ajouté (contrôle des informations de référent cross-origin).
     *
     * @throws ServletException si une erreur servlet survient lors du filtrage
     * @throws IOException      si une erreur d'E/S survient lors du filtrage
     */
    @Test
    void testDoFilterInternalAddsReferrerPolicyHeader() throws ServletException, IOException {
        // Exécute le filtre
        securityPolicyFilter.doFilterInternal(request, response, filterChain);

        // Vérifie que l'en-tête Referrer-Policy a été ajouté
        verify(response).setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
    }

    /**
     * Vérifie que l'en-tête {@code Strict-Transport-Security: max-age=31536000; includeSubDomains}
     * est ajouté (forçage HTTPS pendant 1 an, sous-domaines inclus).
     *
     * @throws ServletException si une erreur servlet survient lors du filtrage
     * @throws IOException      si une erreur d'E/S survient lors du filtrage
     */
    @Test
    void testDoFilterInternalAddsStrictTransportSecurityHeader() throws ServletException, IOException {
        // Exécute le filtre
        securityPolicyFilter.doFilterInternal(request, response, filterChain);

        // Vérifie que l'en-tête Strict-Transport-Security a été ajouté
        verify(response).setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
    }

    /**
     * Vérifie que {@link FilterChain#doFilter} est appelé après l'ajout des en-têtes,
     * garantissant que le filtre ne bloque pas la chaîne de traitement.
     *
     * @throws ServletException si une erreur servlet survient lors du filtrage
     * @throws IOException      si une erreur d'E/S survient lors du filtrage
     */
    @Test
    void testDoFilterInternalCallsFilterChain() throws ServletException, IOException {
        // Exécute le filtre
        securityPolicyFilter.doFilterInternal(request, response, filterChain);

        // Vérifie que la chaîne de filtres a été appelée
        verify(filterChain).doFilter(request, response);
    }

    /**
     * Vérifie en une seule exécution que les 6 en-têtes de sécurité sont tous ajoutés
     * et que la chaîne de filtres est bien invoquée.
     *
     * @throws ServletException si une erreur servlet survient lors du filtrage
     * @throws IOException      si une erreur d'E/S survient lors du filtrage
     */
    @Test
    void testDoFilterInternalAddsAllSecurityHeaders() throws ServletException, IOException {
        // Exécute le filtre
        securityPolicyFilter.doFilterInternal(request, response, filterChain);

        // Vérifie que tous les en-têtes de sécurité ont été ajoutés
        verify(response).setHeader("Content-Security-Policy",
                                   "default-src 'self'; " +
                                   "script-src 'self' 'unsafe-inline'; " +
                                   "style-src 'self' 'unsafe-inline'; " +
                                   "img-src 'self' data: https:; " +
                                   "font-src 'self'; " +
                                   "connect-src 'self'; " +
                                   "media-src 'self'; " +
                                   "object-src 'none'; " +
                                   "frame-src 'self'");
        verify(response).setHeader("X-Frame-Options", "DENY");
        verify(response).setHeader("X-Content-Type-Options", "nosniff");
        verify(response).setHeader("X-XSS-Protection", "1; mode=block");
        verify(response).setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        verify(response).setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");

        // Vérifie que la chaîne continue
        verify(filterChain).doFilter(request, response);
    }
}
