package fr.digital.notavis.unit.controller;

import fr.digital.notavis.controller.ViewController;
import fr.digital.notavis.service.FeedbackService;
import fr.digital.notavis.service.UtilisateurService;
import fr.digital.notavis.dto.FeedbackDTO;
import fr.digital.notavis.dto.AverageDTO;
import fr.digital.notavis.dto.NbFeedbackDTO;
import fr.digital.notavis.dto.UtilisateurDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Principal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

/**
 * Tests unitaires pour {@link ViewController}.
 * <p>
 * Cette classe couvre l'ensemble des endpoints {@code GET} du contrôleur MVC qui produisent
 * des vues Thymeleaf. Les services sont mockés via {@link MockitoAnnotations#openMocks(Object)}
 * appelé dans {@link #setUp()}.
 * </p>
 * <p>
 * <strong>Particularité d'initialisation :</strong> {@link ViewController} reçoit
 * {@link FeedbackService} et {@link UtilisateurService} via son constructeur {@code @Autowired}.
 * {@link ReflectionTestUtils#setField} est conservé comme filet de sécurité pour garantir
 * que le champ {@code utilisateurService} est bien positionné quelle que soit l'évolution
 * de l'architecture du contrôleur.
 * </p>
 * <p>
 * <strong>Méthodes et vues couvertes :</strong>
 * </p>
 * <ul>
 *   <li>{@link ViewController#showDashboard(Model)} — vue {@code "index"} :
 *       données complètes et listes vides</li>
 *   <li>{@link ViewController#showUsers(Model, Principal)} — vue {@code "utilisateurs"} :
 *       {@link Principal} présent, {@code null} et liste d'utilisateurs vide</li>
 *   <li>{@link ViewController#showAllFeedback(Model)} — vue {@code "avis"} :
 *       liste complète et liste vide</li>
 *   <li>{@link ViewController#showChangePasswordModal(Integer, Model, Authentication)} —
 *       fragment {@code "change-code :: modal-content"} : admin, non-admin sur son propre
 *       compte, accès refusé et exception</li>
 *   <li>{@link ViewController#ViewController(FeedbackService, UtilisateurService)} —
 *       constructeur : instanciation directe sans contexte Spring</li>
 * </ul>
 * <p>
 * <strong>Attributs de modèle vérifiés :</strong>
 * </p>
 * <ul>
 *   <li>{@code noteMoyenneComposants}, {@code noteMoyenneDocumentation}, {@code nbAvis}, {@code commentaire}
 *       pour {@code showDashboard}</li>
 *   <li>{@code utilisateurs}, {@code currentUsername} pour {@code showUsers}</li>
 *   <li>{@code commentaire} pour {@code showAllFeedback}</li>
 *   <li>{@code userId}, {@code username} pour {@code showChangePasswordModal} (succès) ;
 *       {@code error} pour les cas d'échec</li>
 * </ul>
 *
 * @see ViewController
 * @see FeedbackService
 * @see UtilisateurService
 *
 * @since 1.0
 */
class ViewControllerTest {

    /**
     * Instance de {@link ViewController} avec {@link #feedbackService} injecté
     * via le constructeur par Mockito ({@code @InjectMocks}).
     * <p>
     * {@link #utilisateurService} est injecté séparément dans {@link #setUp()}
     * via {@link ReflectionTestUtils#setField}, car Mockito ne peut pas
     * distinguer les deux services de même type lors de l'injection constructeur.
     * </p>
     */
    @InjectMocks
    private ViewController viewController;

    /**
     * Mock de {@link FeedbackService} injecté dans {@link #viewController}
     * via le constructeur {@code @Autowired}.
     * <p>
     * Pilote les quatre méthodes appelées par {@link ViewController#showDashboard(Model)} :
     * {@code getNoteMoyenneComposantsSortByDate()}, {@code getNoteMoyenneDocumentationSortByDate()},
     * {@code getNbFeedbackByMonth()} et {@code findAll()}.
     * </p>
     */
    @Mock
    private FeedbackService feedbackService;

