package fr.bpce.digital.outilfeedback.unit.config.security;

import fr.bpce.digital.outilfeedback.config.security.MustChangePasswordFilter;
import fr.bpce.digital.outilfeedback.service.UtilisateurService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MustChangePasswordFilter")
class MustChangePasswordFilterTest {

    @Mock
    private UtilisateurService utilisateurService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain chain;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private MustChangePasswordFilter filter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void givenAuthenticatedUser(String username) {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn(username);
    }

    private void givenMustChangeCode(boolean mustChange) {
        when(utilisateurService.mustChangeCodeByUsername(anyString())).thenReturn(mustChange);
    }

    private void givenRequestUriAndMethod(String uri, String method) {
        when(request.getRequestURI()).thenReturn(uri);
        when(request.getMethod()).thenReturn(method);
    }

    private PrintWriter givenResponseWriter() throws IOException {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        when(response.getWriter()).thenReturn(pw);
        return pw;
    }

    // =========================================================================
    // 1. Utilisateur non authentifié / anonyme
    // =========================================================================

    @Nested
    @DisplayName("Utilisateur non authentifié ou anonyme")
    class UnauthenticatedUser {

        @Test
        @DisplayName("Aucune authentification → chaîne transmise sans traitement")
        void shouldPassThroughWhenNoAuthentication() throws IOException, ServletException {
            when(securityContext.getAuthentication()).thenReturn(null);

            filter.doFilter(request, response, chain);

            verify(chain).doFilter(request, response);
            verifyNoInteractions(utilisateurService);
        }

        @Test
        @DisplayName("Authentification non active → chaîne transmise sans traitement")
        void shouldPassThroughWhenNotAuthenticated() throws IOException, ServletException {
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.isAuthenticated()).thenReturn(false);

            filter.doFilter(request, response, chain);

            verify(chain).doFilter(request, response);
            verifyNoInteractions(utilisateurService);
        }

        @Test
        @DisplayName("Utilisateur anonyme → chaîne transmise sans traitement")
        void shouldPassThroughWhenAnonymousUser() throws IOException, ServletException {
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.isAuthenticated()).thenReturn(true);
            when(authentication.getName()).thenReturn("anonymousUser");

            filter.doFilter(request, response, chain);

