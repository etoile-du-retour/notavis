package fr.bpce.digital.outilfeedback.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre HTTP appliquant les en-têtes de sécurité sur chaque réponse.
 *
 * <p>Étend {@link OncePerRequestFilter} pour garantir une exécution unique par requête.
 * Les en-têtes suivants sont systématiquement ajoutés à chaque réponse :</p>
 * <ul>
 *   <li>{@code Content-Security-Policy} — restreint les sources de contenu autorisées
 *       afin de prévenir les attaques XSS et l'injection de contenu malveillant</li>
 *   <li>{@code X-Frame-Options: DENY} — interdit l'intégration dans des iframes
 *       (protection contre le clickjacking)</li>
 *   <li>{@code X-Content-Type-Options: nosniff} — empêche le MIME sniffing</li>
 *   <li>{@code X-XSS-Protection: 1; mode=block} — active la protection XSS du navigateur</li>
 *   <li>{@code Referrer-Policy: strict-origin-when-cross-origin} — contrôle les informations
 *       de référence transmises lors des navigations cross-origin</li>
 *   <li>{@code Strict-Transport-Security} — force l'utilisation de HTTPS (HSTS)</li>
 * </ul>
 *
 * @see OncePerRequestFilter
 */
public class SecurityPolicyFilter extends OncePerRequestFilter {

    /**
     * Ajoute les en-têtes de sécurité à la réponse HTTP, puis transmet la requête
     * au filtre suivant dans la chaîne.
     *
     * <p>La politique CSP appliquée autorise les sources suivantes :</p>
     * <ul>
     *   <li>{@code default-src 'self'} — toutes les ressources limitées à l'origine courante par défaut</li>
     *   <li>{@code script-src 'self' 'unsafe-inline'} — scripts de l'origine et inline autorisés</li>
     *   <li>{@code style-src 'self' 'unsafe-inline'} — styles de l'origine et inline autorisés</li>
     *   <li>{@code img-src 'self' data: https:} — images de l'origine, data URIs et HTTPS</li>
     *   <li>{@code font-src 'self'} — polices limitées à l'origine</li>
     *   <li>{@code connect-src 'self'} — connexions réseau limitées à l'origine</li>
     *   <li>{@code media-src 'self'} — médias limités à l'origine</li>
     *   <li>{@code object-src 'none'} — plugins et objets intégrés interdits</li>
     *   <li>{@code frame-src 'self'} — iframes limitées à l'origine</li>
     * </ul>
     *
     * @param request     la requête HTTP entrante
     * @param response    la réponse HTTP dans laquelle les en-têtes sont injectés
     * @param filterChain la chaîne de filtres à invoquer après l'ajout des en-têtes
     * @throws ServletException si une erreur servlet survient lors du traitement
     * @throws IOException      si une erreur d'E/S survient lors du traitement
     */
    @Override
    public void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Définit l'en-tête Content Security Policy pour la réponse
        response.setHeader("Content-Security-Policy",
                           "default-src 'self'; " +
                           "script-src 'self' 'unsafe-inline'; " +
                           "style-src 'self' 'unsafe-inline'; " +
                           "img-src 'self' data: https:; " +
                           "font-src 'self'; " +
                           "connect-src 'self'; " +
                           "media-src 'self'; " +
                           "object-src 'none'; " +
                           "frame-src 'self'");

        // Autres headers de sécurité
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-XSS-Protection", "1; mode=block");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");

        // Passe la requête et la réponse au filtre suivant dans la chaîne
        filterChain.doFilter(request, response);
    }
}
