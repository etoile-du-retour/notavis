package fr.bpce.digital.outilfeedback.config.security;

import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;
import fr.bpce.digital.outilfeedback.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Gestionnaire personnalisé de succès d'authentification Spring Security.
 *
 * <p>Implémente {@link AuthenticationSuccessHandler} pour effectuer une redirection
 * conditionnelle après une connexion réussie, selon l'état du compte utilisateur :</p>
 * <ul>
 *   <li>{@code mustChangeCode = true} — redirection vers la page de changement de code
 *       ({@value #CHANGE_PASSWORD_URL})</li>
 *   <li>{@code mustChangeCode = false} ou utilisateur introuvable — redirection vers le
 *       tableau de bord ({@value #DEFAULT_SUCCESS_URL})</li>
 *   <li>Erreur technique — fallback vers {@value #DEFAULT_SUCCESS_URL} avec un avertissement
 *       en session ({@code authWarning})</li>
 * </ul>
 *
 * @see AuthenticationSuccessHandler
 * @see UtilisateurService
 * @since 1.0
 */
@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    /**
     * URL de redirection par défaut après une connexion réussie.
     * Pointe vers le tableau de bord principal de l'application.
     */
    private static final String DEFAULT_SUCCESS_URL = "/feedback-dev/dashboard";

    /**
     * URL de redirection vers la page de changement de code obligatoire.
     * Utilisée lorsque le flag {@code mustChangeCode} de l'utilisateur est à {@code true}.
     */
    private static final String CHANGE_PASSWORD_URL = "/feedback-dev/change-code-first-login";

    /**
     * Service de gestion des utilisateurs.
     * <p>
     * Cette dépendance permet d'accéder aux informations des utilisateurs
     * pour vérifier leur état et appliquer les politiques de sécurité
     * appropriées après l'authentification.
     * </p>
     */
    @Autowired
    private UtilisateurService utilisateurService;

    /**
     * Construit le handler avec le service de gestion des utilisateurs.
     *
     * <p>L'annotation {@link Lazy} est utilisée pour résoudre les dépendances circulaires
     * potentielles entre les composants Spring Security et les services métier.</p>
     *
     * @param utilisateurService le service utilisé pour récupérer les informations utilisateur
     *                           après authentification, injecté en chargement paresseux
     */
    @Autowired
    public CustomAuthenticationSuccessHandler(@Lazy UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * Appelé automatiquement par Spring Security après une authentification réussie.
     *
     * <p>Détermine l'URL de redirection en fonction de l'état du compte utilisateur :</p>
     * <ol>
     *   <li>Extraction du nom d'utilisateur depuis {@link Authentication#getName()}</li>
     *   <li>Récupération du {@link UtilisateurDTO} via {@link UtilisateurService#findByUsername(String)}</li>
     *   <li>Si {@code mustChangeCode = true} : redirection vers {@value #CHANGE_PASSWORD_URL}</li>
     *   <li>Sinon (ou si l'utilisateur est {@code null}) : redirection vers {@value #DEFAULT_SUCCESS_URL}</li>
     *   <li>En cas d'exception : redirection vers {@value #DEFAULT_SUCCESS_URL} avec un attribut
     *       de session {@code authWarning} informant l'utilisateur du problème</li>
     * </ol>
     *
     * @param request        la requête HTTP ayant déclenché l'authentification
     * @param response       la réponse HTTP utilisée pour effectuer la redirection
     * @param authentication l'objet d'authentification contenant le nom de l'utilisateur connecté
     * @throws IOException si une erreur survient lors de l'appel à
     *                     {@link HttpServletResponse#sendRedirect(String)}
     * @see UtilisateurService#findByUsername(String)
     * @see HttpServletResponse#sendRedirect(String)
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        String username = authentication.getName();
        String targetUrl = DEFAULT_SUCCESS_URL; // URL de redirection par défaut

        try {
            UtilisateurDTO utilisateur = utilisateurService.findByUsername(username);

            // Si l'utilisateur doit changer son mot de passe
            if (utilisateur != null && Boolean.TRUE.equals(utilisateur.isMustChangeCode())) {
                // Redirection directe vers la page de changement de mot de passe
                targetUrl = CHANGE_PASSWORD_URL;
            }
        } catch (Exception e) {
            // En cas d'erreur technique, on avertit l'utilisateur via un attribut de session
            // sans bloquer la connexion : il est redirigé vers le dashboard avec un message d'avertissement.
            request.getSession().setAttribute(
                    "authWarning",
                    "Un problème est survenu lors du chargement de votre profil. "
                    + "Vous êtes connecté, mais certaines fonctionnalités peuvent être indisponibles."
            );
        }

        response.sendRedirect(targetUrl);
    }
}