    /**
     * Mock de {@link UtilisateurService} injecté dans {@link #viewController}
     * via {@link ReflectionTestUtils#setField} dans {@link #setUp()}.
     * <p>
     * Pilote {@code findAll()} appelé par {@link ViewController#showUsers(Model, Principal)}
     * et {@code findById(Integer)} appelé par
     * {@link ViewController#showChangePasswordModal(Integer, Model, Authentication)}.
     * </p>
     */
    @Mock
    private UtilisateurService utilisateurService;

    /**
     * Mock de {@link Model} passé en paramètre aux méthodes du contrôleur.
     * <p>
     * Permet de vérifier via {@code verify(model).addAttribute(...)} que chaque
     * attribut est injecté avec le bon nom et la bonne valeur avant le rendu
     * du template Thymeleaf.
     * </p>
     */
    @Mock
    private Model model;

    /**
     * Initialise les mocks et complète l'injection de {@link #utilisateurService}.
     * <p>
     * {@link MockitoAnnotations#openMocks(Object)} instancie les mocks et tente
     * l'injection via le constructeur de {@link ViewController} ; comme les deux
     * paramètres sont de types différents ({@link FeedbackService} et
     * {@link UtilisateurService}), Mockito résout correctement le constructeur.
     * {@link ReflectionTestUtils#setField} est conservé comme filet de sécurité
     * pour garantir que le champ {@code utilisateurService} est bien positionné
     * quelle que soit l'évolution de l'architecture du contrôleur.
     * </p>
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Injection manuelle du UtilisateurService car il n'est pas injecté via le constructeur
        ReflectionTestUtils.setField(viewController, "utilisateurService", utilisateurService);
    }

    // -------------------------------------------------------------------------
    // showDashboard
    // -------------------------------------------------------------------------

    /**
     * Vérifie le scénario nominal de {@link ViewController#showDashboard(Model)}
     * avec des données non vides retournées par les quatre méthodes du service.
     * <p>
     * <strong>Données injectées dans le modèle :</strong>
     * </p>
     * <ul>
     *   <li>{@code noteMoyenneComposants} — 2 {@link AverageDTO} (mois 10 et 11, année 2024)</li>
     *   <li>{@code noteMoyenneDocumentation} — 2 {@link AverageDTO} (mois 10 et 11, année 2024)</li>
     *   <li>{@code nbAvis} — 2 {@link NbFeedbackDTO} (mois 10 et 11, année 2024)</li>
     *   <li>{@code commentaire} — 2 {@link FeedbackDTO} vides</li>
     * </ul>
     * <p>
     * <strong>Assertions clés :</strong> vue retournée {@code "index"}, chacun des
     * quatre appels service vérifié exactement une fois, chacun des quatre attributs
     * vérifié dans le modèle avec la référence exacte de la liste.
     * </p>
     */
    @Test
    void testShowDashboard() {
        // Arrange : Préparer les données de test pour le tableau de bord
        List<AverageDTO> noteMoyenneComposants = Arrays.asList(
                new AverageDTO(10, 2024, 3.5, "lib123"),
                new AverageDTO(11, 2024, 4.0, "lib124")
        );

        List<AverageDTO> noteMoyenneDocumentation = Arrays.asList(
                new AverageDTO(10, 2024, 3.0, "doc123"),
                new AverageDTO(11, 2024, 4.2, "doc124")
        );

        List<NbFeedbackDTO> nbAvis = Arrays.asList(
                new NbFeedbackDTO(10, 2024, 15, "Librairie A"),
                new NbFeedbackDTO(11, 2024, 20, "Librairie B")
        );

        List<FeedbackDTO> commentaires = Arrays.asList(
                new FeedbackDTO(),
                new FeedbackDTO()
        );

        // Configurer les mocks pour retourner les données de test
        when(feedbackService.getNoteMoyenneComposantsSortByDate()).thenReturn(noteMoyenneComposants);
        when(feedbackService.getNoteMoyenneDocumentationSortByDate()).thenReturn(noteMoyenneDocumentation);
        when(feedbackService.getNbFeedbackByMonth()).thenReturn(nbAvis);
        when(feedbackService.findAll()).thenReturn(commentaires);

        // Act : Appeler la méthode showDashboard du contrôleur
        String viewName = viewController.showDashboard(model);

        // Assert : Vérifier que le nom de la vue retournée est correct
        assertEquals("index", viewName);

        // Vérifier que toutes les méthodes du service ont été appelées
        verify(feedbackService, times(1)).getNoteMoyenneComposantsSortByDate();
        verify(feedbackService, times(1)).getNoteMoyenneDocumentationSortByDate();
        verify(feedbackService, times(1)).getNbFeedbackByMonth();
        verify(feedbackService, times(1)).findAll();

        // Vérifier que tous les attributs ont été ajoutés au modèle
        verify(model, times(1)).addAttribute("noteMoyenneComposants", noteMoyenneComposants);
        verify(model, times(1)).addAttribute("noteMoyenneDocumentation", noteMoyenneDocumentation);
        verify(model, times(1)).addAttribute("nbAvis", nbAvis);
        verify(model, times(1)).addAttribute("commentaire", commentaires);
    }

