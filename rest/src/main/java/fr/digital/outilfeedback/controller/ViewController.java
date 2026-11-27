package fr.bpce.digital.outilfeedback.controller;

import fr.bpce.digital.outilfeedback.service.FeedbackService;
import fr.bpce.digital.outilfeedback.service.UtilisateurService;
import fr.bpce.digital.outilfeedback.dto.FeedbackDTO;
import fr.bpce.digital.outilfeedback.dto.AverageDTO;
import fr.bpce.digital.outilfeedback.dto.NbFeedbackDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.stereotype.Controller;

import java.util.List;
import java.security.Principal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Contrôleur MVC gérant le rendu des pages web de l'application.
 *
 * <p>Expose les endpoints {@code GET} permettant d'afficher les vues Thymeleaf suivantes :</p>
 * <ul>
 *   <li>{@code /feedback/dashboard} — tableau de bord principal avec les statistiques de feedback</li>
 *   <li>{@code /feedback/utilisateurs/all} — liste de tous les utilisateurs du système</li>
 *   <li>{@code /feedback/feedback/all} — liste complète des feedbacks/commentaires</li>
 *   <li>{@code /feedback/utilisateurs/change-code} — fragment modal de changement de code utilisateur</li>
 * </ul>
 *
 * <p>Toutes les routes sont préfixées par {@code /feedback}.
 * Ce contrôleur ne retourne pas de données JSON mais des noms logiques de vues
 * (ou des fragments Thymeleaf) que le moteur de rendu résout en fichiers HTML.</p>
 *
 * @see FeedbackService
 * @see UtilisateurService
 */
@Controller
@RequestMapping( path = {"/feedback-dev"} )
public class ViewController {

    private FeedbackService service;

    private UtilisateurService utilisateurService;

    private static final String CHANGE_CODE_MODAL_FRAGMENT = "change-code :: modal-content";

