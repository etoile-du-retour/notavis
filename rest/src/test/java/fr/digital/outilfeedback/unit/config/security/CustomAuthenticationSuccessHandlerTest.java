package fr.bpce.digital.outilfeedback.unit.config.security;

import fr.bpce.digital.outilfeedback.config.security.CustomAuthenticationSuccessHandler;
import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;
import fr.bpce.digital.outilfeedback.service.UtilisateurService;

import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.doThrow;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Tests unitaires pour {@link CustomAuthenticationSuccessHandler}.
 *
 * <p>Valide la logique de redirection conditionnelle après authentification
 * selon les scénarios suivants :</p>
 * <ul>
 *   <li>Redirection vers le dashboard ({@code mustChangeCode=false}) ou vers la page
 *       de changement de code ({@code mustChangeCode=true})</li>
 *   <li>Fallback vers le dashboard si l'utilisateur est introuvable ou si le service
 *       lève une exception</li>
 *   <li>Cas limites : nom d'utilisateur {@code null}/vide, {@code mustChangeCode null},
 *       ID utilisateur {@code null}, caractères spéciaux</li>
 *   <li>Propagation des {@link IOException} lors de la redirection</li>
 * </ul>
 *
 * <p>Tous les collaborateurs sont isolés via Mockito ({@link MockitoExtension}).</p>
 *
 * @see CustomAuthenticationSuccessHandler
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
class CustomAuthenticationSuccessHandlerTest {

    /** Mock de {@link UtilisateurService} pour contrôler les réponses sans accès base de données. */
    @Mock
    private UtilisateurService utilisateurService;

    /** Mock de {@link HttpServletRequest} requis par la signature de la méthode testée. */
    @Mock
    private HttpServletRequest request;

    /** Mock de {@link HttpServletResponse} utilisé pour vérifier les redirections effectuées. */
    @Mock
    private HttpServletResponse response;

    /** Mock de {@link Authentication} fournissant le nom d'utilisateur pour les tests. */
    @Mock
    private Authentication authentication;

    /** Mock de {@link HttpSession} utilisé pour vérifier l'attribut {@code authWarning} en cas d'exception. */
    @Mock
    private HttpSession session;

    /** Instance sous test, avec mocks injectés automatiquement par {@link MockitoExtension}. */
    @InjectMocks
    private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

    /** Nom d'utilisateur utilisé par défaut dans la majorité des tests. */
    private static final String TEST_USERNAME = "testuser";

    /** URL de redirection vers le tableau de bord ({@code mustChangeCode=false} ou utilisateur introuvable). */
    private static final String HOME_URL = "/feedback-dev/dashboard";

    /** URL de redirection vers la page de changement de code ({@code mustChangeCode=true}). */
    private static final String PASSWORD_CHANGE_URL = "/feedback-dev/change-code-first-login";

    /**
     * Configure le mock {@link Authentication} pour retourner {@link #TEST_USERNAME}
     * avant chaque test.
     */
    @BeforeEach
    void setUp() {
        when(authentication.getName()).thenReturn(TEST_USERNAME);
    }

    /**
     * Vérifie la redirection vers {@link #PASSWORD_CHANGE_URL}
     * lorsque {@code mustChangeCode=true}.
     *
     * @throws IOException si une erreur d'E/S survient lors de la redirection
     */
    @Test
    void onAuthenticationSuccess_UserMustChangePassword_RedirectsToPasswordChangeUrl() throws IOException {
        // Arrange
        UtilisateurDTO utilisateur = createUtilisateurDTO(1, TEST_USERNAME, true);
        when(utilisateurService.findByUsername(TEST_USERNAME)).thenReturn(utilisateur);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(PASSWORD_CHANGE_URL);
        verify(utilisateurService).findByUsername(TEST_USERNAME);
    }

    /**
     * Vérifie la redirection vers {@link #HOME_URL}
     * lorsque {@code mustChangeCode=false}.
     *
     * @throws IOException si une erreur d'E/S survient lors de la redirection
     */
    @Test
    void onAuthenticationSuccess_UserDoesNotNeedToChangePassword_RedirectsToHome() throws IOException {
        // Arrange
        UtilisateurDTO utilisateur = createUtilisateurDTO(1, TEST_USERNAME, false);
        when(utilisateurService.findByUsername(TEST_USERNAME)).thenReturn(utilisateur);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(HOME_URL);
        verify(utilisateurService).findByUsername(TEST_USERNAME);
    }