    /**
     * Vérifie que {@link ViewController#showDashboard(Model)} se comporte correctement
     * lorsque les quatre méthodes du service retournent des listes vides.
     * <p>
     * Garantit qu'aucune exception n'est levée et que les quatre attributs
     * ({@code noteMoyenneComposants}, {@code noteMoyenneDocumentation}, {@code nbAvis}, {@code commentaire})
     * sont bien injectés dans le modèle sous forme de listes vides (et non {@code null}),
     * permettant au template Thymeleaf de rendre une interface cohérente sans données.
     * </p>
     */
    @Test
    void testShowDashboard_WithEmptyData() {
        // Arrange : Préparer des listes vides pour tester le comportement avec des données vides
        List<AverageDTO> emptyNoteMoyenneComposants = new ArrayList<>();
        List<AverageDTO> emptyNoteMoyenneDocumentation = new ArrayList<>();
        List<NbFeedbackDTO> emptyNbAvis = new ArrayList<>();
        List<FeedbackDTO> emptyCommentaires = new ArrayList<>();

        // Configurer les mocks pour retourner des listes vides
        when(feedbackService.getNoteMoyenneComposantsSortByDate()).thenReturn(emptyNoteMoyenneComposants);
        when(feedbackService.getNoteMoyenneDocumentationSortByDate()).thenReturn(emptyNoteMoyenneDocumentation);
        when(feedbackService.getNbFeedbackByMonth()).thenReturn(emptyNbAvis);
        when(feedbackService.findAll()).thenReturn(emptyCommentaires);

        // Act : Appeler la méthode showDashboard du contrôleur
        String viewName = viewController.showDashboard(model);

        // Assert : Vérifier que le nom de la vue retournée est correct même avec des données vides
        assertEquals("index", viewName);

        // Vérifier que toutes les méthodes du service ont été appelées
        verify(feedbackService, times(1)).getNoteMoyenneComposantsSortByDate();
        verify(feedbackService, times(1)).getNoteMoyenneDocumentationSortByDate();
        verify(feedbackService, times(1)).getNbFeedbackByMonth();
        verify(feedbackService, times(1)).findAll();

        // Vérifier que tous les attributs ont été ajoutés au modèle avec des listes vides
        verify(model, times(1)).addAttribute("noteMoyenneComposants", emptyNoteMoyenneComposants);
        verify(model, times(1)).addAttribute("noteMoyenneDocumentation", emptyNoteMoyenneDocumentation);
        verify(model, times(1)).addAttribute("nbAvis", emptyNbAvis);
        verify(model, times(1)).addAttribute("commentaire", emptyCommentaires);
    }