    /**
     * Construit le contrôleur avec les services métier nécessaires au rendu des vues.
     *
     * @param service             le service de gestion des feedbacks
     * @param utilisateurService  le service de gestion des utilisateurs
     */
    @Autowired
    public ViewController(FeedbackService service, UtilisateurService utilisateurService) {
        this.service = service;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Affiche le tableau de bord principal de l'application.
     *
     * <p>Répond aux requêtes {@code GET /feedback/dashboard}.
     * Alimente le modèle avec les attributs suivants :</p>
     * <ul>
     *   <li>{@code noteLibAverage} — moyennes des notes composants triées par date</li>
     *   <li>{@code noteDocAverage} — moyennes des notes documentation triées par date</li>
     *   <li>{@code nbAvis} — nombre de feedbacks agrégés par mois</li>
     *   <li>{@code commentaire} — liste complète des feedbacks</li>
     * </ul>
     *
     * @param model le modèle Spring MVC utilisé pour transmettre les données à la vue
     * @return le nom logique de la vue Thymeleaf à rendre ({@code "index"})
     */
    @Operation(
        summary = "Afficher le tableau de bord principal",
        description = "Retourne la page HTML du tableau de bord qui affiche les visualisations des données de feedback.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Page HTML du tableau de bord.",
                content = @Content(mediaType = "text/html")
            )
        }
    )
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        List<AverageDTO> noteLibAverage = service.getNoteLibAverageSortByDate();
        List<AverageDTO> noteDocAverage = service.getNoteDocAverageSortByDate();
        List<NbFeedbackDTO> nbAvis = service.getNbFeedbackByMonth();
        List<FeedbackDTO> commentaire = service.findAll();
        model.addAttribute("noteLibAverage", noteLibAverage);
        model.addAttribute("noteDocAverage", noteDocAverage);
        model.addAttribute("nbAvis", nbAvis);
        model.addAttribute("commentaire", commentaire);
        return "index";
    }

    /**
     * Affiche la page de gestion des utilisateurs.
     *
     * <p>Répond aux requêtes {@code GET /feedback/utilisateurs/all}.
     * Alimente le modèle avec les attributs suivants :</p>
     * <ul>
     *   <li>{@code utilisateurs} — liste de tous les {@link UtilisateurDTO} enregistrés</li>
     *   <li>{@code currentUsername} — nom de l'utilisateur connecté, ou {@code null} si non disponible</li>
     * </ul>
     *
     * @param model     le modèle Spring MVC utilisé pour transmettre les données à la vue
     * @param principal le principal de l'utilisateur connecté ; peut être {@code null}
     * @return le nom logique de la vue Thymeleaf à rendre ({@code "utilisateurs"})
     */
    @Operation(
        summary = "Afficher la page de gestion des utilisateurs",
        description = "Retourne la page HTML qui affiche la liste de tous les utilisateurs du système.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Page HTML de gestion des utilisateurs.",
                content = @Content(mediaType = "text/html")
            )
        }
    )
    @GetMapping("/utilisateurs/all")
    public String showUsers(Model model, Principal principal) {
        List<UtilisateurDTO> utilisateurs = utilisateurService.findAll();
        model.addAttribute("utilisateurs", utilisateurs);

        String currentUsername = (principal != null) ? principal.getName() : null;
        model.addAttribute("currentUsername", currentUsername);

        return "utilisateurs";
    }

    /**
     * Affiche la page listant l'ensemble des feedbacks utilisateurs.
     *
     * <p>Répond aux requêtes {@code GET /feedback/feedback/all}.
     * Alimente le modèle avec l'attribut suivant :</p>
     * <ul>
     *   <li>{@code commentaire} — liste complète des {@link FeedbackDTO} enregistrés</li>
     * </ul>
     *
     * @param model le modèle Spring MVC utilisé pour transmettre les données à la vue
     * @return le nom logique de la vue Thymeleaf à rendre ({@code "avis"})
     */
    @GetMapping("/feedback/all")
    public String showAllFeedback(Model model) {
        List<FeedbackDTO> commentaire = service.findAll();
        model.addAttribute("commentaire", commentaire);
        return "avis";
    }

    /**
     * Affiche le fragment modal de changement de code d'un utilisateur.
     *
     * <p>Répond aux requêtes {@code GET /feedback/utilisateurs/change-code?id={id}}.
     * Effectue les vérifications de sécurité suivantes avant de rendre le fragment :</p>
     * <ul>
     *   <li>Un utilisateur avec le rôle {@code ROLE_ADMIN} peut accéder à n'importe quel compte</li>
     *   <li>Un utilisateur non administrateur ne peut accéder qu'à son propre compte
     *       (comparaison du nom d'utilisateur courant avec celui de l'utilisateur cible)</li>
     * </ul>
     *
     * <p>En cas de succès, le modèle est alimenté avec :</p>
     * <ul>
     *   <li>{@code userId} — identifiant de l'utilisateur concerné</li>
     *   <li>{@code username} — nom d'utilisateur de l'utilisateur concerné</li>
     * </ul>
     *
     * <p>En cas d'accès refusé ou d'exception, l'attribut {@code error} est ajouté au modèle
     * et le fragment {@code error :: modal-content} est retourné à la place.</p>
     *
     * @param id             l'identifiant de l'utilisateur dont le code doit être modifié
     * @param model          le modèle Spring MVC utilisé pour transmettre les attributs à la vue
     * @param authentication l'objet d'authentification de l'utilisateur courant,
     *                       utilisé pour vérifier les droits d'accès
     * @return le fragment Thymeleaf {@code "change-code :: modal-content"} en cas de succès,
     *         ou {@code "error :: modal-content"} en cas d'accès refusé ou d'erreur
     */
    @GetMapping("/utilisateurs/change-code")
    public String showChangePasswordModal(@RequestParam Integer id, Model model, Authentication authentication) {
        try {
            // Vérifications de sécurité
            String currentUsername = authentication.getName();
            UtilisateurDTO user = utilisateurService.findById(id);

            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

            if (!isAdmin && !currentUsername.equals(user.getUsername())) {
                model.addAttribute("error", "Accès refusé.");
                return "error :: modal-content"; // Vue différente pour les erreurs
            }

            model.addAttribute("userId", id);
            model.addAttribute("username", user.getUsername());

            return CHANGE_CODE_MODAL_FRAGMENT;

        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors du chargement du formulaire.");
            return "error :: modal-content"; // Vue différente pour les exceptions
        }
    }
}