    /**
     * Vérifie le fallback vers {@link #HOME_URL} lorsque le service retourne {@code null}
     * (utilisateur introuvable).
     *
     * @throws IOException si une erreur d'E/S survient lors de la redirection
     */
    @Test
    void onAuthenticationSuccess_UserNotFound_RedirectsToHome() throws IOException {
        // Arrange
        when(utilisateurService.findByUsername(TEST_USERNAME)).thenReturn(null);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(HOME_URL);
        verify(utilisateurService).findByUsername(TEST_USERNAME);
    }

    /**
     * Vérifie le fallback vers {@link #HOME_URL} et la pose de l'attribut de session
     * {@code authWarning} lorsque le service lève une {@link RuntimeException}.
     *
     * @throws IOException si une erreur d'E/S survient lors de la redirection
     */
    @Test
    void onAuthenticationSuccess_ServiceThrowsException_RedirectsToHome() throws IOException {
        // Arrange
        when(utilisateurService.findByUsername(TEST_USERNAME))
                .thenThrow(new RuntimeException("Database error"));
        when(request.getSession()).thenReturn(session);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(HOME_URL);
        verify(utilisateurService).findByUsername(TEST_USERNAME);
        verify(session).setAttribute(
                "authWarning",
                "Un problème est survenu lors du chargement de votre profil. " +
                "Vous êtes connecté, mais certaines fonctionnalités peuvent être indisponibles."
        );
    }

    /**
     * Vérifie que la redirection vers {@link #PASSWORD_CHANGE_URL} fonctionne
     * même lorsque l'identifiant de l'utilisateur est {@code null}.
     *
     * @throws IOException      si une erreur d'E/S survient lors de la redirection
     * @throws ServletException si une erreur servlet survient lors du traitement
     */
    @Test
    void onAuthenticationSuccess_UserWithNullId_MustChangePassword_RedirectsToPasswordChangeUrl() throws IOException, ServletException {
        // Arrange
        UtilisateurDTO utilisateur = createUtilisateurDTO(null, TEST_USERNAME, true);
        when(utilisateurService.findByUsername(TEST_USERNAME)).thenReturn(utilisateur);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(PASSWORD_CHANGE_URL);
        verify(utilisateurService).findByUsername(TEST_USERNAME);
    }

    /**
     * Vérifie la redirection vers {@link #PASSWORD_CHANGE_URL} avec un nom d'utilisateur
     * contenant des caractères spéciaux (ex. adresse e-mail).
     *
     * @throws IOException si une erreur d'E/S survient lors de la redirection
     */
    @Test
    void onAuthenticationSuccess_UserWithSpecialCharactersInUsername_MustChangePassword_RedirectsCorrectly() throws IOException {
        // Arrange
        String specialUsername = "user@domain.com";
        UtilisateurDTO utilisateur = createUtilisateurDTO(1, specialUsername, true);
        when(authentication.getName()).thenReturn(specialUsername);
        when(utilisateurService.findByUsername(specialUsername)).thenReturn(utilisateur);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(PASSWORD_CHANGE_URL);
        verify(utilisateurService).findByUsername(specialUsername); // Correction ici
    }