    // -------------------------------------------------------------------------
    // showUsers
    // -------------------------------------------------------------------------

    /**
     * Vérifie que {@link ViewController#showUsers(Model, Principal)} retourne la vue
     * {@code "utilisateurs"} et injecte correctement les attributs {@code utilisateurs}
     * et {@code currentUsername} lorsqu'un {@link Principal} valide est fourni.
     * <p>
     * Le contrôleur appelle {@code principal.getName()} pour récupérer le nom de
     * l'utilisateur connecté ({@code "testuser"}) et l'injecte sous la clé
     * {@code currentUsername}, permettant au template de personnaliser l'affichage.
     * </p>
     * <p>
     * <strong>Assertions clés :</strong> vue {@code "utilisateurs"}, attribut
     * {@code utilisateurs} avec la liste de 2 {@link UtilisateurDTO}, attribut
     * {@code currentUsername} égal à {@code "testuser"}.
     * </p>
     */
    @Test
    void testShowUsers_WithPrincipal() {
        // Arrange : Préparer les données de test pour la page des utilisateurs
        List<UtilisateurDTO> utilisateurs = Arrays.asList(
                new UtilisateurDTO(),
                new UtilisateurDTO()
        );

        Principal principal = mock(Principal.class);
        String expectedUsername = "testuser";

        when(utilisateurService.findAll()).thenReturn(utilisateurs);
        when(principal.getName()).thenReturn(expectedUsername);

        // Act : Appeler la méthode showUsers du contrôleur avec un principal
        String viewName = viewController.showUsers(model, principal);

        // Assert : Vérifier que le nom de la vue retournée est correct
        assertEquals("utilisateurs", viewName);

        // Vérifier que la méthode du service a été appelée
        verify(utilisateurService, times(1)).findAll();

        // Vérifier que les attributs ont été ajoutés au modèle
        verify(model, times(1)).addAttribute("utilisateurs", utilisateurs);
        verify(model, times(1)).addAttribute("currentUsername", expectedUsername);
    }

    /**
     * Vérifie que {@link ViewController#showUsers(Model, Principal)} gère
     * correctement un {@link Principal} {@code null} sans lever d'exception.
     * <p>
     * Lorsque {@code principal} est {@code null}, le contrôleur évalue
     * {@code (principal != null) ? principal.getName() : null} et injecte
     * {@code null} sous la clé {@code currentUsername}. La liste des utilisateurs
     * est toujours récupérée et injectée normalement.
     * </p>
     * <p>
     * <strong>Assertions clés :</strong> vue {@code "utilisateurs"}, attribut
     * {@code currentUsername} égal à {@code null}, service appelé une fois.
     * </p>
     */
    @Test
    void testShowUsers_WithoutPrincipal() {
        // Arrange : Préparer les données de test sans principal (utilisateur non authentifié)
        List<UtilisateurDTO> utilisateurs = Arrays.asList(
                new UtilisateurDTO(),
                new UtilisateurDTO()
        );

        Principal principal = null;

        when(utilisateurService.findAll()).thenReturn(utilisateurs);

        // Act : Appeler la méthode showUsers du contrôleur sans principal
        String viewName = viewController.showUsers(model, principal);

        // Assert : Vérifier que le nom de la vue retournée est correct
        assertEquals("utilisateurs", viewName);

        // Vérifier que la méthode du service a été appelée
        verify(utilisateurService, times(1)).findAll();

        // Vérifier que les attributs ont été ajoutés au modèle
        verify(model, times(1)).addAttribute("utilisateurs", utilisateurs);
        verify(model, times(1)).addAttribute("currentUsername", null);
    }

