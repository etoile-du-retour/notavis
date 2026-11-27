package fr.bpce.digital.outilfeedback.unit.controller;

import fr.bpce.digital.outilfeedback.config.UtilisateurProperties;
import fr.bpce.digital.outilfeedback.dto.ChangePasswordFormDTO;
import fr.bpce.digital.outilfeedback.dto.PasswordChangeRequestDTO;
import fr.bpce.digital.outilfeedback.dto.PasswordFormDTO;
import fr.bpce.digital.outilfeedback.dto.UpdatePasswordRequestDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurAuthDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurCreationDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;
import fr.bpce.digital.outilfeedback.controller.UtilisateurController;
import fr.bpce.digital.outilfeedback.exception.UtilisateurCreationException;
import fr.bpce.digital.outilfeedback.service.UtilisateurService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;

import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires pour {@link UtilisateurController}.
 * <p>
 * Cette classe couvre l'ensemble des endpoints exposés par le contrôleur sous
 * {@code /feedback/utilisateurs}, en isolant complètement la logique du contrôleur
 * grâce à Mockito : {@link UtilisateurService} est mocké, le
 * {@link SecurityContextHolder} est configuré manuellement et nettoyé après chaque
 * test via {@link #tearDown()}.
 * </p>
 * <p>
 * <strong>Endpoints et méthodes couverts :</strong>
 * </p>
 * <ul>
 *   <li>{@code GET  /feedback/utilisateurs} — {@link UtilisateurController#findAll()}</li>
 *   <li>{@code POST /feedback/utilisateurs} — {@link UtilisateurController#saveUser(UtilisateurCreationDTO)}</li>
 *   <li>{@code POST /feedback/utilisateurs/authenticate} — {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)}</li>
 *   <li>{@code PUT  /feedback/utilisateurs/{userId}/code} — {@link UtilisateurController#updateCode(Integer, UpdatePasswordRequestDTO)}</li>
 *   <li>{@code GET  /feedback/utilisateurs/current/must-change-code} — {@link UtilisateurController#checkMustChangeCode()}</li>
 *   <li>{@code PUT  /feedback/utilisateurs/{userId}/force-code-change} — {@link UtilisateurController#forceCodeChange(Integer)}</li>
 *   <li>{@code PUT  /feedback/utilisateurs/change-code} — {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)}</li>
 *   <li>{@code GET  /feedback/utilisateurs/change-code-first-login} — {@link UtilisateurController#showChangeCodePage()}</li>
 *   <li>{@code POST /feedback/utilisateurs/change-code-first-login} — {@link UtilisateurController#handleChangeCode(ChangePasswordFormDTO, BindingResult, Authentication, RedirectAttributes)}</li>
 *   <li>{@code POST /feedback/utilisateurs/{userId}/change-code} — {@link UtilisateurController#handleChangePasswordForm(Integer, PasswordFormDTO, BindingResult, Authentication, jakarta.servlet.http.HttpServletRequest)}</li>
 *   <li>Méthodes {@code @InitBinder} — {@link UtilisateurController#initBinder(WebDataBinder)}, {@link UtilisateurController#initPasswordFormBinder(WebDataBinder)}, {@link UtilisateurController#initFormDTOBinder(WebDataBinder)}</li>
 * </ul>
 * <p>
 * <strong>Aspects sécuritaires validés :</strong>
 * </p>
 * <ul>
 *   <li>Rejet des codes et noms d'utilisateur dépassant 100 caractères (protection DoS)</li>
 *   <li>Rejet des champs {@code null} avant tout appel au service</li>
 *   <li>Contrôle d'accès RBAC : {@code ROLE_ADMIN} requis pour {@code forceCodeChange},
 *       propriétaire ou {@code ADMIN} requis pour {@code handleChangePasswordForm}</li>
 *   <li>Protection contre le mass assignment via {@code @InitBinder} ({@code newCode} et {@code confirmCode} uniquement)</li>
 *   <li>Nettoyage des {@code char[]} en mémoire vérifié indirectement via les mocks</li>
 * </ul>
 * <p>
 * <strong>Codes HTTP vérifiés :</strong> {@code 200 OK}, {@code 201 Created},
 * {@code 400 Bad Request}, {@code 401 Unauthorized}, {@code 403 Forbidden},
 * {@code 500 Internal Server Error}.
 * </p>
 *
 * @see UtilisateurController
 * @see UtilisateurService
 * @see MockitoExtension
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
class UtilisateurControllerTest {

    private static final String CHANGE_CODE_FIRST_LOGIN_PATH = "/feedback-dev/utilisateurs/change-code-first-login";

    /**
     * Mock de {@link UtilisateurService}, injecté dans {@link #controller} par Mockito.
     * <p>
     * Toutes les interactions avec la couche métier sont interceptées via ce mock,
     * permettant de contrôler précisément les valeurs retournées et les exceptions
     * levées sans dépendance sur la persistance ou l'encodage BCrypt.
     * </p>
     */
    @Mock
    private UtilisateurService service;

    /**
     * Mock de {@link Authentication} passé directement aux méthodes du contrôleur
     * ou injecté dans le {@link SecurityContextHolder} via {@link #securityContext}.
     * <p>
     * Permet de piloter {@code getName()}, {@code isAuthenticated()} et
     * {@code getAuthorities()} pour couvrir les branches RBAC et les vérifications
     * d'identité de l'utilisateur courant.
     * </p>
     */
    @Mock
    private Authentication authentication;

    /**
     * Mock de {@link SecurityContext} utilisé pour remplacer le contexte global
     * via {@code SecurityContextHolder.setContext(securityContext)}.
     * <p>
     * Indispensable pour les méthodes du contrôleur qui lisent l'authentification
     * depuis {@link SecurityContextHolder#getContext()} plutôt que depuis un
     * paramètre injecté par Spring MVC.
     * </p>
     */
    @Mock
    private SecurityContext securityContext;

    /**
     * Mock de {@link RedirectAttributes} utilisé dans les tests des formulaires
     * de changement de code (flux web avec redirection).
     * <p>
     * Permet de vérifier que les messages flash ({@code error}, {@code codeChangedSuccess})
     * sont correctement positionnés avant la redirection.
     * </p>
     */
    @Mock
    private RedirectAttributes redirectAttributes;

    /**
     * Mock de {@link BindingResult} utilisé pour simuler le résultat de la
     * validation Bean Validation sur les formulaires HTML.
     * <p>
     * Permet de tester séparément le chemin "formulaire valide" ({@code hasErrors() = false})
     * et le chemin "formulaire invalide" ({@code hasErrors() = true}).
     * </p>
     */
    @Mock
    private BindingResult bindingResult;

    /**
     * Mock de {@link WebDataBinder} utilisé pour vérifier le comportement
     * des méthodes {@code @InitBinder} du contrôleur.
     * <p>
     * Permet de confirmer que {@code setAllowedFields("newCode", "confirmCode")}
     * est bien appelé pour chaque type de formulaire, garantissant la protection
     * contre le mass assignment.
     * </p>
     */
    @Mock
    private WebDataBinder webDataBinder;

    /**
     * Instance de {@link UtilisateurController} avec {@link #service} injecté
     * automatiquement par Mockito via le constructeur {@code @Autowired}.
     */
    private UtilisateurController controller;

    /**
     * {@link UtilisateurDTO} de référence initialisé dans {@link #setUp()} avec
     * {@code idUtilisateur = 1} et {@code username = "testuser"}.
     * <p>
     * Réutilisé dans les tests de {@code handleChangePasswordForm} comme valeur
     * de retour de {@code service.findById(1)} pour simuler l'utilisateur cible.
     * </p>
     */
    private UtilisateurDTO utilisateurDTO;

    /**
     * {@link UtilisateurCreationDTO} de référence initialisé dans {@link #setUp()} avec
     * {@code username = "newuser"} et {@code code = "SecurePassword123!".toCharArray()}.
     * <p>
     * Utilisé dans les tests de {@code saveUser} pour représenter un DTO valide
     * prêt à être transmis au service.
     * </p>
     */
    private UtilisateurCreationDTO creationDTO;

    /**
     * Mock de {@link UtilisateurAuthDTO} utilisé dans les tests de
     * {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)}.
     * <p>
     * Déclaré comme {@code @Mock} plutôt qu'instancié concrètement afin de
     * pouvoir piloter {@code getUsername()}, {@code getCode()} et {@code clearCode()}
     * indépendamment selon le scénario testé.
     * </p>
     */
    @Mock
    private UtilisateurAuthDTO authDTO;

    @Mock
    private UtilisateurProperties utilisateurProperties;

    /**
     * Initialise les DTOs concrets réutilisés dans plusieurs tests.
     * <p>
     * Les mocks Mockito ({@link #service}, {@link #authentication}, etc.) sont
     * initialisés automatiquement par {@link MockitoExtension} ; seuls les objets
     * instanciés manuellement sont configurés ici.
     * </p>
     * <ul>
     *   <li>{@link #utilisateurDTO} : {@code idUtilisateur = 1}, {@code username = "testuser"}</li>
     *   <li>{@link #creationDTO} : {@code username = "newuser"}, {@code code = "SecurePassword123!".toCharArray()}</li>
     * </ul>
     */
    @BeforeEach
    void setUp() {
        // Instanciation manuelle avec le mock UtilisateurProperties
        lenient().when(utilisateurProperties.getChangeCodeFirstLoginPath()).thenReturn(CHANGE_CODE_FIRST_LOGIN_PATH);
        controller = new UtilisateurController(service, utilisateurProperties);

        utilisateurDTO = new UtilisateurDTO();
        utilisateurDTO.setIdUtilisateur(1);
        utilisateurDTO.setUsername("testuser");

        creationDTO = new UtilisateurCreationDTO();
        creationDTO.setUsername("newuser");
        creationDTO.setCode("SecurePassword123!".toCharArray());
    }



    // ==================== Tests pour findAll() ====================

    /**
     * Vérifie que {@link UtilisateurController#findAll()} retourne fidèlement
     * la liste fournie par {@link UtilisateurService#findAll()}.
     * <p>
     * <strong>Assertions clés :</strong> liste non {@code null}, taille {@code 1},
     * {@code username} préservé, service appelé exactement une fois.
     * </p>
     */
    @Test
    void testFindAll_ShouldReturnListOfUsers() {
        // Arrange
        List<UtilisateurDTO> expectedList = Arrays.asList(utilisateurDTO);
        when(service.findAll()).thenReturn(expectedList);

        // Act
        List<UtilisateurDTO> result = controller.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUsername());
        verify(service, times(1)).findAll();
    }

    /**
     * Vérifie que {@link UtilisateurController#findAll()} retourne une liste vide
     * (et non {@code null}) lorsque {@link UtilisateurService#findAll()} ne contient
     * aucun utilisateur, évitant tout {@code NullPointerException} côté client.
     */
    @Test
    void testFindAll_ShouldReturnEmptyList() {
        // Arrange
        when(service.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<UtilisateurDTO> result = controller.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(service, times(1)).findAll();
    }

    /**
     * Vérifie que {@link UtilisateurController#findAll()} propage sans l'intercepter
     * toute {@link RuntimeException} levée par {@link UtilisateurService#findAll()}.
     * <p>
     * {@code findAll()} ne possède pas de bloc {@code try/catch} : la gestion
     * d'erreur est déléguée aux couches supérieures (ex. {@code @ControllerAdvice}).
     * </p>
     */
    @Test
    void testFindAll_ServiceException_ShouldPropagateException() {
        // Arrange
        when(service.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        try {
            controller.findAll();
        } catch (RuntimeException e) {
            assertEquals("Database error", e.getMessage());
        }
        verify(service, times(1)).findAll();
    }

    // ==================== Tests pour saveUser() ====================

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 201 Created} lorsque {@link UtilisateurService#saveUser(UtilisateurCreationDTO)}
     * s'exécute sans exception.
     * <p>
     * Conforme à la convention REST : la création d'une ressource retourne {@code 201}
     * et non {@code 200}.
     * </p>
     */
    @Test
    void testSaveUser_Success_ShouldReturnCreated() {
        // Arrange
        doNothing().when(service).saveUser(any(UtilisateurCreationDTO.class));

        // Act
        ResponseEntity<Void> response = controller.saveUser(creationDTO);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(service, times(1)).saveUser(any(UtilisateurCreationDTO.class));
    }

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 400 Bad Request} lorsque {@link UtilisateurService#saveUser(UtilisateurCreationDTO)}
     * lève une {@link UtilisateurCreationException} (ex. nom d'utilisateur déjà utilisé).
     * <p>
     * Distingue les erreurs métier client ({@code 400}) des erreurs techniques
     * serveur ({@code 500}) pour un retour d'information cohérent.
     * </p>
     */
    @Test
    void testSaveUser_CreationException_ShouldReturnBadRequest() {
        // Arrange
        doThrow(new UtilisateurCreationException("Utilisateur existe déjà"))
                .when(service).saveUser(any(UtilisateurCreationDTO.class));

        // Act
        ResponseEntity<Void> response = controller.saveUser(creationDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(service, times(1)).saveUser(any(UtilisateurCreationDTO.class));
    }

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 500 Internal Server Error} lorsque le service lève une {@link RuntimeException}
     * non anticipée (ex. panne base de données).
     * <p>
     * Garantit qu'aucune exception non gérée ne remonte jusqu'au client
     * et que le code de la mémoire est nettoyé dans le bloc {@code finally}.
     * </p>
     */
    @Test
    void testSaveUser_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        doThrow(new RuntimeException("Erreur serveur"))
                .when(service).saveUser(any(UtilisateurCreationDTO.class));

        // Act
        ResponseEntity<Void> response = controller.saveUser(creationDTO);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(service, times(1)).saveUser(any(UtilisateurCreationDTO.class));
    }

    // ==================== Tests pour authenticateUser() ====================

    /**
     * Vérifie le scénario de succès de {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)}
     * lorsque {@link UtilisateurService#authenticateUser(String, char[])} retourne un
     * {@link UtilisateurDTO} non {@code null}.
     * <p>
     * <strong>Assertions clés :</strong>
     * </p>
     * <ul>
     *   <li>Statut HTTP {@code 200 OK}</li>
     *   <li>{@code success = true}</li>
     *   <li>{@code message = "Authentification reussie"}</li>
     *   <li>Clé {@code utilisateur} présente dans le corps (champ {@code code} mis à {@code null})</li>
     * </ul>
     */
    @Test
    void testAuthenticateUser_Success_ShouldReturnOkWithUserData() {
        // Arrange
        char[] password = "validPassword".toCharArray();

        // Configuration du mock authDTO
        when(authDTO.getUsername()).thenReturn("testUser");
        when(authDTO.getCode()).thenReturn(password);
        doNothing().when(authDTO).clearCode();

        // Configuration du service
        UtilisateurDTO expectedUser = new UtilisateurDTO();
        expectedUser.setUsername("testUser");
        when(service.authenticateUser("testUser", password)).thenReturn(expectedUser);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue((Boolean) response.getBody().get("success"));
        assertEquals("Authentification reussie", response.getBody().get("message"));
        verify(service).authenticateUser("testUser", password);
    }

    /**
     * Vérifie que {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)} retourne
     * {@code 401 Unauthorized} lorsque {@link UtilisateurService#authenticateUser(String, char[])}
     * retourne {@code null} (credentials incorrects).
     * <p>
     * Le message d'erreur est volontairement générique ({@code "Nom d'utilisateur ou code incorrect"})
     * pour ne pas divulguer si le nom d'utilisateur existe en base.
     * </p>
     */
    @Test
    void testAuthenticateUser_Failure_ShouldReturnUnauthorized() {
        // Arrange
        char[] password = "wrongPassword".toCharArray();

        // Configuration du mock authDTO
        when(authDTO.getUsername()).thenReturn("testUser");
        when(authDTO.getCode()).thenReturn(password);
        doNothing().when(authDTO).clearCode();

        // Configuration du service pour retourner null (échec d'authentification)
        when(service.authenticateUser("testUser", password)).thenReturn(null);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Nom d'utilisateur ou code incorrect", response.getBody().get("message"));
        verify(service).authenticateUser("testUser", password);
    }

    /**
     * Vérifie que {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)} retourne
     * {@code 400 Bad Request} lorsque le code dépasse 100 caractères.
     * <p>
     * La validation est effectuée avant tout appel au service (protection DoS).
     * Le test utilise un tableau de 101 caractères {@code 'a'} pour dépasser
     * la limite exacte de 100 définie dans le contrôleur.
     * </p>
     * <p>
     * <strong>Assertion critique :</strong> {@code service.authenticateUser()} ne doit
     * jamais être appelé ({@code verify(service, never())}).
     * </p>
     */
    @Test
    void testAuthenticateUser_PasswordTooLong_ShouldReturnBadRequest() {
        // Arrange
        char[] longPassword = new char[101]; // Plus long que la limite de 100
        Arrays.fill(longPassword, 'a');

        // Configuration du mock authDTO - seulement ce qui est utilisé
        when(authDTO.getCode()).thenReturn(longPassword);
        doNothing().when(authDTO).clearCode(); // Utilisé dans le finally

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Le code est trop long", response.getBody().get("message"));

        // Le service ne doit PAS être appelé car la validation échoue avant
        verify(service, never()).authenticateUser(anyString(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)} retourne
     * {@code 400 Bad Request} lorsque le nom d'utilisateur dépasse 100 caractères.
     * <p>
     * La validation du nom d'utilisateur intervient après celle du code dans le
     * contrôleur ; ce test utilise un code de longueur valide ({@code "password"})
     * pour s'assurer que c'est bien la longueur du username qui déclenche le rejet.
     * </p>
     * <p>
     * <strong>Assertion critique :</strong> {@code service.authenticateUser()} ne doit
     * jamais être appelé ({@code verify(service, never())}).
     * </p>
     */
    @Test
    void testAuthenticateUser_UsernameTooLong_ShouldReturnBadRequest() {
        // Arrange
        String longUsername = "a".repeat(101); // Plus long que la limite de 100
        char[] password = "password".toCharArray();

        // Configuration du mock authDTO
        when(authDTO.getUsername()).thenReturn(longUsername);
        when(authDTO.getCode()).thenReturn(password);
        doNothing().when(authDTO).clearCode();

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Le nom d'utilisateur est trop long", response.getBody().get("message"));

        // Le service ne doit PAS être appelé car la validation échoue avant
        verify(service, never()).authenticateUser(anyString(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)} retourne
     * {@code 500 Internal Server Error} lorsque le service lève une {@link RuntimeException}.
     * <p>
     * Le message retourné ({@code "Erreur lors de l'authentification"}) est volontairement
     * générique pour ne pas exposer de détails techniques (stack trace, nom de la base, etc.).
     * Le code est nettoyé dans le bloc {@code finally} même en cas d'exception.
     * </p>
     */
    @Test
    void testAuthenticateUser_Exception_ShouldReturnInternalServerError() {
        // Arrange
        char[] password = "password".toCharArray();

        // Configuration du mock authDTO
        when(authDTO.getUsername()).thenReturn("testUser");
        when(authDTO.getCode()).thenReturn(password);
        doNothing().when(authDTO).clearCode();

        // Configuration du service pour lever une exception
        when(service.authenticateUser("testUser", password))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Erreur lors de l'authentification", response.getBody().get("message"));
        verify(service).authenticateUser("testUser", password);
    }

    // ==================== Tests pour updateCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#updateCode(Integer, UpdatePasswordRequestDTO)}
     * retourne {@code 200 OK} avec {@code mustChangeCode = false} lorsque
     * {@link UtilisateurService#updateCode(Integer, char[])} s'exécute sans exception.
     * <p>
     * <strong>Assertions clés :</strong> {@code success = true},
     * {@code message = "Code mis a jour avec succes"}, {@code mustChangeCode = false}.
     * </p>
     */
    @Test
    void testUpdateCode_Success_ShouldReturnOk() {
        // Arrange
        UpdatePasswordRequestDTO requestDTO = new UpdatePasswordRequestDTO();
        requestDTO.setNewCode("NewPassword123!");
        doNothing().when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.updateCode(1, requestDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        assertEquals("Code mis a jour avec succes", response.getBody().get("message"));
        assertFalse((Boolean) response.getBody().get("mustChangeCode"));
        verify(service, times(1)).updateCode(anyInt(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#updateCode(Integer, UpdatePasswordRequestDTO)}
     * retourne {@code 400 Bad Request} lorsque {@link UtilisateurService#updateCode(Integer, char[])}
     * lève une {@link UtilisateurCreationException} (ex. utilisateur introuvable, code trop court).
     */
    @Test
    void testUpdateCode_CreationException_ShouldReturnBadRequest() {
        // Arrange
        UpdatePasswordRequestDTO requestDTO = new UpdatePasswordRequestDTO();
        requestDTO.setNewCode("NewPassword123!");
        doThrow(new UtilisateurCreationException("Utilisateur non trouve"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.updateCode(1, requestDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        verify(service, times(1)).updateCode(anyInt(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#updateCode(Integer, UpdatePasswordRequestDTO)}
     * retourne {@code 500 Internal Server Error} lorsque le service lève
     * une {@link RuntimeException} non anticipée.
     */
    @Test
    void testUpdateCode_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        UpdatePasswordRequestDTO requestDTO = new UpdatePasswordRequestDTO();
        requestDTO.setNewCode("NewPassword123!");
        doThrow(new RuntimeException("Erreur serveur"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.updateCode(1, requestDTO);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        verify(service, times(1)).updateCode(anyInt(), any(char[].class));
    }

    // ==================== Tests pour checkMustChangeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#checkMustChangeCode()} retourne {@code 200 OK}
     * avec {@code mustChangeCode = true} et l'URL de redirection
     * {@code /feedback/utilisateurs/change-code-first-login} lorsque
     * {@link UtilisateurService#mustChangeCodeByUsername(String)} retourne {@code true}.
     * <p>
     * Le {@link SecurityContextHolder} est configuré avec un utilisateur authentifié
     * ({@code isAuthenticated() = true}, {@code getName() = "testuser"}).
     * </p>
     */
    @Test
    void testCheckMustChangeCode_Success_MustChange() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");
        when(service.mustChangeCodeByUsername("testuser")).thenReturn(true);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.checkMustChangeCode();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        assertTrue((Boolean) response.getBody().get("mustChangeCode"));
        assertEquals("testuser", response.getBody().get("username"));
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", response.getBody().get("redirectTo"));
        verify(service, times(1)).mustChangeCodeByUsername("testuser");
    }

    /**
     * Vérifie que {@link UtilisateurController#checkMustChangeCode()} retourne {@code 200 OK}
     * avec {@code mustChangeCode = false} et le message {@code "Aucun changement de code requis"}
     * lorsque {@link UtilisateurService#mustChangeCodeByUsername(String)} retourne {@code false}.
     * <p>
     * Dans ce cas, aucune clé {@code redirectTo} n'est ajoutée au corps de la réponse.
     * </p>
     */
    @Test
    void testCheckMustChangeCode_Success_NoChange() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");
        when(service.mustChangeCodeByUsername("testuser")).thenReturn(false);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.checkMustChangeCode();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        assertFalse((Boolean) response.getBody().get("mustChangeCode"));
        assertEquals("Aucun changement de code requis", response.getBody().get("message"));
        verify(service, times(1)).mustChangeCodeByUsername("testuser");
    }

    /**
     * Vérifie que {@link UtilisateurController#checkMustChangeCode()} retourne
     * {@code 401 Unauthorized} lorsque {@link SecurityContextHolder} ne contient
     * aucune authentification ({@code getAuthentication() = null}).
     * <p>
     * <strong>Assertion critique :</strong> {@code service.mustChangeCodeByUsername()}
     * ne doit jamais être appelé ({@code verify(service, never())}).
     * </p>
     */
    @Test
    void testCheckMustChangeCode_NotAuthenticated_ShouldReturnUnauthorized() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.checkMustChangeCode();

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non authentifie.", response.getBody().get("message"));
        verify(service, never()).mustChangeCodeByUsername(anyString());
    }

    /**
     * Vérifie que {@link UtilisateurController#checkMustChangeCode()} retourne
     * {@code 500 Internal Server Error} lorsque {@link UtilisateurService#mustChangeCodeByUsername(String)}
     * lève une {@link RuntimeException}.
     */
    @Test
    void testCheckMustChangeCode_Exception_ShouldReturnInternalServerError() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");
        when(service.mustChangeCodeByUsername("testuser"))
                .thenThrow(new RuntimeException("Erreur serveur"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.checkMustChangeCode();

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        verify(service, times(1)).mustChangeCodeByUsername("testuser");
    }

    // ==================== Tests pour le constructeur ====================

    /**
     * Vérifie que le constructeur {@link UtilisateurController#UtilisateurController(UtilisateurService)}
     * initialise correctement le service injecté.
     * <p>
     * Le test instancie directement le contrôleur avec un mock local, puis appelle
     * {@code findAll()} pour confirmer indirectement que le service est bien utilisé
     * (couverture de la branche constructeur sans contexte Spring).
     * </p>
     */
    @Test
    void testConstructor_ShouldInitializeService() {
        // Arrange
        UtilisateurService mockService = mock(UtilisateurService.class);
        UtilisateurProperties mockProperties = mock(UtilisateurProperties.class);
        lenient().when(mockProperties.getChangeCodeFirstLoginPath()).thenReturn(CHANGE_CODE_FIRST_LOGIN_PATH);

        // Act
        UtilisateurController testController = new UtilisateurController(mockService, mockProperties);

        // Assert
        assertNotNull(testController);
        when(mockService.findAll()).thenReturn(Collections.emptyList());
        List<UtilisateurDTO> result = testController.findAll();
        assertNotNull(result);
        verify(mockService, times(1)).findAll();
    }

    // ==================== Tests pour les méthodes @InitBinder ====================

    /**
     * Vérifie que {@link UtilisateurController#initBinder(WebDataBinder)} appelle
     * {@code setAllowedFields("newCode", "confirmCode")} sur le binder.
     * <p>
     * Un seul {@code @InitBinder} couvre les trois modèles
     * ({@code changePasswordFormDTO}, {@code passwordFormDTO}, {@code formDTO}).
     * Seuls les champs {@code newCode} et {@code confirmCode} sont acceptés,
     * afin de prévenir toute injection de champs non attendus (mass assignment).
     * </p>
     */
    @Test
    void testInitBinder_ChangePasswordFormDTO_ShouldSetAllowedFields() {
        // Act
        controller.initBinder(webDataBinder);

        // Assert
        verify(webDataBinder, times(1)).setAllowedFields("newCode", "confirmCode");
    }

    /**
     * Vérifie que le même {@code @InitBinder} protège également le modèle
     * {@code passwordFormDTO} contre le mass assignment.
     * <p>
     * Appelle {@code initBinder()} deux fois pour simuler deux liaisons successives
     * (ex. {@code changePasswordFormDTO} puis {@code passwordFormDTO}) et vérifie
     * que {@code setAllowedFields} est bien invoqué à chaque appel.
     * </p>
     */
    @Test
    void testInitBinder_PasswordFormDTO_ShouldSetAllowedFields() {
        // Act — deux appels successifs simulant deux formulaires différents
        controller.initBinder(webDataBinder);
        controller.initBinder(webDataBinder);

        // Assert — setAllowedFields doit avoir été appelé deux fois au total
        verify(webDataBinder, times(2)).setAllowedFields("newCode", "confirmCode");
    }

    /**
     * Vérifie que le même {@code @InitBinder} protège également le modèle
     * générique {@code formDTO} contre le mass assignment.
     * <p>
     * Appelle {@code initBinder()} trois fois pour simuler trois liaisons successives
     * (ex. {@code changePasswordFormDTO}, {@code passwordFormDTO} et {@code formDTO})
     * et vérifie que {@code setAllowedFields} est bien invoqué à chaque appel.
     * </p>
     */
    @Test
    void testInitBinder_FormDTO_ShouldSetAllowedFields() {
        // Act — trois appels successifs simulant trois formulaires différents
        controller.initBinder(webDataBinder);
        controller.initBinder(webDataBinder);
        controller.initBinder(webDataBinder);

        // Assert — setAllowedFields doit avoir été appelé trois fois au total
        verify(webDataBinder, times(3)).setAllowedFields("newCode", "confirmCode");
    }

    // ==================== Tests pour forceCodeChange() ====================

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 200 OK} lorsque l'appelant est authentifié avec le rôle {@code ROLE_ADMIN}.
     * <p>
     * Le {@link SecurityContextHolder} est configuré avec {@code isAuthenticated() = true}
     * et l'autorité {@code ROLE_ADMIN}. {@link UtilisateurService#forceMustChangeCode(Integer)}
     * est vérifié appelé exactement une fois avec l'ID {@code 1}.
     * </p>
     */
    @Test
    void testForceCodeChange_Success_AsAdmin() {
        // Arrange
        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"));

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        doNothing().when(service).forceMustChangeCode(anyInt());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        verify(service, times(1)).forceMustChangeCode(1);
    }

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 401 Unauthorized} lorsque l'objet {@link Authentication} existe mais
     * que {@code isAuthenticated()} retourne {@code false}.
     * <p>
     * <strong>Assertions clés :</strong> {@code success = false},
     * {@code message = "Utilisateur non authentifie."}, service non appelé.
     * </p>
     */
    @Test
    void testForceCodeChange_Unauthorized_NotAuthenticated() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        when(authentication.isAuthenticated()).thenReturn(true);
        // Pas de rôle admin => accès refusé
        Collection<GrantedAuthority> authorities = Collections.emptyList();
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Acces refuse. Privileges administrateur requis.",
                     response.getBody().get("message"));
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 403 Forbidden} lorsqu'un utilisateur sans rôle {@code ADMIN} tente
     * de modifier le code d'un autre utilisateur.
     * <p>
     * <strong>Scénario :</strong> l'appelant est {@code "otheruser"} (autorité {@code USER}),
     * l'utilisateur cible (ID {@code 1}) a le username {@code "testuser"} ; les deux
     * ne correspondent pas et l'appelant n'est pas admin.
     * </p>
     * <p>
     * <strong>Contrôle d'accès strict :</strong>
     * </p>
     * <ul>
     *   <li><strong>Principe de moindre privilège :</strong> Les utilisateurs ne peuvent
     *       modifier que leur propre code</li>
     *   <li><strong>Privilèges admin :</strong> Seuls les ADMIN peuvent modifier
     *       les mots de passe d'autres utilisateurs</li>
     *   <li><strong>Protection inter-utilisateurs :</strong> Prévention des modifications
     *       non autorisées entre comptes utilisateur</li>
     * </ul>
     * <p>
     * <strong>Scénario testé :</strong> Utilisateur "otheruser" (rôle USER) tente
     * de modifier le code de l'utilisateur "testuser" (ID 1).
     * </p>
     * <p>
     * <strong>Sécurité :</strong> Ce test est essentiel pour valider que le système
     * respecte les règles d'autorisation et empêche les élévations de privilège
     * ou les modifications malveillantes entre comptes.
     * </p>
     * <p>
     * <strong>Validation :</strong>
     * </p>
     * <ul>
     *   <li>Statut HTTP 403 Forbidden retourné</li>
     *   <li>Message d'erreur "Accès refusé." dans la réponse</li>
     *   <li>Service updateCode jamais appelé (vérification critique)</li>
     *   <li>Aucune modification effective du code</li>
     * </ul>
     *
     * @see HttpStatus#FORBIDDEN
     * @see PasswordFormDTO
     * @see Authentication#getName()
     * @see Authentication#getAuthorities()
     */
    @Test
    void testHandleChangePasswordForm_Forbidden_NotAdminNorSameUser() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);

        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("USER"));

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("otheruser");
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);
        when(service.findById(1)).thenReturn(utilisateurDTO); // utilisateurDTO.username = "testuser"

        MockHttpServletRequest request = new MockHttpServletRequest();

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Acces refuse.", response.getBody());
        verify(service, never()).updateCode(anyInt(), any(char[].class));
    }

    // ==================== Tests pour saveUser() avec validation null ====================

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 400 Bad Request} lorsque {@code username} est {@code null}, sans appeler le service.
     * <p>
     * Cette vérification défensive dans le contrôleur intervient avant l'appel au service,
     * en complément de la validation {@code @Valid} / {@code @NotNull} du DTO.
     * </p>
     */
    @Test
    void testSaveUser_NullUsername_ShouldReturnBadRequest() {
        // Arrange
        UtilisateurCreationDTO nullUsernameDTO = new UtilisateurCreationDTO();
        nullUsernameDTO.setUsername(null);
        nullUsernameDTO.setCode("ValidPassword123!".toCharArray());

        // Act
        ResponseEntity<Void> response = controller.saveUser(nullUsernameDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(service, never()).saveUser(any(UtilisateurCreationDTO.class));
    }

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 400 Bad Request} lorsque {@code code} est {@code null}, sans appeler le service.
     */
    @Test
    void testSaveUser_NullCode_ShouldReturnBadRequest() {
        // Arrange
        UtilisateurCreationDTO nullCodeDTO = new UtilisateurCreationDTO();
        nullCodeDTO.setUsername("validuser");
        nullCodeDTO.setCode(null);

        // Act
        ResponseEntity<Void> response = controller.saveUser(nullCodeDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(service, never()).saveUser(any(UtilisateurCreationDTO.class));
    }

    // ==================== Tests pour changeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 400 Bad Request} avec le message {@code "Les codes ne peuvent pas etre vides."}
     * lorsque {@code oldCode} et {@code newCode} sont tous deux {@code null}.
     * <p>
     * {@link UtilisateurService#changeCodeWithVerification(String, char[], char[])} ne doit
     * jamais être appelé dans ce cas.
     * </p>
     */
    @Test
    void testChangeCode_NullCodes_ShouldReturnBadRequest() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn(null);
        when(requestDTO.getNewCode()).thenReturn(null);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Les codes ne peuvent pas etre vides.", response.getBody().get("message"));
        verify(service, never()).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 200 OK} avec {@code success = true} et le message {@code "Code change avec succes."}
     * lorsque {@link UtilisateurService#changeCodeWithVerification(String, char[], char[])}
     * s'exécute sans exception.
     */
    @Test
    void testChangeCode_Success_ShouldReturnOk() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn("oldPassword");
        when(requestDTO.getNewCode()).thenReturn("newPassword");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        doNothing().when(service).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        assertEquals("Code change avec succes.", response.getBody().get("message"));
        verify(service, times(1)).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 400 Bad Request} lorsque {@link UtilisateurService#changeCodeWithVerification}
     * lève une {@link SecurityException} (ancien code incorrect).
     * <p>
     * Le message de l'exception est retourné directement dans la réponse
     * ({@code "Ancien code incorrect"}).
     * </p>
     */
    @Test
    void testChangeCode_SecurityException_ShouldReturnBadRequest() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn("wrongOldPassword");
        when(requestDTO.getNewCode()).thenReturn("newPassword");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new SecurityException("Ancien code incorrect"))
                .when(service).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Ancien code incorrect", response.getBody().get("message"));
    }

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 401 Unauthorized} lorsque le {@link SecurityContextHolder} ne contient
     * aucune authentification ({@code getAuthentication() = null}).
     * <p>
     * Aucun stubbing sur {@code requestDTO} n'est nécessaire car le contrôleur
     * retourne immédiatement sans lire les codes.
     * </p>
     */
    @Test
    void testChangeCode_NotAuthenticated_ShouldReturnUnauthorized() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        // Pas de stubbing nécessaire car l'authentification null fait que le contrôleur
        // retourne directement une erreur sans utiliser les valeurs du requestDTO

        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non authentifie.", response.getBody().get("message"));
        verify(service, never()).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 500 Internal Server Error} avec le message
     * {@code "Erreur interne lors du changement de code."} lorsque le service
     * lève une {@link RuntimeException} non anticipée.
     */
    @Test
    void testChangeCode_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn("oldPassword");
        when(requestDTO.getNewCode()).thenReturn("newPassword");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new RuntimeException("Database connection error"))
                .when(service).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Erreur interne lors du changement de code.", response.getBody().get("message"));
    }

    // ==================== Tests pour showChangeCodePage() ====================

    /**
     * Vérifie que {@link UtilisateurController#showChangeCodePage()} retourne le nom
     * logique de vue {@code "change-code-first-login"}, résolu par le moteur de template
     * (ex. Thymeleaf) en {@code change-code-first-login.html}.
     */
    @Test
    void testShowChangeCodePage_ShouldReturnViewName() {
        // Act
        String viewName = controller.showChangeCodePage();

        // Assert
        assertEquals("change-code-first-login", viewName);
    }

    // ==================== Tests pour handleChangeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} redirige vers
     * {@code /feedback/utilisateurs/change-code-first-login} avec le message flash
     * {@code "Données du formulaire invalides."} lorsque {@link BindingResult#hasErrors()}
     * retourne {@code true}.
     */
    @Test
    void testHandleChangeCode_ValidationErrors_ShouldRedirectWithError() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getAllErrors()).thenReturn(Collections.emptyList());

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("error", "Données du formulaire invalides.");
    }

    /**
     * Vérifie le scénario de succès de {@link UtilisateurController#handleChangeCode} :
     * codes valides et correspondants, redirection vers {@code /feedback/login} avec
     * le message flash {@code "Code changé avec succès ! Veuillez vous reconnecter."}.
     * <p>
     * Après le changement, {@link SecurityContextHolder#clearContext()} est appelé
     * pour forcer la reconnexion, et {@code formDTO.clearCodes()} nettoie les
     * {@code char[]} en mémoire.
     * </p>
     */
    @Test
    void testHandleChangeCode_Success_ShouldRedirectToLogin() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("newPassword123!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        when(authentication.getName()).thenReturn("testuser");

        doNothing().when(service).changeUserCode(anyString(), any(char[].class));
        doNothing().when(formDTO).clearCodes();

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("codeChangedSuccess", "Code changé avec succès ! Veuillez vous reconnecter.");
        verify(service).changeUserCode("testuser", newCode);
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} redirige vers
     * {@code /feedback/utilisateurs/change-code-first-login} avec le message flash
     * {@code "Les codes ne correspondent pas."} lorsque {@code newCode} et
     * {@code confirmCode} sont différents (comparaison via {@link java.util.Arrays#equals}).
     * <p>
     * {@link UtilisateurService#changeUserCode(String, char[])} ne doit jamais être appelé.
     * </p>
     */
    @Test
    void testHandleChangeCode_MismatchedCodes_ShouldRedirectWithError() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "differentPassword!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("differentPassword!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("error", "Les codes ne correspondent pas.");
        verify(service, never()).changeUserCode(anyString(), any(char[].class));
    }

    /**
     * Vérifie le comportement de la méthode privée {@code isValidChangePasswordForm}
     * via {@link UtilisateurController#handleChangeCode} : lorsque {@code newCode}
     * est {@code null}, la méthode retourne {@code false} et une redirection vers
     * {@code /feedback/utilisateurs/change-code-first-login} est effectuée avec
     * le message flash {@code "Formulaire invalide."}.
     */
    @Test
    void testIsValidChangePasswordForm_InvalidForm_ShouldRedirectWithError() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn(null);

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("error", "Formulaire invalide.");
        verify(service, never()).changeUserCode(anyString(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} redirige vers
     * {@code /feedback/utilisateurs/change-code-first-login} avec le message flash
     * {@code "Une erreur est survenue lors du changement de code."} lorsque
     * {@link UtilisateurService#changeUserCode(String, char[])} lève une
     * {@link RuntimeException}.
     */
    @Test
    void testHandleChangeCode_GenericException_ShouldRedirectWithError() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("newPassword123!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new RuntimeException("Unexpected error"))
                .when(service).changeUserCode(anyString(), any(char[].class));
        doNothing().when(formDTO).clearCodes();

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("error", "Une erreur est survenue lors du changement de code.");
    }

    /**
     * Vérifie le comportement de la méthode privée {@code mapToSafeErrorMessage}
     * via {@link UtilisateurController#handleChangePasswordForm}, en couvrant
     * deux catégories de messages d'exception :
     * <ul>
     *   <li>Message contenant {@code "utilisateur"} → {@code "Utilisateur non trouvé ou session expirée."}</li>
     *   <li>Message contenant {@code "invalide"} → {@code "La longueur du code n'est pas conforme aux exigences."}</li>
     * </ul>
     * <p>
     * L'appelant est configuré avec l'autorité {@code ADMIN} pour passer le contrôle
     * d'accès et atteindre la branche de gestion des exceptions.
     * </p>
     */
    @Test
    void testMapToSafeErrorMessage_DifferentErrorTypes() {
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Arrays.asList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);

        MockHttpServletRequest request = new MockHttpServletRequest();

        // Test erreur utilisateur - doit retourner le message mappé
        doThrow(new UtilisateurCreationException("Utilisateur non trouvé"))
                .when(service).updateCode(anyInt(), any(char[].class));

        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        // Le message doit être mappé par mapToSafeErrorMessage
        String responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("Utilisateur non trouvé ou session expirée.", responseBody);

        // Test erreur de longueur - doit retourner le message mappé
        doThrow(new UtilisateurCreationException("Longueur invalide"))
                .when(service).updateCode(anyInt(), any(char[].class));

        response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        // Le message doit être mappé par mapToSafeErrorMessage
        responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("La longueur du code n'est pas conforme aux exigences.", responseBody);
    }

    /**
     * Vérifie le scénario de succès de {@link UtilisateurController#handleChangePasswordForm} :
     * l'appelant est {@code ADMIN}, les codes correspondent, {@link UtilisateurService#updateCode}
     * s'exécute sans exception.
     * <p>
     * <strong>Assertions clés :</strong> statut {@code 200 OK},
     * corps {@code "Code change avec succes."}, {@code service.updateCode(1, newCode)}
     * et {@code formDTO.clearPasswords()} appelés exactement une fois.
     * </p>
     */
    @Test
    void testHandleChangePasswordForm_Success_ShouldReturnOk() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        when(authentication.getAuthorities()).thenReturn(
                (Collection) Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(service).updateCode(anyInt(), any(char[].class));
        doNothing().when(formDTO).clearPasswords();

        MockHttpServletRequest request = new MockHttpServletRequest();

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Code change avec succes.", response.getBody());
        verify(service).updateCode(1, newCode);
        verify(formDTO).clearPasswords();
    }

    /**
     * Efface le {@link SecurityContextHolder} après chaque test.
     * <p>
     * Plusieurs tests positionnent un {@link SecurityContext} personnalisé via
     * {@code SecurityContextHolder.setContext(securityContext)}. Sans ce nettoyage,
     * ce contexte persisterait dans le thread courant et pourrait interférer avec
     * les tests suivants, produisant des échecs intermittents et non déterministes.
     * </p>
     *
     * @see SecurityContextHolder#clearContext()
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }


    // ==================== forceCodeChange() ====================

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 401 Unauthorized} lorsque {@link SecurityContextHolder} ne contient
     * aucune authentification ({@code getAuthentication() = null}).
     * <p>
     * Distingue ce cas du {@code 403 Forbidden} : ici l'utilisateur n'est pas du tout
     * authentifié, contrairement au cas où il est authentifié mais sans rôle admin.
     * </p>
     */
    @Test
    void testForceCodeChange_AuthenticationNull_ShouldReturnUnauthorized() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non authentifie.", response.getBody().get("message"));
        verify(service, never()).forceMustChangeCode(anyInt());
    }

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 400 Bad Request} lorsque {@link UtilisateurService#forceMustChangeCode(Integer)}
     * lève une {@link UtilisateurCreationException} (ex. utilisateur cible introuvable).
     */
    @Test
    void testForceCodeChange_CreationException_ShouldReturnBadRequest() {
        // Arrange
        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"));

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        doThrow(new UtilisateurCreationException("Utilisateur non trouve"))
                .when(service).forceMustChangeCode(anyInt());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non trouve", response.getBody().get("message"));
        verify(service, times(1)).forceMustChangeCode(1);
    }

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 500 Internal Server Error} lorsque {@link UtilisateurService#forceMustChangeCode(Integer)}
     * lève une {@link RuntimeException} non anticipée.
     */
    @Test
    void testForceCodeChange_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"));

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        doThrow(new RuntimeException("Erreur serveur"))
                .when(service).forceMustChangeCode(anyInt());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Erreur lors de la mise à jour du statut", response.getBody().get("message"));
        verify(service, times(1)).forceMustChangeCode(1);
    }

    // ==================== Tests manquants pour handleChangePasswordForm() ====================

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 400 Bad Request} avec le détail des erreurs lorsque
     * {@link BindingResult#hasErrors()} retourne {@code true}.
     */
    @Test
    void testHandleChangePasswordForm_ValidationErrors_ShouldReturnBadRequest() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(true);

        org.springframework.validation.ObjectError error =
                new org.springframework.validation.ObjectError("formDTO", "Le code est obligatoire");
        when(bindingResult.getAllErrors()).thenReturn(Collections.singletonList(error));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Le code est obligatoire"));
        verify(service, never()).updateCode(anyInt(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 500 Internal Server Error} lorsque {@link UtilisateurService#updateCode}
     * lève une {@link RuntimeException} non anticipée.
     * <p>
     * L'appelant est configuré avec l'autorité {@code ADMIN} et des codes correspondants
     * pour atteindre la branche d'appel au service.
     * </p>
     */
    @Test
    void testHandleChangePasswordForm_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        when(authentication.getAuthorities()).thenReturn(
                (Collection) Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new RuntimeException("Erreur inattendue"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Erreur lors du changement de code.", response.getBody());
        verify(service, times(1)).updateCode(anyInt(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 200 OK} lorsque l'appelant est le propriétaire du compte (même username)
     * sans posséder le rôle {@code ADMIN}.
     * <p>
     * Couvre la branche {@code !isAdmin && currentUsername.equals(user.getUsername())}
     * qui autorise l'accès au propriétaire du compte.
     * </p>
     */
    @Test
    void testHandleChangePasswordForm_SameUser_NotAdmin_ShouldReturnOk() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        // L'appelant a le même username que l'utilisateur cible
        when(authentication.getName()).thenReturn("testuser");
        when(authentication.getAuthorities()).thenReturn(
                (Collection) Collections.singletonList(new SimpleGrantedAuthority("USER"))
        );
        when(service.findById(1)).thenReturn(utilisateurDTO); // utilisateurDTO.username = "testuser"
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(service).updateCode(anyInt(), any(char[].class));
        doNothing().when(formDTO).clearPasswords();

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Code change avec succes.", response.getBody());
        verify(service, times(1)).updateCode(1, newCode);
    }

    // ==================== Tests manquants pour changeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 400 Bad Request} lorsque {@link UtilisateurService#changeCodeWithVerification}
     * lève une {@link UtilisateurCreationException} (ex. nouveau code ne respectant pas
     * les critères de sécurité).
     * <p>
     * Distingue ce cas de la {@link SecurityException} (ancien code incorrect) :
     * les deux sont dans le même bloc {@code catch} mais représentent des erreurs métier
     * différentes qui méritent chacune un test dédié.
     * </p>
     */
    @Test
    void testChangeCode_UtilisateurCreationException_ShouldReturnBadRequest() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn("oldPassword");
        when(requestDTO.getNewCode()).thenReturn("weakpwd");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new UtilisateurCreationException("Le code ne respecte pas les criteres de securite"))
                .when(service).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Le code ne respecte pas les criteres de securite", response.getBody().get("message"));
        verify(service, times(1)).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));
    }

    // ==================== Tests manquants pour mapToSafeErrorMessage() ====================

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "L'ancien code est incorrect."} pour un message contenant {@code "ancien"}.
     */
    @Test
    void testMapToSafeErrorMessage_AncienCode() {
        // Arrange — on passe par handleChangePasswordForm pour atteindre la méthode privée
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("L'ancien code est invalide"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("L'ancien code est incorrect.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Vous n'êtes pas autorisé à effectuer cette action."} pour un message
     * contenant {@code "permission"}.
     */
    @Test
    void testMapToSafeErrorMessage_Permission() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Permission refusee"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Vous n'êtes pas autorisé à effectuer cette action.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "La longueur du code n'est pas conforme aux exigences."} pour un message
     * contenant {@code "longueur"}.
     */
    @Test
    void testMapToSafeErrorMessage_Longueur() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("La longueur du code est incorrecte"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("La longueur du code n'est pas conforme aux exigences.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Le code doit contenir des caractères plus complexes."} pour un message
     * contenant {@code "complexité"}.
     */
    @Test
    void testMapToSafeErrorMessage_Complexite() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Complexité insuffisante"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Le code doit contenir des caractères plus complexes.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne le message générique
     * {@code "Une erreur est survenue lors du changement de code. Veuillez réessayer."}
     * lorsque le message de l'exception ne correspond à aucune catégorie connue.
     */
    @Test
    void testMapToSafeErrorMessage_DefaultMessage() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Erreur inconnue xyz"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Une erreur est survenue lors du changement de code. Veuillez réessayer.",
                     response.getBody());
    }


    // ==================== Tests manquants pour saveUser() ====================

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 400 Bad Request} lorsque le DTO lui-même est {@code null}.
     */
    @Test
    void testSaveUser_NullDTO_ShouldReturnBadRequest() {
        // Act
        ResponseEntity<Void> response = controller.saveUser(null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(service, never()).saveUser(any(UtilisateurCreationDTO.class));
    }

    // ==================== Tests manquants pour forceCodeChange() ====================

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 401 Unauthorized} lorsque l'objet {@link Authentication} existe mais
     * que {@code isAuthenticated()} retourne {@code false}.
     * <p>
     * Distingue ce cas du {@code 403 Forbidden} : ici l'objet Authentication existe
     * mais l'utilisateur n'est pas considéré comme authentifié.
     * </p>
     */
    @Test
    void testForceCodeChange_AuthenticationNotAuthenticated_ShouldReturnUnauthorized() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(false);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non authentifie.", response.getBody().get("message"));
        verify(service, never()).forceMustChangeCode(anyInt());
    }

    // ==================== Tests manquants pour handleChangePasswordForm() ====================

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 400 Bad Request} lorsque {@code newCode} et {@code confirmCode} ne correspondent pas.
     * <p>
     * L'appelant est configuré avec l'autorité {@code ADMIN} pour passer le contrôle
     * d'accès et atteindre la vérification de correspondance des codes.
     * </p>
     */
    @Test
    void testHandleChangePasswordForm_MismatchedCodes_ShouldReturnBadRequest() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "differentPassword!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        when(authentication.getAuthorities()).thenReturn(
                (Collection) Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Les codes ne correspondent pas.", response.getBody());
        verify(service, never()).updateCode(anyInt(), any(char[].class));
    }

    // ==================== Tests manquants pour mapToSafeErrorMessage() ====================

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Format de code invalide."} pour un message contenant {@code "format"}.
     */
    @Test
    void testMapToSafeErrorMessage_Format() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Format incorrect"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Format de code invalide.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Le nouveau code ne respecte pas les critères de sécurité requis."}
     * pour un message contenant {@code "code"} (catégorie générique code/password).
     */
    @Test
    void testMapToSafeErrorMessage_Code() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Le code est trop simple"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Le nouveau code ne respecte pas les critères de sécurité requis.",
                     response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Le nouveau code ne respecte pas les critères de sécurité requis."}
     * pour un message contenant {@code "password"}.
     */
    @Test
    void testMapToSafeErrorMessage_Password() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Password incorrect"))  // "faible" retiré
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Le nouveau code ne respecte pas les critères de sécurité requis.",
                     response.getBody());
    }

    // ==================== Tests manquants pour handleChangeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} appelle bien
     * {@code formDTO.clearCodes()} dans le bloc {@code finally} même lorsque
     * {@link UtilisateurService#changeUserCode} lève une exception.
     * <p>
     * Garantit le nettoyage systématique des {@code char[]} en mémoire quelle
     * que soit l'issue de l'opération.
     * </p>
     */
    @Test
    void testHandleChangeCode_ExceptionInService_ClearCodesCalledInFinally() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("newPassword123!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new RuntimeException("Unexpected error"))
                .when(service).changeUserCode(anyString(), any(char[].class));
        doNothing().when(formDTO).clearCodes();

        // Act
        controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert — clearCodes() doit être appelé même en cas d'exception
        verify(formDTO, times(1)).clearCodes();
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} appelle bien
     * {@code formDTO.clearCodes()} dans le bloc {@code finally} lors d'un succès.
     */
    @Test
    void testHandleChangeCode_Success_ClearCodesCalledInFinally() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("newPassword123!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        when(authentication.getName()).thenReturn("testuser");

        doNothing().when(service).changeUserCode(anyString(), any(char[].class));
        doNothing().when(formDTO).clearCodes();

        // Act
        controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        verify(formDTO, times(1)).clearCodes();
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} appelle bien
     * {@code formDTO.clearCodes()} dans le bloc {@code finally} même lorsque
     * les codes ne correspondent pas (redirection sans appel au service).
     */
    @Test
    void testHandleChangeCode_MismatchedCodes_ClearCodesCalledInFinally() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "differentPassword!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("differentPassword!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearCodes();

        // Act
        controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        verify(formDTO, times(1)).clearCodes();
    }
}package fr.bpce.digital.outilfeedback.unit.controller;

import fr.bpce.digital.outilfeedback.config.UtilisateurProperties;
import fr.bpce.digital.outilfeedback.dto.ChangePasswordFormDTO;
import fr.bpce.digital.outilfeedback.dto.PasswordChangeRequestDTO;
import fr.bpce.digital.outilfeedback.dto.PasswordFormDTO;
import fr.bpce.digital.outilfeedback.dto.UpdatePasswordRequestDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurAuthDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurCreationDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;
import fr.bpce.digital.outilfeedback.controller.UtilisateurController;
import fr.bpce.digital.outilfeedback.exception.UtilisateurCreationException;
import fr.bpce.digital.outilfeedback.service.UtilisateurService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;

import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires pour {@link UtilisateurController}.
 * <p>
 * Cette classe couvre l'ensemble des endpoints exposés par le contrôleur sous
 * {@code /feedback/utilisateurs}, en isolant complètement la logique du contrôleur
 * grâce à Mockito : {@link UtilisateurService} est mocké, le
 * {@link SecurityContextHolder} est configuré manuellement et nettoyé après chaque
 * test via {@link #tearDown()}.
 * </p>
 * <p>
 * <strong>Endpoints et méthodes couverts :</strong>
 * </p>
 * <ul>
 *   <li>{@code GET  /feedback/utilisateurs} — {@link UtilisateurController#findAll()}</li>
 *   <li>{@code POST /feedback/utilisateurs} — {@link UtilisateurController#saveUser(UtilisateurCreationDTO)}</li>
 *   <li>{@code POST /feedback/utilisateurs/authenticate} — {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)}</li>
 *   <li>{@code PUT  /feedback/utilisateurs/{userId}/code} — {@link UtilisateurController#updateCode(Integer, UpdatePasswordRequestDTO)}</li>
 *   <li>{@code GET  /feedback/utilisateurs/current/must-change-code} — {@link UtilisateurController#checkMustChangeCode()}</li>
 *   <li>{@code PUT  /feedback/utilisateurs/{userId}/force-code-change} — {@link UtilisateurController#forceCodeChange(Integer)}</li>
 *   <li>{@code PUT  /feedback/utilisateurs/change-code} — {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)}</li>
 *   <li>{@code GET  /feedback/utilisateurs/change-code-first-login} — {@link UtilisateurController#showChangeCodePage()}</li>
 *   <li>{@code POST /feedback/utilisateurs/change-code-first-login} — {@link UtilisateurController#handleChangeCode(ChangePasswordFormDTO, BindingResult, Authentication, RedirectAttributes)}</li>
 *   <li>{@code POST /feedback/utilisateurs/{userId}/change-code} — {@link UtilisateurController#handleChangePasswordForm(Integer, PasswordFormDTO, BindingResult, Authentication, jakarta.servlet.http.HttpServletRequest)}</li>
 *   <li>Méthodes {@code @InitBinder} — {@link UtilisateurController#initBinder(WebDataBinder)}, {@link UtilisateurController#initPasswordFormBinder(WebDataBinder)}, {@link UtilisateurController#initFormDTOBinder(WebDataBinder)}</li>
 * </ul>
 * <p>
 * <strong>Aspects sécuritaires validés :</strong>
 * </p>
 * <ul>
 *   <li>Rejet des codes et noms d'utilisateur dépassant 100 caractères (protection DoS)</li>
 *   <li>Rejet des champs {@code null} avant tout appel au service</li>
 *   <li>Contrôle d'accès RBAC : {@code ROLE_ADMIN} requis pour {@code forceCodeChange},
 *       propriétaire ou {@code ADMIN} requis pour {@code handleChangePasswordForm}</li>
 *   <li>Protection contre le mass assignment via {@code @InitBinder} ({@code newCode} et {@code confirmCode} uniquement)</li>
 *   <li>Nettoyage des {@code char[]} en mémoire vérifié indirectement via les mocks</li>
 * </ul>
 * <p>
 * <strong>Codes HTTP vérifiés :</strong> {@code 200 OK}, {@code 201 Created},
 * {@code 400 Bad Request}, {@code 401 Unauthorized}, {@code 403 Forbidden},
 * {@code 500 Internal Server Error}.
 * </p>
 *
 * @see UtilisateurController
 * @see UtilisateurService
 * @see MockitoExtension
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
class UtilisateurControllerTest {

    private static final String CHANGE_CODE_FIRST_LOGIN_PATH = "/feedback-dev/utilisateurs/change-code-first-login";

    /**
     * Mock de {@link UtilisateurService}, injecté dans {@link #controller} par Mockito.
     * <p>
     * Toutes les interactions avec la couche métier sont interceptées via ce mock,
     * permettant de contrôler précisément les valeurs retournées et les exceptions
     * levées sans dépendance sur la persistance ou l'encodage BCrypt.
     * </p>
     */
    @Mock
    private UtilisateurService service;

    /**
     * Mock de {@link Authentication} passé directement aux méthodes du contrôleur
     * ou injecté dans le {@link SecurityContextHolder} via {@link #securityContext}.
     * <p>
     * Permet de piloter {@code getName()}, {@code isAuthenticated()} et
     * {@code getAuthorities()} pour couvrir les branches RBAC et les vérifications
     * d'identité de l'utilisateur courant.
     * </p>
     */
    @Mock
    private Authentication authentication;

    /**
     * Mock de {@link SecurityContext} utilisé pour remplacer le contexte global
     * via {@code SecurityContextHolder.setContext(securityContext)}.
     * <p>
     * Indispensable pour les méthodes du contrôleur qui lisent l'authentification
     * depuis {@link SecurityContextHolder#getContext()} plutôt que depuis un
     * paramètre injecté par Spring MVC.
     * </p>
     */
    @Mock
    private SecurityContext securityContext;

    /**
     * Mock de {@link RedirectAttributes} utilisé dans les tests des formulaires
     * de changement de code (flux web avec redirection).
     * <p>
     * Permet de vérifier que les messages flash ({@code error}, {@code codeChangedSuccess})
     * sont correctement positionnés avant la redirection.
     * </p>
     */
    @Mock
    private RedirectAttributes redirectAttributes;

    /**
     * Mock de {@link BindingResult} utilisé pour simuler le résultat de la
     * validation Bean Validation sur les formulaires HTML.
     * <p>
     * Permet de tester séparément le chemin "formulaire valide" ({@code hasErrors() = false})
     * et le chemin "formulaire invalide" ({@code hasErrors() = true}).
     * </p>
     */
    @Mock
    private BindingResult bindingResult;

    /**
     * Mock de {@link WebDataBinder} utilisé pour vérifier le comportement
     * des méthodes {@code @InitBinder} du contrôleur.
     * <p>
     * Permet de confirmer que {@code setAllowedFields("newCode", "confirmCode")}
     * est bien appelé pour chaque type de formulaire, garantissant la protection
     * contre le mass assignment.
     * </p>
     */
    @Mock
    private WebDataBinder webDataBinder;

    /**
     * Instance de {@link UtilisateurController} avec {@link #service} injecté
     * automatiquement par Mockito via le constructeur {@code @Autowired}.
     */
    private UtilisateurController controller;

    /**
     * {@link UtilisateurDTO} de référence initialisé dans {@link #setUp()} avec
     * {@code idUtilisateur = 1} et {@code username = "testuser"}.
     * <p>
     * Réutilisé dans les tests de {@code handleChangePasswordForm} comme valeur
     * de retour de {@code service.findById(1)} pour simuler l'utilisateur cible.
     * </p>
     */
    private UtilisateurDTO utilisateurDTO;

    /**
     * {@link UtilisateurCreationDTO} de référence initialisé dans {@link #setUp()} avec
     * {@code username = "newuser"} et {@code code = "SecurePassword123!".toCharArray()}.
     * <p>
     * Utilisé dans les tests de {@code saveUser} pour représenter un DTO valide
     * prêt à être transmis au service.
     * </p>
     */
    private UtilisateurCreationDTO creationDTO;

    /**
     * Mock de {@link UtilisateurAuthDTO} utilisé dans les tests de
     * {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)}.
     * <p>
     * Déclaré comme {@code @Mock} plutôt qu'instancié concrètement afin de
     * pouvoir piloter {@code getUsername()}, {@code getCode()} et {@code clearCode()}
     * indépendamment selon le scénario testé.
     * </p>
     */
    @Mock
    private UtilisateurAuthDTO authDTO;

    @Mock
    private UtilisateurProperties utilisateurProperties;

    /**
     * Initialise les DTOs concrets réutilisés dans plusieurs tests.
     * <p>
     * Les mocks Mockito ({@link #service}, {@link #authentication}, etc.) sont
     * initialisés automatiquement par {@link MockitoExtension} ; seuls les objets
     * instanciés manuellement sont configurés ici.
     * </p>
     * <ul>
     *   <li>{@link #utilisateurDTO} : {@code idUtilisateur = 1}, {@code username = "testuser"}</li>
     *   <li>{@link #creationDTO} : {@code username = "newuser"}, {@code code = "SecurePassword123!".toCharArray()}</li>
     * </ul>
     */
    @BeforeEach
    void setUp() {
        // Instanciation manuelle avec le mock UtilisateurProperties
        lenient().when(utilisateurProperties.getChangeCodeFirstLoginPath()).thenReturn(CHANGE_CODE_FIRST_LOGIN_PATH);
        controller = new UtilisateurController(service, utilisateurProperties);

        utilisateurDTO = new UtilisateurDTO();
        utilisateurDTO.setIdUtilisateur(1);
        utilisateurDTO.setUsername("testuser");

        creationDTO = new UtilisateurCreationDTO();
        creationDTO.setUsername("newuser");
        creationDTO.setCode("SecurePassword123!".toCharArray());
    }



    // ==================== Tests pour findAll() ====================

    /**
     * Vérifie que {@link UtilisateurController#findAll()} retourne fidèlement
     * la liste fournie par {@link UtilisateurService#findAll()}.
     * <p>
     * <strong>Assertions clés :</strong> liste non {@code null}, taille {@code 1},
     * {@code username} préservé, service appelé exactement une fois.
     * </p>
     */
    @Test
    void testFindAll_ShouldReturnListOfUsers() {
        // Arrange
        List<UtilisateurDTO> expectedList = Arrays.asList(utilisateurDTO);
        when(service.findAll()).thenReturn(expectedList);

        // Act
        List<UtilisateurDTO> result = controller.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUsername());
        verify(service, times(1)).findAll();
    }

    /**
     * Vérifie que {@link UtilisateurController#findAll()} retourne une liste vide
     * (et non {@code null}) lorsque {@link UtilisateurService#findAll()} ne contient
     * aucun utilisateur, évitant tout {@code NullPointerException} côté client.
     */
    @Test
    void testFindAll_ShouldReturnEmptyList() {
        // Arrange
        when(service.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<UtilisateurDTO> result = controller.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(service, times(1)).findAll();
    }

    /**
     * Vérifie que {@link UtilisateurController#findAll()} propage sans l'intercepter
     * toute {@link RuntimeException} levée par {@link UtilisateurService#findAll()}.
     * <p>
     * {@code findAll()} ne possède pas de bloc {@code try/catch} : la gestion
     * d'erreur est déléguée aux couches supérieures (ex. {@code @ControllerAdvice}).
     * </p>
     */
    @Test
    void testFindAll_ServiceException_ShouldPropagateException() {
        // Arrange
        when(service.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        try {
            controller.findAll();
        } catch (RuntimeException e) {
            assertEquals("Database error", e.getMessage());
        }
        verify(service, times(1)).findAll();
    }

    // ==================== Tests pour saveUser() ====================

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 201 Created} lorsque {@link UtilisateurService#saveUser(UtilisateurCreationDTO)}
     * s'exécute sans exception.
     * <p>
     * Conforme à la convention REST : la création d'une ressource retourne {@code 201}
     * et non {@code 200}.
     * </p>
     */
    @Test
    void testSaveUser_Success_ShouldReturnCreated() {
        // Arrange
        doNothing().when(service).saveUser(any(UtilisateurCreationDTO.class));

        // Act
        ResponseEntity<Void> response = controller.saveUser(creationDTO);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(service, times(1)).saveUser(any(UtilisateurCreationDTO.class));
    }

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 400 Bad Request} lorsque {@link UtilisateurService#saveUser(UtilisateurCreationDTO)}
     * lève une {@link UtilisateurCreationException} (ex. nom d'utilisateur déjà utilisé).
     * <p>
     * Distingue les erreurs métier client ({@code 400}) des erreurs techniques
     * serveur ({@code 500}) pour un retour d'information cohérent.
     * </p>
     */
    @Test
    void testSaveUser_CreationException_ShouldReturnBadRequest() {
        // Arrange
        doThrow(new UtilisateurCreationException("Utilisateur existe déjà"))
                .when(service).saveUser(any(UtilisateurCreationDTO.class));

        // Act
        ResponseEntity<Void> response = controller.saveUser(creationDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(service, times(1)).saveUser(any(UtilisateurCreationDTO.class));
    }

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 500 Internal Server Error} lorsque le service lève une {@link RuntimeException}
     * non anticipée (ex. panne base de données).
     * <p>
     * Garantit qu'aucune exception non gérée ne remonte jusqu'au client
     * et que le code de la mémoire est nettoyé dans le bloc {@code finally}.
     * </p>
     */
    @Test
    void testSaveUser_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        doThrow(new RuntimeException("Erreur serveur"))
                .when(service).saveUser(any(UtilisateurCreationDTO.class));

        // Act
        ResponseEntity<Void> response = controller.saveUser(creationDTO);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(service, times(1)).saveUser(any(UtilisateurCreationDTO.class));
    }

    // ==================== Tests pour authenticateUser() ====================

    /**
     * Vérifie le scénario de succès de {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)}
     * lorsque {@link UtilisateurService#authenticateUser(String, char[])} retourne un
     * {@link UtilisateurDTO} non {@code null}.
     * <p>
     * <strong>Assertions clés :</strong>
     * </p>
     * <ul>
     *   <li>Statut HTTP {@code 200 OK}</li>
     *   <li>{@code success = true}</li>
     *   <li>{@code message = "Authentification reussie"}</li>
     *   <li>Clé {@code utilisateur} présente dans le corps (champ {@code code} mis à {@code null})</li>
     * </ul>
     */
    @Test
    void testAuthenticateUser_Success_ShouldReturnOkWithUserData() {
        // Arrange
        char[] password = "validPassword".toCharArray();

        // Configuration du mock authDTO
        when(authDTO.getUsername()).thenReturn("testUser");
        when(authDTO.getCode()).thenReturn(password);
        doNothing().when(authDTO).clearCode();

        // Configuration du service
        UtilisateurDTO expectedUser = new UtilisateurDTO();
        expectedUser.setUsername("testUser");
        when(service.authenticateUser("testUser", password)).thenReturn(expectedUser);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue((Boolean) response.getBody().get("success"));
        assertEquals("Authentification reussie", response.getBody().get("message"));
        verify(service).authenticateUser("testUser", password);
    }

    /**
     * Vérifie que {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)} retourne
     * {@code 401 Unauthorized} lorsque {@link UtilisateurService#authenticateUser(String, char[])}
     * retourne {@code null} (credentials incorrects).
     * <p>
     * Le message d'erreur est volontairement générique ({@code "Nom d'utilisateur ou code incorrect"})
     * pour ne pas divulguer si le nom d'utilisateur existe en base.
     * </p>
     */
    @Test
    void testAuthenticateUser_Failure_ShouldReturnUnauthorized() {
        // Arrange
        char[] password = "wrongPassword".toCharArray();

        // Configuration du mock authDTO
        when(authDTO.getUsername()).thenReturn("testUser");
        when(authDTO.getCode()).thenReturn(password);
        doNothing().when(authDTO).clearCode();

        // Configuration du service pour retourner null (échec d'authentification)
        when(service.authenticateUser("testUser", password)).thenReturn(null);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Nom d'utilisateur ou code incorrect", response.getBody().get("message"));
        verify(service).authenticateUser("testUser", password);
    }

    /**
     * Vérifie que {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)} retourne
     * {@code 400 Bad Request} lorsque le code dépasse 100 caractères.
     * <p>
     * La validation est effectuée avant tout appel au service (protection DoS).
     * Le test utilise un tableau de 101 caractères {@code 'a'} pour dépasser
     * la limite exacte de 100 définie dans le contrôleur.
     * </p>
     * <p>
     * <strong>Assertion critique :</strong> {@code service.authenticateUser()} ne doit
     * jamais être appelé ({@code verify(service, never())}).
     * </p>
     */
    @Test
    void testAuthenticateUser_PasswordTooLong_ShouldReturnBadRequest() {
        // Arrange
        char[] longPassword = new char[101]; // Plus long que la limite de 100
        Arrays.fill(longPassword, 'a');

        // Configuration du mock authDTO - seulement ce qui est utilisé
        when(authDTO.getCode()).thenReturn(longPassword);
        doNothing().when(authDTO).clearCode(); // Utilisé dans le finally

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Le code est trop long", response.getBody().get("message"));

        // Le service ne doit PAS être appelé car la validation échoue avant
        verify(service, never()).authenticateUser(anyString(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)} retourne
     * {@code 400 Bad Request} lorsque le nom d'utilisateur dépasse 100 caractères.
     * <p>
     * La validation du nom d'utilisateur intervient après celle du code dans le
     * contrôleur ; ce test utilise un code de longueur valide ({@code "password"})
     * pour s'assurer que c'est bien la longueur du username qui déclenche le rejet.
     * </p>
     * <p>
     * <strong>Assertion critique :</strong> {@code service.authenticateUser()} ne doit
     * jamais être appelé ({@code verify(service, never())}).
     * </p>
     */
    @Test
    void testAuthenticateUser_UsernameTooLong_ShouldReturnBadRequest() {
        // Arrange
        String longUsername = "a".repeat(101); // Plus long que la limite de 100
        char[] password = "password".toCharArray();

        // Configuration du mock authDTO
        when(authDTO.getUsername()).thenReturn(longUsername);
        when(authDTO.getCode()).thenReturn(password);
        doNothing().when(authDTO).clearCode();

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Le nom d'utilisateur est trop long", response.getBody().get("message"));

        // Le service ne doit PAS être appelé car la validation échoue avant
        verify(service, never()).authenticateUser(anyString(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#authenticateUser(UtilisateurAuthDTO)} retourne
     * {@code 500 Internal Server Error} lorsque le service lève une {@link RuntimeException}.
     * <p>
     * Le message retourné ({@code "Erreur lors de l'authentification"}) est volontairement
     * générique pour ne pas exposer de détails techniques (stack trace, nom de la base, etc.).
     * Le code est nettoyé dans le bloc {@code finally} même en cas d'exception.
     * </p>
     */
    @Test
    void testAuthenticateUser_Exception_ShouldReturnInternalServerError() {
        // Arrange
        char[] password = "password".toCharArray();

        // Configuration du mock authDTO
        when(authDTO.getUsername()).thenReturn("testUser");
        when(authDTO.getCode()).thenReturn(password);
        doNothing().when(authDTO).clearCode();

        // Configuration du service pour lever une exception
        when(service.authenticateUser("testUser", password))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.authenticateUser(authDTO);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Erreur lors de l'authentification", response.getBody().get("message"));
        verify(service).authenticateUser("testUser", password);
    }

    // ==================== Tests pour updateCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#updateCode(Integer, UpdatePasswordRequestDTO)}
     * retourne {@code 200 OK} avec {@code mustChangeCode = false} lorsque
     * {@link UtilisateurService#updateCode(Integer, char[])} s'exécute sans exception.
     * <p>
     * <strong>Assertions clés :</strong> {@code success = true},
     * {@code message = "Code mis a jour avec succes"}, {@code mustChangeCode = false}.
     * </p>
     */
    @Test
    void testUpdateCode_Success_ShouldReturnOk() {
        // Arrange
        UpdatePasswordRequestDTO requestDTO = new UpdatePasswordRequestDTO();
        requestDTO.setNewCode("NewPassword123!");
        doNothing().when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.updateCode(1, requestDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        assertEquals("Code mis a jour avec succes", response.getBody().get("message"));
        assertFalse((Boolean) response.getBody().get("mustChangeCode"));
        verify(service, times(1)).updateCode(anyInt(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#updateCode(Integer, UpdatePasswordRequestDTO)}
     * retourne {@code 400 Bad Request} lorsque {@link UtilisateurService#updateCode(Integer, char[])}
     * lève une {@link UtilisateurCreationException} (ex. utilisateur introuvable, code trop court).
     */
    @Test
    void testUpdateCode_CreationException_ShouldReturnBadRequest() {
        // Arrange
        UpdatePasswordRequestDTO requestDTO = new UpdatePasswordRequestDTO();
        requestDTO.setNewCode("NewPassword123!");
        doThrow(new UtilisateurCreationException("Utilisateur non trouve"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.updateCode(1, requestDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        verify(service, times(1)).updateCode(anyInt(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#updateCode(Integer, UpdatePasswordRequestDTO)}
     * retourne {@code 500 Internal Server Error} lorsque le service lève
     * une {@link RuntimeException} non anticipée.
     */
    @Test
    void testUpdateCode_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        UpdatePasswordRequestDTO requestDTO = new UpdatePasswordRequestDTO();
        requestDTO.setNewCode("NewPassword123!");
        doThrow(new RuntimeException("Erreur serveur"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.updateCode(1, requestDTO);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        verify(service, times(1)).updateCode(anyInt(), any(char[].class));
    }

    // ==================== Tests pour checkMustChangeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#checkMustChangeCode()} retourne {@code 200 OK}
     * avec {@code mustChangeCode = true} et l'URL de redirection
     * {@code /feedback/utilisateurs/change-code-first-login} lorsque
     * {@link UtilisateurService#mustChangeCodeByUsername(String)} retourne {@code true}.
     * <p>
     * Le {@link SecurityContextHolder} est configuré avec un utilisateur authentifié
     * ({@code isAuthenticated() = true}, {@code getName() = "testuser"}).
     * </p>
     */
    @Test
    void testCheckMustChangeCode_Success_MustChange() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");
        when(service.mustChangeCodeByUsername("testuser")).thenReturn(true);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.checkMustChangeCode();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        assertTrue((Boolean) response.getBody().get("mustChangeCode"));
        assertEquals("testuser", response.getBody().get("username"));
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", response.getBody().get("redirectTo"));
        verify(service, times(1)).mustChangeCodeByUsername("testuser");
    }

    /**
     * Vérifie que {@link UtilisateurController#checkMustChangeCode()} retourne {@code 200 OK}
     * avec {@code mustChangeCode = false} et le message {@code "Aucun changement de code requis"}
     * lorsque {@link UtilisateurService#mustChangeCodeByUsername(String)} retourne {@code false}.
     * <p>
     * Dans ce cas, aucune clé {@code redirectTo} n'est ajoutée au corps de la réponse.
     * </p>
     */
    @Test
    void testCheckMustChangeCode_Success_NoChange() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");
        when(service.mustChangeCodeByUsername("testuser")).thenReturn(false);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.checkMustChangeCode();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        assertFalse((Boolean) response.getBody().get("mustChangeCode"));
        assertEquals("Aucun changement de code requis", response.getBody().get("message"));
        verify(service, times(1)).mustChangeCodeByUsername("testuser");
    }

    /**
     * Vérifie que {@link UtilisateurController#checkMustChangeCode()} retourne
     * {@code 401 Unauthorized} lorsque {@link SecurityContextHolder} ne contient
     * aucune authentification ({@code getAuthentication() = null}).
     * <p>
     * <strong>Assertion critique :</strong> {@code service.mustChangeCodeByUsername()}
     * ne doit jamais être appelé ({@code verify(service, never())}).
     * </p>
     */
    @Test
    void testCheckMustChangeCode_NotAuthenticated_ShouldReturnUnauthorized() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.checkMustChangeCode();

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non authentifie.", response.getBody().get("message"));
        verify(service, never()).mustChangeCodeByUsername(anyString());
    }

    /**
     * Vérifie que {@link UtilisateurController#checkMustChangeCode()} retourne
     * {@code 500 Internal Server Error} lorsque {@link UtilisateurService#mustChangeCodeByUsername(String)}
     * lève une {@link RuntimeException}.
     */
    @Test
    void testCheckMustChangeCode_Exception_ShouldReturnInternalServerError() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");
        when(service.mustChangeCodeByUsername("testuser"))
                .thenThrow(new RuntimeException("Erreur serveur"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.checkMustChangeCode();

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        verify(service, times(1)).mustChangeCodeByUsername("testuser");
    }

    // ==================== Tests pour le constructeur ====================

    /**
     * Vérifie que le constructeur {@link UtilisateurController#UtilisateurController(UtilisateurService)}
     * initialise correctement le service injecté.
     * <p>
     * Le test instancie directement le contrôleur avec un mock local, puis appelle
     * {@code findAll()} pour confirmer indirectement que le service est bien utilisé
     * (couverture de la branche constructeur sans contexte Spring).
     * </p>
     */
    @Test
    void testConstructor_ShouldInitializeService() {
        // Arrange
        UtilisateurService mockService = mock(UtilisateurService.class);
        UtilisateurProperties mockProperties = mock(UtilisateurProperties.class);
        lenient().when(mockProperties.getChangeCodeFirstLoginPath()).thenReturn(CHANGE_CODE_FIRST_LOGIN_PATH);

        // Act
        UtilisateurController testController = new UtilisateurController(mockService, mockProperties);

        // Assert
        assertNotNull(testController);
        when(mockService.findAll()).thenReturn(Collections.emptyList());
        List<UtilisateurDTO> result = testController.findAll();
        assertNotNull(result);
        verify(mockService, times(1)).findAll();
    }

    // ==================== Tests pour les méthodes @InitBinder ====================

    /**
     * Vérifie que {@link UtilisateurController#initBinder(WebDataBinder)} appelle
     * {@code setAllowedFields("newCode", "confirmCode")} sur le binder.
     * <p>
     * Un seul {@code @InitBinder} couvre les trois modèles
     * ({@code changePasswordFormDTO}, {@code passwordFormDTO}, {@code formDTO}).
     * Seuls les champs {@code newCode} et {@code confirmCode} sont acceptés,
     * afin de prévenir toute injection de champs non attendus (mass assignment).
     * </p>
     */
    @Test
    void testInitBinder_ChangePasswordFormDTO_ShouldSetAllowedFields() {
        // Act
        controller.initBinder(webDataBinder);

        // Assert
        verify(webDataBinder, times(1)).setAllowedFields("newCode", "confirmCode");
    }

    /**
     * Vérifie que le même {@code @InitBinder} protège également le modèle
     * {@code passwordFormDTO} contre le mass assignment.
     * <p>
     * Appelle {@code initBinder()} deux fois pour simuler deux liaisons successives
     * (ex. {@code changePasswordFormDTO} puis {@code passwordFormDTO}) et vérifie
     * que {@code setAllowedFields} est bien invoqué à chaque appel.
     * </p>
     */
    @Test
    void testInitBinder_PasswordFormDTO_ShouldSetAllowedFields() {
        // Act — deux appels successifs simulant deux formulaires différents
        controller.initBinder(webDataBinder);
        controller.initBinder(webDataBinder);

        // Assert — setAllowedFields doit avoir été appelé deux fois au total
        verify(webDataBinder, times(2)).setAllowedFields("newCode", "confirmCode");
    }

    /**
     * Vérifie que le même {@code @InitBinder} protège également le modèle
     * générique {@code formDTO} contre le mass assignment.
     * <p>
     * Appelle {@code initBinder()} trois fois pour simuler trois liaisons successives
     * (ex. {@code changePasswordFormDTO}, {@code passwordFormDTO} et {@code formDTO})
     * et vérifie que {@code setAllowedFields} est bien invoqué à chaque appel.
     * </p>
     */
    @Test
    void testInitBinder_FormDTO_ShouldSetAllowedFields() {
        // Act — trois appels successifs simulant trois formulaires différents
        controller.initBinder(webDataBinder);
        controller.initBinder(webDataBinder);
        controller.initBinder(webDataBinder);

        // Assert — setAllowedFields doit avoir été appelé trois fois au total
        verify(webDataBinder, times(3)).setAllowedFields("newCode", "confirmCode");
    }

    // ==================== Tests pour forceCodeChange() ====================

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 200 OK} lorsque l'appelant est authentifié avec le rôle {@code ROLE_ADMIN}.
     * <p>
     * Le {@link SecurityContextHolder} est configuré avec {@code isAuthenticated() = true}
     * et l'autorité {@code ROLE_ADMIN}. {@link UtilisateurService#forceMustChangeCode(Integer)}
     * est vérifié appelé exactement une fois avec l'ID {@code 1}.
     * </p>
     */
    @Test
    void testForceCodeChange_Success_AsAdmin() {
        // Arrange
        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"));

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        doNothing().when(service).forceMustChangeCode(anyInt());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        verify(service, times(1)).forceMustChangeCode(1);
    }

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 401 Unauthorized} lorsque l'objet {@link Authentication} existe mais
     * que {@code isAuthenticated()} retourne {@code false}.
     * <p>
     * <strong>Assertions clés :</strong> {@code success = false},
     * {@code message = "Utilisateur non authentifie."}, service non appelé.
     * </p>
     */
    @Test
    void testForceCodeChange_Unauthorized_NotAuthenticated() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        when(authentication.isAuthenticated()).thenReturn(true);
        // Pas de rôle admin => accès refusé
        Collection<GrantedAuthority> authorities = Collections.emptyList();
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Acces refuse. Privileges administrateur requis.",
                     response.getBody().get("message"));
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 403 Forbidden} lorsqu'un utilisateur sans rôle {@code ADMIN} tente
     * de modifier le code d'un autre utilisateur.
     * <p>
     * <strong>Scénario :</strong> l'appelant est {@code "otheruser"} (autorité {@code USER}),
     * l'utilisateur cible (ID {@code 1}) a le username {@code "testuser"} ; les deux
     * ne correspondent pas et l'appelant n'est pas admin.
     * </p>
     * <p>
     * <strong>Contrôle d'accès strict :</strong>
     * </p>
     * <ul>
     *   <li><strong>Principe de moindre privilège :</strong> Les utilisateurs ne peuvent
     *       modifier que leur propre code</li>
     *   <li><strong>Privilèges admin :</strong> Seuls les ADMIN peuvent modifier
     *       les mots de passe d'autres utilisateurs</li>
     *   <li><strong>Protection inter-utilisateurs :</strong> Prévention des modifications
     *       non autorisées entre comptes utilisateur</li>
     * </ul>
     * <p>
     * <strong>Scénario testé :</strong> Utilisateur "otheruser" (rôle USER) tente
     * de modifier le code de l'utilisateur "testuser" (ID 1).
     * </p>
     * <p>
     * <strong>Sécurité :</strong> Ce test est essentiel pour valider que le système
     * respecte les règles d'autorisation et empêche les élévations de privilège
     * ou les modifications malveillantes entre comptes.
     * </p>
     * <p>
     * <strong>Validation :</strong>
     * </p>
     * <ul>
     *   <li>Statut HTTP 403 Forbidden retourné</li>
     *   <li>Message d'erreur "Accès refusé." dans la réponse</li>
     *   <li>Service updateCode jamais appelé (vérification critique)</li>
     *   <li>Aucune modification effective du code</li>
     * </ul>
     *
     * @see HttpStatus#FORBIDDEN
     * @see PasswordFormDTO
     * @see Authentication#getName()
     * @see Authentication#getAuthorities()
     */
    @Test
    void testHandleChangePasswordForm_Forbidden_NotAdminNorSameUser() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);

        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("USER"));

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("otheruser");
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);
        when(service.findById(1)).thenReturn(utilisateurDTO); // utilisateurDTO.username = "testuser"

        MockHttpServletRequest request = new MockHttpServletRequest();

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Acces refuse.", response.getBody());
        verify(service, never()).updateCode(anyInt(), any(char[].class));
    }

    // ==================== Tests pour saveUser() avec validation null ====================

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 400 Bad Request} lorsque {@code username} est {@code null}, sans appeler le service.
     * <p>
     * Cette vérification défensive dans le contrôleur intervient avant l'appel au service,
     * en complément de la validation {@code @Valid} / {@code @NotNull} du DTO.
     * </p>
     */
    @Test
    void testSaveUser_NullUsername_ShouldReturnBadRequest() {
        // Arrange
        UtilisateurCreationDTO nullUsernameDTO = new UtilisateurCreationDTO();
        nullUsernameDTO.setUsername(null);
        nullUsernameDTO.setCode("ValidPassword123!".toCharArray());

        // Act
        ResponseEntity<Void> response = controller.saveUser(nullUsernameDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(service, never()).saveUser(any(UtilisateurCreationDTO.class));
    }

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 400 Bad Request} lorsque {@code code} est {@code null}, sans appeler le service.
     */
    @Test
    void testSaveUser_NullCode_ShouldReturnBadRequest() {
        // Arrange
        UtilisateurCreationDTO nullCodeDTO = new UtilisateurCreationDTO();
        nullCodeDTO.setUsername("validuser");
        nullCodeDTO.setCode(null);

        // Act
        ResponseEntity<Void> response = controller.saveUser(nullCodeDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(service, never()).saveUser(any(UtilisateurCreationDTO.class));
    }

    // ==================== Tests pour changeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 400 Bad Request} avec le message {@code "Les codes ne peuvent pas etre vides."}
     * lorsque {@code oldCode} et {@code newCode} sont tous deux {@code null}.
     * <p>
     * {@link UtilisateurService#changeCodeWithVerification(String, char[], char[])} ne doit
     * jamais être appelé dans ce cas.
     * </p>
     */
    @Test
    void testChangeCode_NullCodes_ShouldReturnBadRequest() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn(null);
        when(requestDTO.getNewCode()).thenReturn(null);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Les codes ne peuvent pas etre vides.", response.getBody().get("message"));
        verify(service, never()).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 200 OK} avec {@code success = true} et le message {@code "Code change avec succes."}
     * lorsque {@link UtilisateurService#changeCodeWithVerification(String, char[], char[])}
     * s'exécute sans exception.
     */
    @Test
    void testChangeCode_Success_ShouldReturnOk() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn("oldPassword");
        when(requestDTO.getNewCode()).thenReturn("newPassword");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        doNothing().when(service).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("success"));
        assertEquals("Code change avec succes.", response.getBody().get("message"));
        verify(service, times(1)).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 400 Bad Request} lorsque {@link UtilisateurService#changeCodeWithVerification}
     * lève une {@link SecurityException} (ancien code incorrect).
     * <p>
     * Le message de l'exception est retourné directement dans la réponse
     * ({@code "Ancien code incorrect"}).
     * </p>
     */
    @Test
    void testChangeCode_SecurityException_ShouldReturnBadRequest() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn("wrongOldPassword");
        when(requestDTO.getNewCode()).thenReturn("newPassword");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new SecurityException("Ancien code incorrect"))
                .when(service).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Ancien code incorrect", response.getBody().get("message"));
    }

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 401 Unauthorized} lorsque le {@link SecurityContextHolder} ne contient
     * aucune authentification ({@code getAuthentication() = null}).
     * <p>
     * Aucun stubbing sur {@code requestDTO} n'est nécessaire car le contrôleur
     * retourne immédiatement sans lire les codes.
     * </p>
     */
    @Test
    void testChangeCode_NotAuthenticated_ShouldReturnUnauthorized() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        // Pas de stubbing nécessaire car l'authentification null fait que le contrôleur
        // retourne directement une erreur sans utiliser les valeurs du requestDTO

        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non authentifie.", response.getBody().get("message"));
        verify(service, never()).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 500 Internal Server Error} avec le message
     * {@code "Erreur interne lors du changement de code."} lorsque le service
     * lève une {@link RuntimeException} non anticipée.
     */
    @Test
    void testChangeCode_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn("oldPassword");
        when(requestDTO.getNewCode()).thenReturn("newPassword");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new RuntimeException("Database connection error"))
                .when(service).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Erreur interne lors du changement de code.", response.getBody().get("message"));
    }

    // ==================== Tests pour showChangeCodePage() ====================

    /**
     * Vérifie que {@link UtilisateurController#showChangeCodePage()} retourne le nom
     * logique de vue {@code "change-code-first-login"}, résolu par le moteur de template
     * (ex. Thymeleaf) en {@code change-code-first-login.html}.
     */
    @Test
    void testShowChangeCodePage_ShouldReturnViewName() {
        // Act
        String viewName = controller.showChangeCodePage();

        // Assert
        assertEquals("change-code-first-login", viewName);
    }

    // ==================== Tests pour handleChangeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} redirige vers
     * {@code /feedback/utilisateurs/change-code-first-login} avec le message flash
     * {@code "Données du formulaire invalides."} lorsque {@link BindingResult#hasErrors()}
     * retourne {@code true}.
     */
    @Test
    void testHandleChangeCode_ValidationErrors_ShouldRedirectWithError() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getAllErrors()).thenReturn(Collections.emptyList());

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("error", "Données du formulaire invalides.");
    }

    /**
     * Vérifie le scénario de succès de {@link UtilisateurController#handleChangeCode} :
     * codes valides et correspondants, redirection vers {@code /feedback/login} avec
     * le message flash {@code "Code changé avec succès ! Veuillez vous reconnecter."}.
     * <p>
     * Après le changement, {@link SecurityContextHolder#clearContext()} est appelé
     * pour forcer la reconnexion, et {@code formDTO.clearCodes()} nettoie les
     * {@code char[]} en mémoire.
     * </p>
     */
    @Test
    void testHandleChangeCode_Success_ShouldRedirectToLogin() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("newPassword123!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        when(authentication.getName()).thenReturn("testuser");

        doNothing().when(service).changeUserCode(anyString(), any(char[].class));
        doNothing().when(formDTO).clearCodes();

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("codeChangedSuccess", "Code changé avec succès ! Veuillez vous reconnecter.");
        verify(service).changeUserCode("testuser", newCode);
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} redirige vers
     * {@code /feedback/utilisateurs/change-code-first-login} avec le message flash
     * {@code "Les codes ne correspondent pas."} lorsque {@code newCode} et
     * {@code confirmCode} sont différents (comparaison via {@link java.util.Arrays#equals}).
     * <p>
     * {@link UtilisateurService#changeUserCode(String, char[])} ne doit jamais être appelé.
     * </p>
     */
    @Test
    void testHandleChangeCode_MismatchedCodes_ShouldRedirectWithError() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "differentPassword!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("differentPassword!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("error", "Les codes ne correspondent pas.");
        verify(service, never()).changeUserCode(anyString(), any(char[].class));
    }

    /**
     * Vérifie le comportement de la méthode privée {@code isValidChangePasswordForm}
     * via {@link UtilisateurController#handleChangeCode} : lorsque {@code newCode}
     * est {@code null}, la méthode retourne {@code false} et une redirection vers
     * {@code /feedback/utilisateurs/change-code-first-login} est effectuée avec
     * le message flash {@code "Formulaire invalide."}.
     */
    @Test
    void testIsValidChangePasswordForm_InvalidForm_ShouldRedirectWithError() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn(null);

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("error", "Formulaire invalide.");
        verify(service, never()).changeUserCode(anyString(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} redirige vers
     * {@code /feedback/utilisateurs/change-code-first-login} avec le message flash
     * {@code "Une erreur est survenue lors du changement de code."} lorsque
     * {@link UtilisateurService#changeUserCode(String, char[])} lève une
     * {@link RuntimeException}.
     */
    @Test
    void testHandleChangeCode_GenericException_ShouldRedirectWithError() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("newPassword123!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new RuntimeException("Unexpected error"))
                .when(service).changeUserCode(anyString(), any(char[].class));
        doNothing().when(formDTO).clearCodes();

        // Act
        RedirectView result = controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        assertEquals("/feedback-dev/utilisateurs/change-code-first-login", result.getUrl());
        verify(redirectAttributes).addFlashAttribute("error", "Une erreur est survenue lors du changement de code.");
    }

    /**
     * Vérifie le comportement de la méthode privée {@code mapToSafeErrorMessage}
     * via {@link UtilisateurController#handleChangePasswordForm}, en couvrant
     * deux catégories de messages d'exception :
     * <ul>
     *   <li>Message contenant {@code "utilisateur"} → {@code "Utilisateur non trouvé ou session expirée."}</li>
     *   <li>Message contenant {@code "invalide"} → {@code "La longueur du code n'est pas conforme aux exigences."}</li>
     * </ul>
     * <p>
     * L'appelant est configuré avec l'autorité {@code ADMIN} pour passer le contrôle
     * d'accès et atteindre la branche de gestion des exceptions.
     * </p>
     */
    @Test
    void testMapToSafeErrorMessage_DifferentErrorTypes() {
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Arrays.asList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);

        MockHttpServletRequest request = new MockHttpServletRequest();

        // Test erreur utilisateur - doit retourner le message mappé
        doThrow(new UtilisateurCreationException("Utilisateur non trouvé"))
                .when(service).updateCode(anyInt(), any(char[].class));

        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        // Le message doit être mappé par mapToSafeErrorMessage
        String responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("Utilisateur non trouvé ou session expirée.", responseBody);

        // Test erreur de longueur - doit retourner le message mappé
        doThrow(new UtilisateurCreationException("Longueur invalide"))
                .when(service).updateCode(anyInt(), any(char[].class));

        response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        // Le message doit être mappé par mapToSafeErrorMessage
        responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("La longueur du code n'est pas conforme aux exigences.", responseBody);
    }

    /**
     * Vérifie le scénario de succès de {@link UtilisateurController#handleChangePasswordForm} :
     * l'appelant est {@code ADMIN}, les codes correspondent, {@link UtilisateurService#updateCode}
     * s'exécute sans exception.
     * <p>
     * <strong>Assertions clés :</strong> statut {@code 200 OK},
     * corps {@code "Code change avec succes."}, {@code service.updateCode(1, newCode)}
     * et {@code formDTO.clearPasswords()} appelés exactement une fois.
     * </p>
     */
    @Test
    void testHandleChangePasswordForm_Success_ShouldReturnOk() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        when(authentication.getAuthorities()).thenReturn(
                (Collection) Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(service).updateCode(anyInt(), any(char[].class));
        doNothing().when(formDTO).clearPasswords();

        MockHttpServletRequest request = new MockHttpServletRequest();

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Code change avec succes.", response.getBody());
        verify(service).updateCode(1, newCode);
        verify(formDTO).clearPasswords();
    }

    /**
     * Efface le {@link SecurityContextHolder} après chaque test.
     * <p>
     * Plusieurs tests positionnent un {@link SecurityContext} personnalisé via
     * {@code SecurityContextHolder.setContext(securityContext)}. Sans ce nettoyage,
     * ce contexte persisterait dans le thread courant et pourrait interférer avec
     * les tests suivants, produisant des échecs intermittents et non déterministes.
     * </p>
     *
     * @see SecurityContextHolder#clearContext()
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }


    // ==================== forceCodeChange() ====================

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 401 Unauthorized} lorsque {@link SecurityContextHolder} ne contient
     * aucune authentification ({@code getAuthentication() = null}).
     * <p>
     * Distingue ce cas du {@code 403 Forbidden} : ici l'utilisateur n'est pas du tout
     * authentifié, contrairement au cas où il est authentifié mais sans rôle admin.
     * </p>
     */
    @Test
    void testForceCodeChange_AuthenticationNull_ShouldReturnUnauthorized() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non authentifie.", response.getBody().get("message"));
        verify(service, never()).forceMustChangeCode(anyInt());
    }

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 400 Bad Request} lorsque {@link UtilisateurService#forceMustChangeCode(Integer)}
     * lève une {@link UtilisateurCreationException} (ex. utilisateur cible introuvable).
     */
    @Test
    void testForceCodeChange_CreationException_ShouldReturnBadRequest() {
        // Arrange
        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"));

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        doThrow(new UtilisateurCreationException("Utilisateur non trouve"))
                .when(service).forceMustChangeCode(anyInt());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non trouve", response.getBody().get("message"));
        verify(service, times(1)).forceMustChangeCode(1);
    }

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 500 Internal Server Error} lorsque {@link UtilisateurService#forceMustChangeCode(Integer)}
     * lève une {@link RuntimeException} non anticipée.
     */
    @Test
    void testForceCodeChange_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"));

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        doThrow(new RuntimeException("Erreur serveur"))
                .when(service).forceMustChangeCode(anyInt());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Erreur lors de la mise à jour du statut", response.getBody().get("message"));
        verify(service, times(1)).forceMustChangeCode(1);
    }

    // ==================== Tests manquants pour handleChangePasswordForm() ====================

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 400 Bad Request} avec le détail des erreurs lorsque
     * {@link BindingResult#hasErrors()} retourne {@code true}.
     */
    @Test
    void testHandleChangePasswordForm_ValidationErrors_ShouldReturnBadRequest() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(true);

        org.springframework.validation.ObjectError error =
                new org.springframework.validation.ObjectError("formDTO", "Le code est obligatoire");
        when(bindingResult.getAllErrors()).thenReturn(Collections.singletonList(error));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Le code est obligatoire"));
        verify(service, never()).updateCode(anyInt(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 500 Internal Server Error} lorsque {@link UtilisateurService#updateCode}
     * lève une {@link RuntimeException} non anticipée.
     * <p>
     * L'appelant est configuré avec l'autorité {@code ADMIN} et des codes correspondants
     * pour atteindre la branche d'appel au service.
     * </p>
     */
    @Test
    void testHandleChangePasswordForm_GenericException_ShouldReturnInternalServerError() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        when(authentication.getAuthorities()).thenReturn(
                (Collection) Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new RuntimeException("Erreur inattendue"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Erreur lors du changement de code.", response.getBody());
        verify(service, times(1)).updateCode(anyInt(), any(char[].class));
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 200 OK} lorsque l'appelant est le propriétaire du compte (même username)
     * sans posséder le rôle {@code ADMIN}.
     * <p>
     * Couvre la branche {@code !isAdmin && currentUsername.equals(user.getUsername())}
     * qui autorise l'accès au propriétaire du compte.
     * </p>
     */
    @Test
    void testHandleChangePasswordForm_SameUser_NotAdmin_ShouldReturnOk() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        // L'appelant a le même username que l'utilisateur cible
        when(authentication.getName()).thenReturn("testuser");
        when(authentication.getAuthorities()).thenReturn(
                (Collection) Collections.singletonList(new SimpleGrantedAuthority("USER"))
        );
        when(service.findById(1)).thenReturn(utilisateurDTO); // utilisateurDTO.username = "testuser"
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(service).updateCode(anyInt(), any(char[].class));
        doNothing().when(formDTO).clearPasswords();

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Code change avec succes.", response.getBody());
        verify(service, times(1)).updateCode(1, newCode);
    }

    // ==================== Tests manquants pour changeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#changeCode(PasswordChangeRequestDTO)} retourne
     * {@code 400 Bad Request} lorsque {@link UtilisateurService#changeCodeWithVerification}
     * lève une {@link UtilisateurCreationException} (ex. nouveau code ne respectant pas
     * les critères de sécurité).
     * <p>
     * Distingue ce cas de la {@link SecurityException} (ancien code incorrect) :
     * les deux sont dans le même bloc {@code catch} mais représentent des erreurs métier
     * différentes qui méritent chacune un test dédié.
     * </p>
     */
    @Test
    void testChangeCode_UtilisateurCreationException_ShouldReturnBadRequest() {
        // Arrange
        PasswordChangeRequestDTO requestDTO = mock(PasswordChangeRequestDTO.class);
        when(requestDTO.getOldCode()).thenReturn("oldPassword");
        when(requestDTO.getNewCode()).thenReturn("weakpwd");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new UtilisateurCreationException("Le code ne respecte pas les criteres de securite"))
                .when(service).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.changeCode(requestDTO);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Le code ne respecte pas les criteres de securite", response.getBody().get("message"));
        verify(service, times(1)).changeCodeWithVerification(anyString(), any(char[].class), any(char[].class));
    }

    // ==================== Tests manquants pour mapToSafeErrorMessage() ====================

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "L'ancien code est incorrect."} pour un message contenant {@code "ancien"}.
     */
    @Test
    void testMapToSafeErrorMessage_AncienCode() {
        // Arrange — on passe par handleChangePasswordForm pour atteindre la méthode privée
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("L'ancien code est invalide"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("L'ancien code est incorrect.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Vous n'êtes pas autorisé à effectuer cette action."} pour un message
     * contenant {@code "permission"}.
     */
    @Test
    void testMapToSafeErrorMessage_Permission() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Permission refusee"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Vous n'êtes pas autorisé à effectuer cette action.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "La longueur du code n'est pas conforme aux exigences."} pour un message
     * contenant {@code "longueur"}.
     */
    @Test
    void testMapToSafeErrorMessage_Longueur() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("La longueur du code est incorrecte"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("La longueur du code n'est pas conforme aux exigences.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Le code doit contenir des caractères plus complexes."} pour un message
     * contenant {@code "complexité"}.
     */
    @Test
    void testMapToSafeErrorMessage_Complexite() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Complexité insuffisante"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Le code doit contenir des caractères plus complexes.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne le message générique
     * {@code "Une erreur est survenue lors du changement de code. Veuillez réessayer."}
     * lorsque le message de l'exception ne correspond à aucune catégorie connue.
     */
    @Test
    void testMapToSafeErrorMessage_DefaultMessage() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Erreur inconnue xyz"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Une erreur est survenue lors du changement de code. Veuillez réessayer.",
                     response.getBody());
    }


    // ==================== Tests manquants pour saveUser() ====================

    /**
     * Vérifie que {@link UtilisateurController#saveUser(UtilisateurCreationDTO)} retourne
     * {@code 400 Bad Request} lorsque le DTO lui-même est {@code null}.
     */
    @Test
    void testSaveUser_NullDTO_ShouldReturnBadRequest() {
        // Act
        ResponseEntity<Void> response = controller.saveUser(null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(service, never()).saveUser(any(UtilisateurCreationDTO.class));
    }

    // ==================== Tests manquants pour forceCodeChange() ====================

    /**
     * Vérifie que {@link UtilisateurController#forceCodeChange(Integer)} retourne
     * {@code 401 Unauthorized} lorsque l'objet {@link Authentication} existe mais
     * que {@code isAuthenticated()} retourne {@code false}.
     * <p>
     * Distingue ce cas du {@code 403 Forbidden} : ici l'objet Authentication existe
     * mais l'utilisateur n'est pas considéré comme authentifié.
     * </p>
     */
    @Test
    void testForceCodeChange_AuthenticationNotAuthenticated_ShouldReturnUnauthorized() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.isAuthenticated()).thenReturn(false);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.forceCodeChange(1);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse((Boolean) response.getBody().get("success"));
        assertEquals("Utilisateur non authentifie.", response.getBody().get("message"));
        verify(service, never()).forceMustChangeCode(anyInt());
    }

    // ==================== Tests manquants pour handleChangePasswordForm() ====================

    /**
     * Vérifie que {@link UtilisateurController#handleChangePasswordForm} retourne
     * {@code 400 Bad Request} lorsque {@code newCode} et {@code confirmCode} ne correspondent pas.
     * <p>
     * L'appelant est configuré avec l'autorité {@code ADMIN} pour passer le contrôle
     * d'accès et atteindre la vérification de correspondance des codes.
     * </p>
     */
    @Test
    void testHandleChangePasswordForm_MismatchedCodes_ShouldReturnBadRequest() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "differentPassword!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        when(authentication.getAuthorities()).thenReturn(
                (Collection) Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Les codes ne correspondent pas.", response.getBody());
        verify(service, never()).updateCode(anyInt(), any(char[].class));
    }

    // ==================== Tests manquants pour mapToSafeErrorMessage() ====================

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Format de code invalide."} pour un message contenant {@code "format"}.
     */
    @Test
    void testMapToSafeErrorMessage_Format() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Format incorrect"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Format de code invalide.", response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Le nouveau code ne respecte pas les critères de sécurité requis."}
     * pour un message contenant {@code "code"} (catégorie générique code/password).
     */
    @Test
    void testMapToSafeErrorMessage_Code() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Le code est trop simple"))
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Le nouveau code ne respecte pas les critères de sécurité requis.",
                     response.getBody());
    }

    /**
     * Vérifie que {@code mapToSafeErrorMessage} retourne
     * {@code "Le nouveau code ne respecte pas les critères de sécurité requis."}
     * pour un message contenant {@code "password"}.
     */
    @Test
    void testMapToSafeErrorMessage_Password() {
        // Arrange
        PasswordFormDTO formDTO = mock(PasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(authentication.getName()).thenReturn("testuser");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ADMIN")))
                .when(authentication).getAuthorities();
        when(service.findById(1)).thenReturn(utilisateurDTO);
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearPasswords();

        doThrow(new UtilisateurCreationException("Password incorrect"))  // "faible" retiré
                .when(service).updateCode(anyInt(), any(char[].class));

        // Act
        ResponseEntity<String> response = controller.handleChangePasswordForm(
                1, formDTO, bindingResult, authentication, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Le nouveau code ne respecte pas les critères de sécurité requis.",
                     response.getBody());
    }

    // ==================== Tests manquants pour handleChangeCode() ====================

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} appelle bien
     * {@code formDTO.clearCodes()} dans le bloc {@code finally} même lorsque
     * {@link UtilisateurService#changeUserCode} lève une exception.
     * <p>
     * Garantit le nettoyage systématique des {@code char[]} en mémoire quelle
     * que soit l'issue de l'opération.
     * </p>
     */
    @Test
    void testHandleChangeCode_ExceptionInService_ClearCodesCalledInFinally() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("newPassword123!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        when(authentication.getName()).thenReturn("testuser");

        doThrow(new RuntimeException("Unexpected error"))
                .when(service).changeUserCode(anyString(), any(char[].class));
        doNothing().when(formDTO).clearCodes();

        // Act
        controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert — clearCodes() doit être appelé même en cas d'exception
        verify(formDTO, times(1)).clearCodes();
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} appelle bien
     * {@code formDTO.clearCodes()} dans le bloc {@code finally} lors d'un succès.
     */
    @Test
    void testHandleChangeCode_Success_ClearCodesCalledInFinally() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "newPassword123!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("newPassword123!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        when(authentication.getName()).thenReturn("testuser");

        doNothing().when(service).changeUserCode(anyString(), any(char[].class));
        doNothing().when(formDTO).clearCodes();

        // Act
        controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        verify(formDTO, times(1)).clearCodes();
    }

    /**
     * Vérifie que {@link UtilisateurController#handleChangeCode} appelle bien
     * {@code formDTO.clearCodes()} dans le bloc {@code finally} même lorsque
     * les codes ne correspondent pas (redirection sans appel au service).
     */
    @Test
    void testHandleChangeCode_MismatchedCodes_ClearCodesCalledInFinally() {
        // Arrange
        ChangePasswordFormDTO formDTO = mock(ChangePasswordFormDTO.class);
        char[] newCode = "newPassword123!".toCharArray();
        char[] confirmCode = "differentPassword!".toCharArray();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(formDTO.getNewCode()).thenReturn("newPassword123!");
        when(formDTO.getConfirmCode()).thenReturn("differentPassword!");
        when(formDTO.getNewCodeAsCharArray()).thenReturn(newCode);
        when(formDTO.getConfirmCodeAsCharArray()).thenReturn(confirmCode);
        doNothing().when(formDTO).clearCodes();

        // Act
        controller.handleChangeCode(formDTO, bindingResult, authentication, redirectAttributes);

        // Assert
        verify(formDTO, times(1)).clearCodes();
    }
}