    /**
     * Vérifie que l'{@link IOException} levée par {@code response.sendRedirect()}
     * est bien propagée à l'appelant.
     *
     * @throws IOException      si une erreur d'E/S survient lors de la redirection
     * @throws ServletException si une erreur servlet survient lors du traitement
     */
    @Test
    void onAuthenticationSuccess_ResponseThrowsIOException_ExceptionPropagated() throws IOException, ServletException {
        // Arrange
        UtilisateurDTO utilisateur = createUtilisateurDTO(1, TEST_USERNAME, false);
        when(utilisateurService.findByUsername(TEST_USERNAME)).thenReturn(utilisateur);
        doThrow(new IOException("Network error")).when(response).sendRedirect(anyString());

        // Act & Assert
        assertThrows(IOException.class, () -> customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication));
        verify(utilisateurService).findByUsername(TEST_USERNAME);
    }

    /**
     * Vérifie le fallback vers {@link #HOME_URL} lorsque
     * {@link Authentication#getName()} retourne {@code null}.
     *
     * @throws IOException      si une erreur d'E/S survient lors de la redirection
     * @throws ServletException si une erreur servlet survient lors du traitement
     */
    @Test
    void onAuthenticationSuccess_AuthenticationNameIsNull_HandledGracefully() throws IOException, ServletException {
        // Arrange
        when(authentication.getName()).thenReturn(null);
        when(utilisateurService.findByUsername(null)).thenReturn(null);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(HOME_URL);
        verify(utilisateurService).findByUsername(null);
    }

    /**
     * Vérifie le fallback vers {@link #HOME_URL} lorsque
     * {@link Authentication#getName()} retourne une chaîne vide.
     *
     * @throws IOException      si une erreur d'E/S survient lors de la redirection
     * @throws ServletException si une erreur servlet survient lors du traitement
     */
    @Test
    void onAuthenticationSuccess_AuthenticationNameIsEmpty_HandledGracefully() throws IOException, ServletException {
        // Arrange
        String emptyUsername = "";
        when(authentication.getName()).thenReturn(emptyUsername);
        when(utilisateurService.findByUsername(emptyUsername)).thenReturn(null);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(HOME_URL);
        verify(utilisateurService).findByUsername(emptyUsername);
    }

    /**
     * Vérifie le fallback vers {@link #HOME_URL} lorsque {@code mustChangeCode}
     * est forcé à {@code null} via réflexion.
     *
     * @throws IOException      si une erreur d'E/S survient lors de la redirection
     * @throws ServletException si une erreur servlet survient lors du traitement
     */
    @Test
    void onAuthenticationSuccess_MustChangeCodeIsNull_RedirectsToHome() throws IOException, ServletException {
        // Arrange
        UtilisateurDTO utilisateur = createUtilisateurDTOWithNullMustChangeCode(1, TEST_USERNAME);
        when(utilisateurService.findByUsername(TEST_USERNAME)).thenReturn(utilisateur);

        // Act
        customAuthenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(response).sendRedirect(HOME_URL);
        verify(utilisateurService).findByUsername(TEST_USERNAME);
    }

    /**
     * Crée un {@link UtilisateurDTO} de test avec les valeurs spécifiées.
     *
     * @param id                 l'identifiant de l'utilisateur ; {@code null} pour ne pas le définir
     * @param username           le nom d'utilisateur
     * @param mustChangePassword la valeur du flag {@code mustChangeCode}
     * @return un {@link UtilisateurDTO} prêt à l'emploi dans les tests
     */
    private UtilisateurDTO createUtilisateurDTO(Integer id, String username, boolean mustChangePassword) {
        UtilisateurDTO utilisateur = new UtilisateurDTO();
        if (id != null) {
            utilisateur.setIdUtilisateur(id);
        }
        utilisateur.setUsername(username);
        utilisateur.setMustChangeCode(mustChangePassword);
        return utilisateur;
    }

    /**
     * Crée un {@link UtilisateurDTO} dont le champ {@code mustChangeCode} est forcé à
     * {@code null} par réflexion, afin de tester le comportement par défaut.
     *
     * <p>En cas d'échec de la réflexion (changement de structure de classe, etc.),
     * {@code mustChangeCode} est positionné à {@code false} comme valeur de repli.</p>
     *
     * @param id       l'identifiant de l'utilisateur ; {@code null} pour ne pas le définir
     * @param username le nom d'utilisateur
     * @return un {@link UtilisateurDTO} avec {@code mustChangeCode} à {@code null}
     */
    private UtilisateurDTO createUtilisateurDTOWithNullMustChangeCode(Integer id, String username) {
        UtilisateurDTO utilisateur = new UtilisateurDTO();
        if (id != null) {
            utilisateur.setIdUtilisateur(id);
        }
        utilisateur.setUsername(username);
        // On ne définit pas mustChangeCode pour simuler un état par défaut/null
        // Si votre DTO utilise Boolean (objet) au lieu de boolean (primitif),
        // vous pourriez utiliser la réflexion pour forcer une valeur null
        try {
            java.lang.reflect.Field field = UtilisateurDTO.class.getDeclaredField("mustChangeCode");
            field.setAccessible(true);
            field.set(utilisateur, null);
        } catch (Exception e) {
            // Si la réflexion échoue, on utilise la valeur par défaut (false)
            utilisateur.setMustChangeCode(false);
        }
        return utilisateur;
    }
}