    /**
     * Vérifie que {@link ViewController#showUsers(Model, Principal)} se comporte
     * correctement lorsque {@link UtilisateurService#findAll()} retourne une liste vide.
     * <p>
     * La liste vide doit être injectée telle quelle sous la clé {@code utilisateurs}
     * (et non {@code null}), permettant au template Thymeleaf d'afficher un état
     * vide explicite. Le {@link Principal} est présent ({@code "testuser"}) pour
     * confirmer que {@code currentUsername} est indépendant du contenu de la liste.
     * </p>
     */
    @Test
    void testShowUsers_WithEmptyUserList() {
        // Arrange : Préparer une liste vide d'utilisateurs
        List<UtilisateurDTO> emptyUtilisateurs = new ArrayList<>();

        Principal principal = mock(Principal.class);
        String expectedUsername = "testuser";

        when(utilisateurService.findAll()).thenReturn(emptyUtilisateurs);
        when(principal.getName()).thenReturn(expectedUsername);

        // Act : Appeler la méthode showUsers du contrôleur avec une liste vide
        String viewName = viewController.showUsers(model, principal);

        // Assert : Vérifier que le nom de la vue retournée est correct même avec une liste vide
        assertEquals("utilisateurs", viewName);

        // Vérifier que la méthode du service a été appelée
        verify(utilisateurService, times(1)).findAll();

        // Vérifier que les attributs ont été ajoutés au modèle
        verify(model, times(1)).addAttribute("utilisateurs", emptyUtilisateurs);
        verify(model, times(1)).addAttribute("currentUsername", expectedUsername);
    }

    // -------------------------------------------------------------------------
    // showAllFeedback
    // -------------------------------------------------------------------------

    /**
     * Vérifie le scénario nominal de {@link ViewController#showAllFeedback(Model)}
     * avec une liste de feedbacks non vide retournée par le service.
     * <p>
     * Garantit que la vue {@code "avis"} est retournée et que l'attribut
     * {@code commentaire} est injecté dans le modèle avec la liste exacte
     * fournie par {@link FeedbackService#findAll()}.
     * </p>
     */
    @Test
    void testShowAllFeedback() {
        // Arrange : Préparer une liste de feedbacks non vide
        List<FeedbackDTO> commentaires = Arrays.asList(
                new FeedbackDTO(),
                new FeedbackDTO()
        );

        when(feedbackService.findAll()).thenReturn(commentaires);

        // Act : Appeler la méthode showAllFeedback du contrôleur
        String viewName = viewController.showAllFeedback(model);

        // Assert : Vérifier que le nom de la vue retournée est correct
        assertEquals("avis", viewName);

        // Vérifier que la méthode du service a été appelée
        verify(feedbackService, times(1)).findAll();

        // Vérifier que l'attribut a été ajouté au modèle
        verify(model, times(1)).addAttribute("commentaire", commentaires);
    }

    /**
     * Vérifie que {@link ViewController#showAllFeedback(Model)} se comporte
     * correctement lorsque {@link FeedbackService#findAll()} retourne une liste vide.
     * <p>
     * La liste vide doit être injectée telle quelle sous la clé {@code commentaire}
     * (et non {@code null}), permettant au template Thymeleaf d'afficher un état
     * vide explicite sans lever d'exception.
     * </p>
     */
    @Test
    void testShowAllFeedback_WithEmptyList() {
        // Arrange : Préparer une liste vide de feedbacks
        List<FeedbackDTO> emptyCommentaires = new ArrayList<>();

        when(feedbackService.findAll()).thenReturn(emptyCommentaires);

        // Act : Appeler la méthode showAllFeedback du contrôleur
        String viewName = viewController.showAllFeedback(model);

        // Assert : Vérifier que le nom de la vue retournée est correct même avec une liste vide
        assertEquals("avis", viewName);

        // Vérifier que la méthode du service a été appelée
        verify(feedbackService, times(1)).findAll();

        // Vérifier que l'attribut a été ajouté au modèle avec une liste vide
        verify(model, times(1)).addAttribute("commentaire", emptyCommentaires);
    }

    // -------------------------------------------------------------------------
    // showChangePasswordModal
    // -------------------------------------------------------------------------