            verify(chain).doFilter(request, response);
            verifyNoInteractions(utilisateurService);
        }
    }

    // =========================================================================
    // 2. mustChangeCode = false
    // =========================================================================

    @Nested
    @DisplayName("mustChangeCode = false")
    class MustChangeCodeFalse {

        @Test
        @DisplayName("Utilisateur authentifié sans obligation de changement → chaîne transmise")
        void shouldPassThroughWhenMustChangeCodeIsFalse() throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(false);
            givenRequestUriAndMethod("/feedback-dev/dashboard", "GET");

            filter.doFilter(request, response, chain);

            verify(chain).doFilter(request, response);
            verify(response, never()).sendRedirect(anyString());
            verify(response, never()).setStatus(anyInt());
        }
    }

    // =========================================================================
    // 3. mustChangeCode = true — chemins bloqués
    // =========================================================================

    @Nested
    @DisplayName("mustChangeCode = true — chemins bloqués")
    class MustChangeCodeTrueBlockedPaths {

        @Test
        @DisplayName("GET sur chemin non autorisé → redirection vers change-code-first-login")
        void shouldRedirectGetRequestToChangeCodePage() throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(true);
            givenRequestUriAndMethod("/feedback-dev/dashboard", "GET");

            filter.doFilter(request, response, chain);

            verify(response).setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            verify(response).sendRedirect("/feedback-dev/utilisateurs/change-code-first-login");
            verify(chain, never()).doFilter(any(), any());
        }

        @ParameterizedTest(name = "Méthode {0} → 403 Forbidden")
        @ValueSource(strings = {"POST", "PUT", "DELETE"})
        @DisplayName("Méthodes non-GET sur chemin non autorisé → 403 avec corps JSON")
        void shouldReturn403ForNonGetRequests(String method) throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(true);
            givenRequestUriAndMethod("/feedback-dev/dashboard", method);

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            when(response.getWriter()).thenReturn(pw);

            filter.doFilter(request, response, chain);

            pw.flush();
            verify(response).setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(response).setContentType("application/json");
            verify(response).setCharacterEncoding("UTF-8");
            org.assertj.core.api.Assertions.assertThat(sw.toString())
                    .contains("Vous devez changer votre code");
            verify(chain, never()).doFilter(any(), any());
        }

        @Test
        @DisplayName("Corps JSON de la réponse 403 contient les clés error et redirectTo")
        void shouldReturn403WithCorrectJsonBody() throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(true);
            givenRequestUriAndMethod("/feedback-dev/some-resource", "POST");

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            when(response.getWriter()).thenReturn(pw);

            filter.doFilter(request, response, chain);

            pw.flush();
            String body = sw.toString();
            org.assertj.core.api.Assertions.assertThat(body)
                    .contains("\"error\"")
                    .contains("Vous devez changer votre code")
                    .contains("\"redirectTo\"")
                    .contains("/feedback-dev/utilisateurs/change-code-first-login");
        }
    }

    // =========================================================================
    // 4. mustChangeCode = true — chemins autorisés (liste blanche)
    // =========================================================================

    @Nested
    @DisplayName("mustChangeCode = true — chemins autorisés (liste blanche)")
    class AllowedPaths {

        private void assertPassThrough(String uri, String method) throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(true);
            givenRequestUriAndMethod(uri, method);

            filter.doFilter(request, response, chain);

            verify(chain).doFilter(request, response);
            verify(response, never()).sendRedirect(anyString());
            verify(response, never()).setStatus(anyInt());

            // Réinitialisation pour les appels paramétrés successifs
            reset(chain, response, utilisateurService);
        }

        @ParameterizedTest(name = "GET {0} → autorisé")
        @ValueSource(strings = {
                "/feedback-dev/resources/css/style.css",
                "/feedback-dev/resources/js/app.js"
        })
        @DisplayName("Ressources statiques → autorisées")
        void shouldAllowStaticResources(String uri) throws IOException, ServletException {
            assertPassThrough(uri, "GET");
        }

        @ParameterizedTest(name = "{1} {0} → autorisé")
        @CsvSource({
                "/feedback-dev/login,  GET",
                "/feedback-dev/login,  POST",
                "/feedback-dev/logout, POST"
        })
        @DisplayName("Pages login / logout → autorisées")
        void shouldAllowLoginLogout(String uri, String method) throws IOException, ServletException {
            assertPassThrough(uri.trim(), method.trim());
        }

        @ParameterizedTest(name = "GET {0} → autorisé")
        @ValueSource(strings = {"/error", "/favicon.ico"})
        @DisplayName("Chemins système → autorisés")
        void shouldAllowSystemPaths(String uri) throws IOException, ServletException {
            assertPassThrough(uri, "GET");
        }

        @ParameterizedTest(name = "{1} {0} → autorisé")
        @CsvSource({
                "/feedback-dev/utilisateurs/change-code-first-login, GET",
                "/feedback-dev/utilisateurs/change-code-first-login, POST",
                "/feedback-dev/utilisateurs/change-code,             POST",
                "/feedback-dev/utilisateurs/change-code,             GET"
        })
        @DisplayName("Chemins de changement de code → autorisés")
        void shouldAllowChangeCodePaths(String uri, String method) throws IOException, ServletException {
            assertPassThrough(uri.trim(), method.trim());
        }

        @Test
        @DisplayName("GET /utilisateurs/current/must-change-code → autorisé")
        void shouldAllowMustChangeCodeStatusEndpoint() throws IOException, ServletException {
            assertPassThrough("/feedback-dev/utilisateurs/current/must-change-code", "GET");
        }

        @Test
        @DisplayName("PUT /utilisateurs/{id}/code → autorisé")
        void shouldAllowPutOnUserCodeEndpoint() throws IOException, ServletException {
            assertPassThrough("/feedback-dev/utilisateurs/42/code", "PUT");
        }

        @Test
        @DisplayName("POST /utilisateurs/{id}/code → bloqué (seul PUT est autorisé)")
        void shouldBlockPostOnUserCodeEndpoint() throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(true);
            givenRequestUriAndMethod("/feedback-dev/utilisateurs/42/code", "POST");
            givenResponseWriter();

            filter.doFilter(request, response, chain);

            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(chain, never()).doFilter(any(), any());
        }
    }

    // =========================================================================
    // 5. En-tête HSTS
    // =========================================================================

    @Nested
    @DisplayName("En-tête Strict-Transport-Security")
    class HstsHeader {

        @Test
        @DisplayName("HSTS ajouté lors d'une redirection GET")
        void shouldAddHstsHeaderOnGetRedirect() throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(true);
            givenRequestUriAndMethod("/feedback-dev/dashboard", "GET");

            filter.doFilter(request, response, chain);

            verify(response).setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        @Test
        @DisplayName("HSTS ajouté lors d'une réponse 403")
        void shouldAddHstsHeaderOn403() throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(true);
            givenRequestUriAndMethod("/feedback-dev/dashboard", "POST");
            givenResponseWriter();

            filter.doFilter(request, response, chain);

            verify(response).setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        @Test
        @DisplayName("HSTS non ajouté lorsque la requête est transmise normalement")
        void shouldNotAddHstsHeaderWhenPassThrough() throws IOException, ServletException {
            givenAuthenticatedUser("user");
            givenMustChangeCode(false);
            givenRequestUriAndMethod("/feedback-dev/dashboard", "GET");

            filter.doFilter(request, response, chain);

            verify(response, never()).setHeader(eq("Strict-Transport-Security"), anyString());
        }
    }

    // =========================================================================
    // 6. Vérification de l'appel au service
    // =========================================================================

    @Nested
    @DisplayName("Appel au UtilisateurService")
    class ServiceInteraction {

        @Test
        @DisplayName("mustChangeCodeByUsername appelé avec le nom de l'utilisateur authentifié")
        void shouldCallServiceWithAuthenticatedUsername() throws IOException, ServletException {
            givenAuthenticatedUser("john.doe");
            givenMustChangeCode(false);
            givenRequestUriAndMethod("/feedback-dev/dashboard", "GET");

            filter.doFilter(request, response, chain);

            verify(utilisateurService).mustChangeCodeByUsername("john.doe");
        }

        @Test
        @DisplayName("mustChangeCodeByUsername non appelé pour un utilisateur anonyme")
        void shouldNotCallServiceForAnonymousUser() throws IOException, ServletException {
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.isAuthenticated()).thenReturn(true);
            when(authentication.getName()).thenReturn("anonymousUser");

            filter.doFilter(request, response, chain);

            verifyNoInteractions(utilisateurService);
        }
    }
}
