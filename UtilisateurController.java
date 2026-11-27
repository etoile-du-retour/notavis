package fr.bpce.digital.outilfeedback.controller;

import fr.bpce.digital.outilfeedback.config.UtilisateurProperties;
import fr.bpce.digital.outilfeedback.dto.ChangePasswordFormDTO;
import fr.bpce.digital.outilfeedback.dto.PasswordChangeRequestDTO;
import fr.bpce.digital.outilfeedback.dto.PasswordFormDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurAuthDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurCreationDTO;
import fr.bpce.digital.outilfeedback.dto.UpdatePasswordRequestDTO;
import fr.bpce.digital.outilfeedback.service.UtilisateurService;
import fr.bpce.digital.outilfeedback.api.UtilisateurApi;
import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;
import fr.bpce.digital.outilfeedback.exception.UtilisateurCreationException;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Contrôleur REST pour la gestion des utilisateurs.
 *
 * <p>Expose les endpoints HTTP permettant :</p>
 * <ul>
 *   <li>La récupération de l'ensemble des utilisateurs enregistrés</li>
 *   <li>La création d'un nouvel utilisateur</li>
 *   <li>L'authentification par nom d'utilisateur et code</li>
 *   <li>La mise à jour du code d'un utilisateur (par lui-même ou un administrateur)</li>
 *   <li>La vérification et le forçage du statut {@code mustChangeCode}</li>
 *   <li>Le changement de code lors de la première connexion, via formulaire HTML ou API REST</li>
 * </ul>
 *
 * <p>Toutes les routes sont préfixées par {@code /feedback/utilisateurs}.
 * Les codes sont systématiquement manipulés sous forme de {@code char[]} et effacés
 * de la mémoire après utilisation via {@link #clearChars(char[]...)} pour limiter leur exposition.</p>
 *
 * <p>L'unique {@link InitBinder} configuré restreint les champs autorisés sur les formulaires
 * de changement de code ({@code changePasswordFormDTO}, {@code passwordFormDTO}, {@code formDTO})
 * afin de prévenir la manipulation de champs non attendus (mass assignment).</p>
 *
 * <p>Les méthodes utilitaires privées {@link #checkAuthentication(Authentication)},
 * {@link #isAdmin(Authentication)} et {@link #buildResponse(boolean, String)} centralisent
 * les vérifications et constructions de réponses répétitives.</p>
 *
 * @see UtilisateurService
 * @see UtilisateurApi
 */
@RestController
@RequestMapping("/feedback-dev/utilisateurs")
public class UtilisateurController implements UtilisateurApi {

    private static final String NEW_CODE_FIELD = "newCode";

    private static final String CONFIRM_CODE_FIELD = "confirmCode";

    private static final String MESSAGE_KEY = "message";

    private static final String SUCCESS_KEY = "success";

    private static final String ERROR_KEY = "error";

    private static final String REDIRECT_TO = "redirectTo";

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private static final Logger log = LoggerFactory.getLogger(UtilisateurController.class);

    private final UtilisateurService utilisateurService;

    private final UtilisateurProperties utilisateurProperties;
    /**
     * Construit le contrôleur avec le service métier de gestion des utilisateurs
     * et le chemin de redirection configuré pour le changement de code à la première connexion.
     *
     * @param service                  le service délégant les opérations métier sur les utilisateurs
     * @param utilisateurProperties le chemin de redirection vers la page de changement de code,
     *                                 injecté depuis la propriété {@code app.utilisateur.change-code-first-login-path}
     */
    @Autowired
    public UtilisateurController(UtilisateurService service,
                                 UtilisateurProperties utilisateurProperties) {
        this.utilisateurService = service;
        this.utilisateurProperties = utilisateurProperties;
    }

    // =========================================================================
    // Configuration des binders
    // =========================================================================
    /**
     * Restreint les champs autorisés pour la liaison des formulaires de changement de code.
     *
     * <p>S'applique aux modèles {@code changePasswordFormDTO}, {@code passwordFormDTO} et {@code formDTO}.
     * Seuls les champs {@code newCode} et {@code confirmCode} sont acceptés,
     * afin de prévenir toute injection de champs non attendus (mass assignment).</p>
     *
     * @param binder le {@link WebDataBinder} à configurer
     */
    @InitBinder({"changePasswordFormDTO", "passwordFormDTO", "formDTO"})
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields(NEW_CODE_FIELD, CONFIRM_CODE_FIELD);
    }

    // =========================================================================
    // Endpoints publics
    // =========================================================================
    /**
     * Récupère l'ensemble des utilisateurs enregistrés.
     *
     * <p>Implémente {@link UtilisateurApi#findAll()} et délègue l'appel à
     * {@link UtilisateurService#findAll()}.</p>
     *
     * @return la liste de tous les {@link UtilisateurDTO} disponibles ;
     *         une liste vide si aucun utilisateur n'est enregistré
     */
    @Override
    public List<UtilisateurDTO> findAll() {
        return utilisateurService.findAll();
    }
    /**
     * Enregistre un nouvel utilisateur.
     *
     * <p>Reçoit un {@link UtilisateurCreationDTO} validé dans le corps de la requête et délègue
     * la persistance à {@link UtilisateurService#saveUser(UtilisateurCreationDTO)}.</p>
     *
     * @param creationDTO les données de l'utilisateur à créer, validées par {@link jakarta.validation.Valid} ;
     *                    {@code username} et {@code code} ne doivent pas être nuls
     * @return une {@link ResponseEntity} vide avec :
     *         <ul>
     *           <li>{@code 201 Created} en cas de succès</li>
     *           <li>{@code 400 Bad Request} si les données sont invalides, nulles ou en cas de doublon</li>
     *           <li>{@code 500 Internal Server Error} pour toute autre erreur inattendue</li>
     *         </ul>
     */
    @Override
    public ResponseEntity<Void> saveUser(@RequestBody @Valid UtilisateurCreationDTO creationDTO) {
        if (creationDTO == null || creationDTO.getUsername() == null || creationDTO.getCode() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        try {
            utilisateurService.saveUser(creationDTO);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (UtilisateurCreationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Authentifie un utilisateur par son nom d'utilisateur et son code.
     *
     * <p>Effectue les validations défensives suivantes avant d'appeler le service :</p>
     * <ul>
     *   <li>Longueur du code limitée à 100 caractères</li>
     *   <li>Longueur du nom d'utilisateur limitée à 100 caractères</li>
     * </ul>
     *
     * <p>Le code est systématiquement effacé de la mémoire dans le bloc {@code finally} via
     * {@link UtilisateurAuthDTO#clearCode()}. En cas de succès, le champ {@code code} de
     * l'utilisateur retourné est mis à {@code null} avant sérialisation.</p>
     *
     * @param authDTO les identifiants de connexion, validés par {@link jakarta.validation.Valid}
     * @return une {@link ResponseEntity} contenant une map avec :
     *         <ul>
     *           <li>{@code 200 OK} et les données de l'utilisateur (code masqué) si l'authentification réussit</li>
     *           <li>{@code 400 Bad Request} si le code ou le nom d'utilisateur dépasse 100 caractères</li>
     *           <li>{@code 401 Unauthorized} si les identifiants sont incorrects</li>
     *           <li>{@code 500 Internal Server Error} en cas d'erreur inattendue</li>
     *         </ul>
     */
    @Override
    public ResponseEntity<Map<String, Object>> authenticateUser(@RequestBody @Valid UtilisateurAuthDTO authDTO) {
        try {
            if (authDTO.getCode() != null && authDTO.getCode().length > 100) {
                Map<String, Object> response = new HashMap<>();
                response.put(SUCCESS_KEY, false);
                response.put(MESSAGE_KEY, "Le code est trop long");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            if (authDTO.getUsername() != null && authDTO.getUsername().length() > 100) {
                Map<String, Object> response = new HashMap<>();
                response.put(SUCCESS_KEY, false);
                response.put(MESSAGE_KEY, "Le nom d'utilisateur est trop long");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            UtilisateurDTO authenticatedUser = utilisateurService.authenticateUser(authDTO.getUsername(), authDTO.getCode());

            if (authenticatedUser != null) {
                authenticatedUser.setCode(null);
                Map<String, Object> response = buildResponse(true, "Authentification reussie");
                response.put("utilisateur", authenticatedUser);
                return ResponseEntity.ok(response);
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(buildResponse(false, "Nom d'utilisateur ou code incorrect"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(buildResponse(false, "Erreur lors de l'authentification"));
        } finally {
            authDTO.clearCode();
        }
    }

    // =========================================================================
    // Endpoints authentifiés
    // =========================================================================
    /**
     * Met à jour le code d'un utilisateur identifié par son ID.
     *
     * <p>Reçoit le nouveau code via {@link UpdatePasswordRequestDTO}, le convertit en {@code char[]}
     * et délègue la mise à jour à {@link UtilisateurService#updateCode(Integer, char[])}.
     * Le tableau de caractères est systématiquement effacé de la mémoire dans le bloc {@code finally}
     * via {@link #clearChars(char[]...)}. En cas de succès, la réponse indique que
     * {@code mustChangeCode} est désormais {@code false} et suggère une redirection vers
     * {@code /feedback/}.</p>
     *
     * @param userId     l'identifiant de l'utilisateur dont le code doit être mis à jour
     * @param requestDTO le DTO contenant le nouveau code, validé par {@link jakarta.validation.Valid}
     * @return une {@link ResponseEntity} contenant une map avec :
     *         <ul>
     *           <li>{@code 200 OK} et {@code mustChangeCode: false} en cas de succès</li>
     *           <li>{@code 400 Bad Request} si l'utilisateur n'est pas trouvé ou les données sont invalides</li>
     *           <li>{@code 500 Internal Server Error} en cas d'erreur inattendue</li>
     *         </ul>
     */
    @Override
    @PutMapping("/{userId}/code")
    public ResponseEntity<Map<String, Object>> updateCode(
            @PathVariable Integer userId,
            @RequestBody @Valid UpdatePasswordRequestDTO requestDTO) {
        char[] newCodeChars = null;
        try {
            newCodeChars = requestDTO.getNewCode().toCharArray();
            utilisateurService.updateCode(userId, newCodeChars);

            Map<String, Object> response = buildResponse(true, "Code mis a jour avec succes");
            response.put("mustChangeCode", false);
            response.put(REDIRECT_TO, "/feedback/");
            return ResponseEntity.ok(response);

        } catch (UtilisateurCreationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(buildResponse(false, "Erreur lors de la mise à jour du code"));
        } finally {
            clearChars(newCodeChars);
        }
    }

    /**
     * Vérifie si l'utilisateur actuellement authentifié doit changer son code.
     *
     * <p>Récupère l'authentification depuis le {@link SecurityContextHolder} via
     * {@link #checkAuthentication(Authentication)} et appelle
     * {@link UtilisateurService#mustChangeCodeByUsername(String)} pour déterminer le statut.
     * Si un changement est requis, la réponse inclut une URL de redirection vers
     * {@code utilisateurProperties}.</p>
     *
     * @return une {@link ResponseEntity} contenant une map avec :
     *         <ul>
     *           <li>{@code 200 OK}, le statut {@code mustChangeCode} et le nom d'utilisateur en cas de succès</li>
     *           <li>{@code 401 Unauthorized} si l'utilisateur n'est pas authentifié</li>
     *           <li>{@code 500 Internal Server Error} en cas d'erreur inattendue</li>
     *         </ul>
     */
    @Override
    @Operation(summary = "Vérifier la nécessité de changer le code de l'utilisateur courant",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Statut de changement de code de l'utilisateur courant."),
                    @ApiResponse(responseCode = "401", description = "Utilisateur non authentifie."),
                    @ApiResponse(responseCode = "500", description = "Erreur interne du serveur.")
            })
    @GetMapping("/current/must-change-code")
    public ResponseEntity<Map<String, Object>> checkMustChangeCode() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            ResponseEntity<Map<String, Object>> authCheck = checkAuthentication(authentication);
            if (authCheck != null) return authCheck;

            String username = authentication.getName();
            boolean mustChange = utilisateurService.mustChangeCodeByUsername(username);

            Map<String, Object> response;
            if (mustChange) {
                response = buildResponse(true, "Vous devez changer votre code");
                response.put(REDIRECT_TO, utilisateurProperties.getChangeCodeFirstLoginPath());
            } else {
                response = buildResponse(true, "Aucun changement de code requis");
            }
            response.put("mustChangeCode", mustChange);
            response.put("username", username);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(buildResponse(false, "Erreur lors de la verification du statut"));
        }
    }

    /**
     * Force un utilisateur à changer son code à sa prochaine connexion (réservé aux administrateurs).
     *
     * <p>Vérifie que l'appelant est authentifié via {@link #checkAuthentication(Authentication)}
     * et possède le rôle {@code ROLE_ADMIN} via {@link #isAdmin(Authentication)} avant
     * de déléguer l'opération à {@link UtilisateurService#forceMustChangeCode(Integer)}.
     * Si l'appelant n'est pas administrateur, l'accès est refusé avec un statut {@code 403 Forbidden}.</p>
     *
     * @param userId l'identifiant de l'utilisateur dont le changement de code doit être forcé
     * @return une {@link ResponseEntity} contenant une map avec :
     *         <ul>
     *           <li>{@code 200 OK} si le forçage a été appliqué avec succès</li>
     *           <li>{@code 401 Unauthorized} si l'appelant n'est pas authentifié</li>
     *           <li>{@code 403 Forbidden} si l'appelant ne possède pas le rôle {@code ROLE_ADMIN}</li>
     *           <li>{@code 400 Bad Request} si l'utilisateur cible n'est pas trouvé</li>
     *           <li>{@code 500 Internal Server Error} en cas d'erreur inattendue</li>
     *         </ul>
     */
    @Override
    @Operation(summary = "Forcer un utilisateur a changer son code a la prochaine connexion (Admin uniquement)",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Changement de code force avec succes."),
                    @ApiResponse(responseCode = "403", description = "Acces refuse, privileges administrateur requis."),
                    @ApiResponse(responseCode = "400", description = "Donnees invalides ou utilisateur non trouvé."),
                    @ApiResponse(responseCode = "500", description = "Erreur interne du serveur.")
            })
    @PutMapping("/{userId}/force-code-change")
    public ResponseEntity<Map<String, Object>> forceCodeChange(@PathVariable Integer userId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            ResponseEntity<Map<String, Object>> authCheck = checkAuthentication(authentication);
            if (authCheck != null) return authCheck;

            if (!isAdmin(authentication)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(buildResponse(false, "Acces refuse. Privileges administrateur requis."));
            }

            utilisateurService.forceMustChangeCode(userId);
            return ResponseEntity.ok(buildResponse(true, "L'utilisateur devra changer son code a sa prochaine connexion"));

        } catch (UtilisateurCreationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(buildResponse(false, "Erreur lors de la mise à jour du statut"));
        }
    }

    /**
     * Permet à l'utilisateur authentifié de changer son propre code en fournissant l'ancien.
     *
     * <p>Reçoit l'ancien et le nouveau code via {@link PasswordChangeRequestDTO}, les convertit
     * en {@code char[]} et délègue la vérification et la mise à jour à
     * {@link UtilisateurService#changeCodeWithVerification(String, char[], char[])}.
     * Les deux tableaux de caractères sont systématiquement effacés de la mémoire dans le bloc
     * {@code finally} via {@link #clearChars(char[]...)}, quelle que soit l'issue de l'opération.</p>
     *
     * <p>En cas de succès, la réponse suggère une redirection vers {@code /feedback/}.</p>
     *
     * @param requestDTO le DTO contenant {@code oldCode} et {@code newCode},
     *                   validé par {@link jakarta.validation.Valid}
     * @return une {@link ResponseEntity} contenant une map avec :
     *         <ul>
     *           <li>{@code 200 OK} et une URL de redirection en cas de succès</li>
     *           <li>{@code 401 Unauthorized} si l'utilisateur n'est pas authentifié</li>
     *           <li>{@code 400 Bad Request} si les codes sont vides, l'ancien code est incorrect
     *               ou l'utilisateur n'est pas trouvé</li>
     *           <li>{@code 500 Internal Server Error} en cas d'erreur inattendue</li>
     *         </ul>
     */
    @PutMapping("/change-code")
    public ResponseEntity<Map<String, Object>> changeCode(@RequestBody @Valid PasswordChangeRequestDTO requestDTO) {

        char[] oldCodeChars = null;
        char[] newCodeChars = null;

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            ResponseEntity<Map<String, Object>> authCheck = checkAuthentication(authentication);
            if (authCheck != null) return authCheck;

            String username = authentication.getName();

            oldCodeChars = requestDTO.getOldCode() != null ? requestDTO.getOldCode().toCharArray() : null;
            newCodeChars = requestDTO.getNewCode() != null ? requestDTO.getNewCode().toCharArray() : null;

            if (oldCodeChars == null || newCodeChars == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildResponse(false, "Les codes ne peuvent pas etre vides."));
            }

            utilisateurService.changeCodeWithVerification(username, oldCodeChars, newCodeChars);

            Map<String, Object> response = buildResponse(true, "Code change avec succes.");
            response.put(REDIRECT_TO, "/feedback/");
            return ResponseEntity.ok(response);

        } catch (SecurityException | UtilisateurCreationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(buildResponse(false, "Erreur interne lors du changement de code."));
        } finally {
            clearChars(oldCodeChars, newCodeChars);
        }
    }

    // =========================================================================
    // Endpoints formulaires HTML
    // =========================================================================

    /**
     * Traite le formulaire de changement de code depuis l'interface web.
     *
     * <p>Cette méthode est spécifiquement conçue pour les formulaires HTML. Elle ne nécessite
     * pas l'ancien code car elle est accessible uniquement aux administrateurs
     * ou à l'utilisateur lui-même après authentification.</p>
     *
     * <p>La méthode effectue les vérifications suivantes :</p>
     * <ul>
     *   <li>Validation des données du formulaire via {@link BindingResult}</li>
     *   <li>Vérification des droits d'accès via {@link #isAdmin(Authentication)}
     *       (administrateur ou propriétaire du compte)</li>
     *   <li>Correspondance entre le nouveau code et sa confirmation via {@link Arrays#equals}</li>
     * </ul>
     *
     * <p>Pour des raisons de sécurité, les codes sont manipulés sous forme de tableaux de
     * caractères et automatiquement effacés de la mémoire après utilisation
     * via {@link #clearChars(char[]...)}.</p>
     *
     * @param userId        l'ID de l'utilisateur dont le code doit être changé
     * @param formDTO       les données du formulaire contenant le nouveau code et sa confirmation
     * @param bindingResult le résultat de la validation du formulaire
     * @param authentication l'objet d'authentification de l'utilisateur connecté
     * @param request       la requête HTTP entrante (non utilisée directement dans cette implémentation)
     * @return une {@link ResponseEntity} contenant :
     *         <ul>
     *           <li>{@code 200 OK} avec message de succès si le changement s'est bien passé</li>
     *           <li>{@code 400 Bad Request} en cas d'erreur de validation ou de non-correspondance des codes</li>
     *           <li>{@code 403 Forbidden} si l'utilisateur n'a pas les droits suffisants</li>
     *           <li>{@code 500 Internal Server Error} en cas d'erreur technique</li>
     *         </ul>
     * @see PasswordFormDTO
     * @see UtilisateurService#updateCode(Integer, char[])
     */
    @PostMapping("/{userId}/change-code")
    public ResponseEntity<String> handleChangePasswordForm(
            @PathVariable Integer userId,
            @ModelAttribute @Valid PasswordFormDTO formDTO,
            BindingResult bindingResult,
            Authentication authentication,
            HttpServletRequest request) {

        if (bindingResult.hasErrors()) {
            StringBuilder errorMsg = new StringBuilder("Erreurs de validation: ");
            bindingResult.getAllErrors().forEach(error ->
                    errorMsg.append(error.getDefaultMessage()).append("; "));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMsg.toString());
        }

        char[] newCodeChars = null;
        char[] confirmCodeChars = null;

        try {
            String currentUsername = authentication.getName();
            UtilisateurDTO user = utilisateurService.findById(userId);

            if (!isAdmin(authentication) && !currentUsername.equals(user.getUsername())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Acces refuse.");
            }

            newCodeChars = formDTO.getNewCodeAsCharArray();
            confirmCodeChars = formDTO.getConfirmCodeAsCharArray();

            if (!Arrays.equals(newCodeChars, confirmCodeChars)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Les codes ne correspondent pas.");
            }

            utilisateurService.updateCode(userId, newCodeChars);
            return ResponseEntity.ok("Code change avec succes.");

        } catch (UtilisateurCreationException e) {
            log.error("Erreur changement code - Utilisateur: {} - Username: {} - Erreur: {}",
                    userId, authentication.getName(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapToSafeErrorMessage(e));

        } catch (Exception e) {
            log.error("Erreur inattendue lors du changement de code - Utilisateur: {} - Username: {}",
                    userId, authentication.getName(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors du changement de code.");

        } finally {
            clearChars(newCodeChars, confirmCodeChars);
            if (formDTO != null) {
                formDTO.clearPasswords();
            }
        }
    }

    /**
     * Affiche la page de formulaire pour le changement de code lors de la première connexion.
     *
     * <p>Répond aux requêtes {@code GET /feedback/utilisateurs/change-code-first-login}.
     * Retourne le nom logique du template {@code change-code-first-login} que le moteur
     * de rendu (ex. Thymeleaf) résoudra en {@code change-code-first-login.html}.</p>
     *
     * @return le nom logique de la vue à afficher
     */
    @Operation(summary = "Affiche la page de formulaire pour changer le code après la première connexion",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Page de changement de code affichée avec succès.")
            })
    @GetMapping("/change-code-first-login")
    public String showChangeCodePage() {
        return "change-code-first-login";
    }

    /**
     * Traite la soumission du formulaire de changement de code lors de la première connexion.
     *
     * <p>Répond aux requêtes {@code POST /feedback/utilisateurs/change-code-first-login}.
     * Effectue les vérifications suivantes avant d'appliquer le changement :</p>
     * <ol>
     *   <li>Validation des erreurs de binding via {@link BindingResult}</li>
     *   <li>Validation de l'intégrité du formulaire via {@link #isValidChangePasswordForm(ChangePasswordFormDTO)}</li>
     *   <li>Correspondance entre {@code newCode} et {@code confirmCode} via {@link Arrays#equals}</li>
     * </ol>
     *
     * <p>En cas de succès, le contexte de sécurité est vidé ({@link SecurityContextHolder#clearContext()})
     * pour forcer l'utilisateur à se reconnecter, puis une redirection vers {@code /feedback/login}
     * est effectuée. Les {@code char[]} et le DTO sont systématiquement nettoyés dans le bloc
     * {@code finally} via {@link #clearChars(char[]...)}.</p>
     *
     * @param formDTO            le DTO contenant {@code newCode} et {@code confirmCode},
     *                           validé par {@link jakarta.validation.Valid}
     * @param bindingResult      le résultat de la validation du formulaire
     * @param authentication     l'objet d'authentification de l'utilisateur connecté
     * @param redirectAttributes les attributs flash pour transmettre des messages lors de la redirection
     * @return une {@link RedirectView} vers {@code /feedback/login} en cas de succès,
     *         ou vers {@code utilisateurProperties} en cas d'erreur
     */
    @Operation(summary = "Traiter le formulaire de changement de code lors de la première connexion")
    @PostMapping("/change-code-first-login")
    public RedirectView handleChangeCode(
            @ModelAttribute @Valid ChangePasswordFormDTO formDTO,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            log.debug("Erreurs de validation détectées lors du changement de code");
            bindingResult.getAllErrors().forEach(error ->
                    log.debug("Erreur de validation: {}", error.getDefaultMessage()));
            redirectAttributes.addFlashAttribute(ERROR_KEY, "Données du formulaire invalides.");
            return new RedirectView(utilisateurProperties.getChangeCodeFirstLoginPath());
        }

        char[] newCodeChars = null;
        char[] confirmCodeChars = null;

        try {
            if (!isValidChangePasswordForm(formDTO)) {
                log.warn("Tentative de manipulation de champs non autorisés");
                redirectAttributes.addFlashAttribute(ERROR_KEY, "Formulaire invalide.");
                return new RedirectView(utilisateurProperties.getChangeCodeFirstLoginPath());
            }

            newCodeChars = formDTO.getNewCodeAsCharArray();
            confirmCodeChars = formDTO.getConfirmCodeAsCharArray();

            if (!Arrays.equals(newCodeChars, confirmCodeChars)) {
                log.warn("Tentative de changement de code avec des codes non correspondants");
                redirectAttributes.addFlashAttribute(ERROR_KEY, "Les codes ne correspondent pas.");
                return new RedirectView(utilisateurProperties.getChangeCodeFirstLoginPath());
            }

            String username = authentication.getName();
            log.info("Changement de code pour l'utilisateur: {}", username);

            utilisateurService.changeUserCode(username, newCodeChars);

            log.info("Code changé avec succès pour l'utilisateur: {}", username);
            SecurityContextHolder.clearContext();
            redirectAttributes.addFlashAttribute("codeChangedSuccess", "Code changé avec succès ! Veuillez vous reconnecter.");
            return new RedirectView("/feedback-dev/login");

        } catch (Exception e) {
            log.error("Erreur lors du changement de code pour l'utilisateur: {}",
                    authentication != null ? authentication.getName() : "inconnu", e);
            redirectAttributes.addFlashAttribute(ERROR_KEY, "Une erreur est survenue lors du changement de code.");
            return new RedirectView(utilisateurProperties.getChangeCodeFirstLoginPath());

        } finally {
            clearChars(newCodeChars, confirmCodeChars);
            if (formDTO != null) {
                formDTO.clearCodes();
            }
            log.debug("Nettoyage des données sensibles effectué");
        }
    }

    // =========================================================================
    // Méthodes utilitaires privées
    // =========================================================================

    /**
     * Vérifie que l'utilisateur est bien authentifié.
     *
     * <p>Retourne une {@link ResponseEntity} {@code 401 Unauthorized} si l'authentification
     * est absente ou invalide, {@code null} dans le cas contraire (authentification valide).
     * Ce pattern permet un retour anticipé dans les méthodes appelantes.</p>
     *
     * @param authentication l'objet d'authentification à vérifier, peut être {@code null}
     * @return une {@link ResponseEntity} d'erreur {@code 401} si non authentifié,
     *         {@code null} si l'authentification est valide
     */
    private ResponseEntity<Map<String, Object>> checkAuthentication(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(buildResponse(false, "Utilisateur non authentifie."));
        }
        return null;
    }

    /**
     * Vérifie si l'utilisateur authentifié possède le rôle administrateur ({@code ROLE_ADMIN}).
     *
     * <p>Constitue la source unique de vérité pour le contrôle du rôle admin dans ce contrôleur,
     * évitant toute incohérence entre les différentes méthodes.</p>
     *
     * @param authentication l'objet d'authentification de l'utilisateur courant
     * @return {@code true} si l'utilisateur possède l'autorité {@code ROLE_ADMIN},
     *         {@code false} sinon
     */
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(ROLE_ADMIN));
    }

    /**
     * Efface le contenu de tous les tableaux de caractères fournis en les remplissant d'espaces.
     *
     * <p>Méthode utilitaire à appeler systématiquement dans les blocs {@code finally} pour
     * garantir que les codes sensibles ne restent pas en mémoire après utilisation.
     * Les éléments {@code null} sont silencieusement ignorés.</p>
     *
     * @param arrays les tableaux de caractères à effacer ; les valeurs {@code null} sont ignorées
     */
    private void clearChars(char[]... arrays) {
        for (char[] array : arrays) {
            if (array != null) {
                Arrays.fill(array, ' ');
            }
        }
    }

    /**
     * Construit une {@link ResponseEntity} contenant une map standardisée avec les clés
     * {@code success} et {@code message}.
     *
     * <p>Méthode de commodité interne. Pour les réponses nécessitant des champs supplémentaires,
     * utiliser {@link #buildResponse(boolean, String)}
     * directement.</p>
     *
     * @param success {@code true} pour une réponse de succès, {@code false} pour une erreur
     * @param message le message descriptif à inclure dans la réponse
     * @return une map contenant les entrées {@code success} et {@code message}
     */
    private Map<String, Object> buildResponse(boolean success, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put(SUCCESS_KEY, success);
        response.put(MESSAGE_KEY, message);
        return response;
    }

    /**
     * Traduit une {@link UtilisateurCreationException} en message d'erreur sécurisé destiné à l'utilisateur.
     *
     * <p>Analyse le message de l'exception (en minuscules, avec {@link Locale#ROOT}) et retourne
     * un message générique ne divulguant aucune information technique sensible.
     * Les catégories reconnues sont : ancien code, longueur, complexité, permissions,
     * utilisateur, format et code/mot de passe.</p>
     *
     * <p>Les conditions spécifiques sont évaluées avant la condition générique sur {@code "code"}
     * afin d'éviter tout court-circuit prématuré.</p>
     *
     * @param e l'exception métier dont le message est analysé
     * @return un message d'erreur sécurisé et compréhensible par l'utilisateur final
     */
    private String mapToSafeErrorMessage(UtilisateurCreationException e) {
        String errorMsg = e.getMessage().toLowerCase(Locale.ROOT);

        if (errorMsg.contains("ancien") || errorMsg.contains("current") || errorMsg.contains("actuel")) {
            return "L'ancien code est incorrect.";
        } else if (errorMsg.contains("length") || errorMsg.contains("longueur") || errorMsg.contains("taille")) {
            return "La longueur du code n'est pas conforme aux exigences.";
        } else if (errorMsg.contains("complexity") || errorMsg.contains("complexité") || errorMsg.contains("faible")) {
            return "Le code doit contenir des caractères plus complexes.";
        } else if (errorMsg.contains("permission") || errorMsg.contains("autoris") || errorMsg.contains("forbidden")) {
            return "Vous n'êtes pas autorisé à effectuer cette action.";
        } else if (errorMsg.contains("user") || errorMsg.contains("utilisateur")) {
            return "Utilisateur non trouvé ou session expirée.";
        } else if (errorMsg.contains("format") || errorMsg.contains("invalid") || errorMsg.contains("invalide")) {
            return "Format de code invalide.";
        } else if (errorMsg.contains("code") || errorMsg.contains("password") || errorMsg.contains("mot de passe")) {
            return "Le nouveau code ne respecte pas les critères de sécurité requis.";
        }

        return "Une erreur est survenue lors du changement de code. Veuillez réessayer.";
    }

    /**
     * Vérifie que le formulaire de changement de code contient les champs obligatoires.
     *
     * <p>Contrôle que {@code newCode} et {@code confirmCode} sont tous deux non nuls,
     * garantissant qu'aucun champ sensible attendu n'est absent avant traitement.</p>
     *
     * @param formDTO le formulaire à valider
     * @return {@code true} si {@code newCode} et {@code confirmCode} sont présents,
     *         {@code false} sinon
     */
    private boolean isValidChangePasswordForm(ChangePasswordFormDTO formDTO) {
        return formDTO.getNewCode() != null && formDTO.getConfirmCode() != null;
    }
}