    /**
     * Vérifie que {@link ViewController#showChangePasswordModal(Integer, Model, Authentication)}
     * retourne le fragment {@code "change-code :: modal-content"} lorsqu'un utilisateur
     * possédant le rôle {@code ROLE_ADMIN} accède au compte d'un autre utilisateur.
     * <p>
     * Un administrateur est autorisé à modifier le code de n'importe quel compte,
     * même si son propre nom d'utilisateur diffère de celui de la cible.
     * Les attributs {@code userId} et {@code username} doivent être injectés dans le modèle.
     * </p>
     */
    @Test
    void testShowChangePasswordModal_AsAdmin() {
        // Arrange : Préparer un utilisateur cible et une authentification admin
        Integer targetId = 42;
        UtilisateurDTO targetUser = new UtilisateurDTO();
        targetUser.setUsername("otheruser");

        Authentication authentication = mock(Authentication.class);
        GrantedAuthority adminAuthority = mock(GrantedAuthority.class);

        when(authentication.getName()).thenReturn("adminuser");
        when(utilisateurService.findById(targetId)).thenReturn(targetUser);
        when(adminAuthority.getAuthority()).thenReturn("ROLE_ADMIN");
        when(authentication.getAuthorities()).thenAnswer(inv ->
                                                                 (Collection<GrantedAuthority>) Collections.singletonList(adminAuthority));

        // Act : Appeler la méthode avec un admin accédant au compte d'un autre utilisateur
        String viewName = viewController.showChangePasswordModal(targetId, model, authentication);

        // Assert : Vérifier que le fragment modal de succès est retourné
        assertEquals("change-code :: modal-content", viewName);

        // Vérifier que les attributs ont été ajoutés au modèle
        verify(model, times(1)).addAttribute("userId", targetId);
        verify(model, times(1)).addAttribute("username", "otheruser");
    }

    /**
     * Vérifie que {@link ViewController#showChangePasswordModal(Integer, Model, Authentication)}
     * retourne le fragment {@code "change-code :: modal-content"} lorsqu'un utilisateur
     * non administrateur accède à son propre compte.
     * <p>
     * La comparaison entre le nom d'utilisateur courant et celui de l'utilisateur cible
     * doit être satisfaite ({@code currentUsername.equals(user.getUsername())}),
     * autorisant ainsi l'accès sans rôle {@code ROLE_ADMIN}.
     * </p>
     */
    @Test
    void testShowChangePasswordModal_AsNonAdminOwnAccount() {
        // Arrange : Préparer un utilisateur cible identique à l'utilisateur connecté
        Integer targetId = 7;
        UtilisateurDTO targetUser = new UtilisateurDTO();
        targetUser.setUsername("testuser");

        Authentication authentication = mock(Authentication.class);
        GrantedAuthority userAuthority = mock(GrantedAuthority.class);

        when(authentication.getName()).thenReturn("testuser");
        when(utilisateurService.findById(targetId)).thenReturn(targetUser);
        when(userAuthority.getAuthority()).thenReturn("ROLE_USER");
        when(authentication.getAuthorities()).thenAnswer(inv ->
                                                                 (Collection<GrantedAuthority>) Collections.singletonList(userAuthority));

        // Act : Appeler la méthode avec un non-admin accédant à son propre compte
        String viewName = viewController.showChangePasswordModal(targetId, model, authentication);

        // Assert : Vérifier que le fragment modal de succès est retourné
        assertEquals("change-code :: modal-content", viewName);

        // Vérifier que les attributs ont été ajoutés au modèle
        verify(model, times(1)).addAttribute("userId", targetId);
        verify(model, times(1)).addAttribute("username", "testuser");
    }

