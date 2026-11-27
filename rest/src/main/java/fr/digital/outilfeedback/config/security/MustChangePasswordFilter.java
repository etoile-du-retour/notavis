package fr.bpce.digital.outilfeedback.config.security;

import fr.bpce.digital.outilfeedback.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filtre de sécurité appliquant la politique de changement de code obligatoire.
 *
 * <p>Intercepte toutes les requêtes HTTP des utilisateurs authentifiés et vérifie
 * le flag {@code mustChangeCode} via {@link UtilisateurService#mustChangeCodeByUsername(String)}.
 * Si le changement est requis et que le chemin demandé n'est pas dans la liste blanche,
 * le filtre applique la politique suivante :</p>
 * <ul>
 *   <li><strong>GET</strong> — redirection vers {@code /feedback/utilisateurs/change-code-first-login}</li>
 *   <li><strong>POST / PUT / DELETE</strong> — réponse {@code 403 Forbidden} avec corps JSON
 *       contenant les clés {@code error} et {@code redirectTo}</li>
 *   <li><strong>Chemin autorisé</strong> — la requête est transmise normalement à la chaîne</li>
 * </ul>
 *
 * <p>L'en-tête {@code Strict-Transport-Security} est ajouté systématiquement
 * lorsqu'un blocage est appliqué. Ce filtre doit être positionné après les filtres
 * d'authentification Spring Security afin d'avoir accès au {@link SecurityContextHolder}.</p>
 *
 * @see Filter
 * @see UtilisateurService
 * @see #isAllowedPath(String, String)
 * @since 1.0
 */
@Component
public class MustChangePasswordFilter implements Filter {

    /** Service utilisé pour vérifier le flag {@code mustChangeCode} de l'utilisateur authentifié. */
    private UtilisateurService utilisateurService;

    /**
     * Construit le filtre avec le service de gestion des utilisateurs.
     *
     * @param utilisateurService le service permettant de vérifier l'état {@code mustChangeCode}
     */
    @Autowired
    public MustChangePasswordFilter(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * Point d'entrée du filtre, appelé pour chaque requête HTTP.
     *
     * <p>Applique la politique de changement de code obligatoire selon l'algorithme suivant :</p>
     * <ol>
     *   <li>Si l'utilisateur n'est pas authentifié (ou est {@code anonymousUser}),
     *       la requête est transmise directement à la chaîne sans traitement</li>
     *   <li>Le flag {@code mustChangeCode} est consulté via
     *       {@link UtilisateurService#mustChangeCodeByUsername(String)}</li>
     *   <li>Si le chemin est dans la liste blanche ({@link #isAllowedPath(String, String)}),
     *       la requête est transmise normalement</li>
     *   <li>Sinon, l'en-tête {@code Strict-Transport-Security} est ajouté et :
     *     <ul>
     *       <li>{@code GET} — redirection vers {@code /feedback/utilisateurs/change-code-first-login}</li>
     *       <li>Autres méthodes — réponse {@code 403 Forbidden} avec corps JSON
     *           ({@code error} + {@code redirectTo})</li>
     *     </ul>
     *   </li>
     * </ol>
     *
     * @param request  la requête entrante
     * @param response la réponse HTTP utilisée pour la redirection ou l'écriture de l'erreur
     * @param chain    la chaîne de filtres à invoquer si la requête est autorisée
     * @throws IOException      si une erreur d'E/S survient lors de la redirection ou de l'écriture
     * @throws ServletException si une erreur servlet survient lors du traitement
     * @see #isAllowedPath(String, String)
     * @see UtilisateurService#mustChangeCodeByUsername(String)
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            String username = auth.getName();
            boolean mustChangeCode = utilisateurService.mustChangeCodeByUsername(username);

            String requestURI = httpRequest.getRequestURI();
            String method = httpRequest.getMethod();

            // Si l'utilisateur doit changer son code et n'est pas sur les pages autorisées
            if (mustChangeCode && !isAllowedPath(requestURI, method)) {
                httpResponse.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
                // Éviter les redirections infinies : ne rediriger que les requêtes GET
                if ("GET".equals(method)) {
                    httpResponse.sendRedirect("/feedback-dev/utilisateurs/change-code-first-login");
                    return;
                } else {
                    // Pour les autres méthodes (PUT, POST), retourner une erreur 403
                    httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    httpResponse.setContentType("application/json");
                    httpResponse.setCharacterEncoding("UTF-8");

                    String jsonResponse = "{\"error\":\"Vous devez changer votre code\",\"redirectTo\":\"/feedback-dev/utilisateurs/change-code-first-login\"}";

                    httpResponse.getWriter().write(jsonResponse);
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }

    /**
     * Détermine si un chemin est autorisé même lorsque {@code mustChangeCode} est à {@code true}.
     *
     * <p>Implémente une liste blanche par approche restrictive : seuls les chemins
     * explicitement répertoriés ci-dessous sont accessibles sans restriction.
     * Tout nouveau chemin doit être évalué consciemment avant d'être ajouté.</p>
     *
     * <p>Catégories de chemins autorisés :</p>
     * <ul>
     *   <li><strong>Ressources statiques</strong> — chemins contenant {@code /resources/}</li>
     *   <li><strong>Authentification</strong> — chemins contenant {@code /login} ou {@code /logout}</li>
     *   <li><strong>Système</strong> — {@code /error} et {@code /favicon.ico}</li>
     *   <li><strong>Changement de code</strong> — chemins contenant {@code /change-code}
     *       ou {@code /change-code-first-login}</li>
     *   <li><strong>Statut du code</strong> — chemins contenant
     *       {@code /utilisateurs/current/must-change-code}</li>
     *   <li><strong>Mise à jour administrative</strong> — {@code PUT} sur les URLs
     *       correspondant au pattern {@code /utilisateurs/{id}/code}</li>
     * </ul>
     *
     * @param path   l'URI de la requête à évaluer (ex. {@code /feedback/dashboard})
     * @param method la méthode HTTP de la requête ({@code GET}, {@code POST}, {@code PUT}, etc.)
     * @return {@code true} si le chemin est autorisé sans restriction,
     *         {@code false} si l'accès doit être bloqué ou redirigé
     */
    private boolean isAllowedPath(String path, String method) {
        // Ressources statiques et pages système
        // Pages de changement de code (toutes variantes)
        // Endpoints API pour le changement de code
        // Endpoint API spécifique pour la mise à jour administrative (PUT uniquement)
        return path.contains("/resources/") ||
               path.contains("/login") ||
               path.contains("/logout") ||
               path.equals("/error") ||
               path.equals("/favicon.ico") ||
               path.contains("/change-code-first-login") ||
               path.equals("/feedback-dev/utilisateurs/change-code-first-login") ||
               path.contains("/change-code") ||
               path.contains("/utilisateurs/change-code") ||
               path.contains("/utilisateurs/current/must-change-code") ||
               (path.matches(".*/utilisateurs/\\d+/code") && "PUT".equals(method));
    }
}