    /**
     * Vérifie que {@link ViewController#showChangePasswordModal(Integer, Model, Authentication)}
     * retourne le fragment {@code "error :: modal-content"} lorsqu'un utilisateur
     * non administrateur tente d'accéder au compte d'un autre utilisateur.
     * <p>
     * La condition {@code !isAdmin && !currentUsername.equals(user.getUsername())} est
     * satisfaite : l'accès est refusé et l'attribut {@code error} est injecté dans le modèle
     * avec le message {@code "Accès refusé."}.
     * </p>
     */
    @Test
    void testShowChangePasswordModal_AsNonAdminOtherAccount_AccessDenied() {
        // Arrange : Préparer un utilisateur cible différent de l'utilisateur connecté
        Integer targetId = 99;
        UtilisateurDTO targetUser = new UtilisateurDTO();
        targetUser.setUsername("otheruser");

        Authentication authentication = mock(Authentication.class);
        GrantedAuthority userAuthority = mock(GrantedAuthority.class);

        when(authentication.getName()).thenReturn("testuser");
        when(utilisateurService.findById(targetId)).thenReturn(targetUser);
        when(userAuthority.getAuthority()).thenReturn("ROLE_USER");
        when(authentication.getAuthorities()).thenAnswer(inv ->
                                                                 (Collection<GrantedAuthority>) Collections.singletonList(userAuthority));

        // Act : Appeler la méthode avec un non-admin accédant au compte d'un autre utilisateur
        String viewName = viewController.showChangePasswordModal(targetId, model, authentication);

        // Assert : Vérifier que le fragment d'erreur est retourné
        assertEquals("error :: modal-content", viewName);

        // Vérifier que l'attribut d'erreur a été ajouté au modèle
        verify(model, times(1)).addAttribute("error", "Accès refusé.");
    }

    /**
     * Vérifie que {@link ViewController#showChangePasswordModal(Integer, Model, Authentication)}
     * retourne le fragment {@code "error :: modal-content"} lorsqu'une exception est levée
     * pendant le traitement (par exemple, {@link UtilisateurService#findById(Integer)} lève
     * une {@link RuntimeException} si l'utilisateur n'existe pas).
     * <p>
     * Le bloc {@code catch} du contrôleur doit intercepter l'exception, injecter l'attribut
     * {@code error} avec le message {@code "Erreur lors du chargement du formulaire."} et
     * retourner le fragment d'erreur sans propager l'exception.
     * </p>
     */
    @Test
    void testShowChangePasswordModal_OnException() {
        // Arrange : Configurer findById pour lever une exception
        Integer targetId = 1;

        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("testuser");
        when(utilisateurService.findById(targetId)).thenThrow(new RuntimeException("Utilisateur introuvable"));

        // Act : Appeler la méthode qui doit déclencher le bloc catch
        String viewName = viewController.showChangePasswordModal(targetId, model, authentication);

        // Assert : Vérifier que le fragment d'erreur est retourné
        assertEquals("error :: modal-content", viewName);

        // Vérifier que l'attribut d'erreur a été ajouté au modèle
        verify(model, times(1)).addAttribute("error", "Erreur lors du chargement du formulaire.");
    }

    // -------------------------------------------------------------------------
    // Constructeur
    // -------------------------------------------------------------------------

    /**
     * Vérifie que le constructeur
     * {@link ViewController#ViewController(FeedbackService, UtilisateurService)}
     * instancie correctement le contrôleur avec deux mocks locaux.
     * <p>
     * Ce test couvre la branche constructeur sans passer par le mécanisme
     * {@code @InjectMocks} de Mockito, garantissant que l'instance n'est pas
     * {@code null} et qu'aucune exception n'est levée lors de la construction.
     * </p>
     */
    @Test
    void testConstructor() {
        // Arrange & Act : Créer une nouvelle instance du contrôleur avec le service
        FeedbackService mockFeedbackService = mock(FeedbackService.class);
        UtilisateurService mockUtilisateurService = mock(UtilisateurService.class);

        ViewController controller = new ViewController(mockFeedbackService, mockUtilisateurService);

        // Assert : Vérifier que l'instance a été créée correctement
        assertNotNull(controller);
    }
}
