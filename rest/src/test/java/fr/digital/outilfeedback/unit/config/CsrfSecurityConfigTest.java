package fr.bpce.digital.outilfeedback.unit.config;

import fr.bpce.digital.outilfeedback.config.CsrfSecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.util.matcher.RequestMatcher;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour {@link CsrfSecurityConfig}.
 * <p>
 * Valide que les méthodes statiques utilitaires produisent une configuration CSRF
 * conforme à l'ADR-CSRF-001 sans nécessiter de contexte Spring.
 * </p>
 */
@DisplayName("CsrfSecurityConfig — Tests unitaires")
class CsrfSecurityConfigTest {

    // -------------------------------------------------------------------------
    // buildCsrfTokenRepository()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("buildCsrfTokenRepository()")
    class BuildCsrfTokenRepositoryTests {

        @Test
        @DisplayName("doit retourner une instance non nulle")
        void shouldReturnNonNull() {
            CsrfTokenRepository repo = CsrfSecurityConfig.buildCsrfTokenRepository();
            assertThat(repo).isNotNull();
        }

        @Test
        @DisplayName("doit retourner un CookieCsrfTokenRepository")
        void shouldReturnCookieCsrfTokenRepository() {
            CsrfTokenRepository repo = CsrfSecurityConfig.buildCsrfTokenRepository();
            assertThat(repo).isInstanceOf(CookieCsrfTokenRepository.class);
        }
    }

    // -------------------------------------------------------------------------
    // buildCsrfProtectionMatcher()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("buildCsrfProtectionMatcher()")
    class BuildCsrfProtectionMatcherTests {

        @Test
        @DisplayName("doit retourner un matcher non nul")
        void shouldReturnNonNull() {
            RequestMatcher matcher = CsrfSecurityConfig.buildCsrfProtectionMatcher();
            assertThat(matcher).isNotNull();
        }

        @Test
        @DisplayName("POST sur /feedback/feedback doit correspondre (protégé)")
        void shouldMatchPostOnProtectedPath() {
            RequestMatcher matcher = CsrfSecurityConfig.buildCsrfProtectionMatcher();
            MockHttpServletRequest request = new MockHttpServletRequest(HttpMethod.POST.name(), "/feedback-dev/feedback");
            assertThat(matcher.matches(request)).isTrue();
        }

        @Test
        @DisplayName("GET sur /feedback/feedback ne doit pas correspondre (méthode non mutante)")
        void shouldNotMatchGetRequest() {
            RequestMatcher matcher = CsrfSecurityConfig.buildCsrfProtectionMatcher();
            MockHttpServletRequest request = new MockHttpServletRequest(HttpMethod.GET.name(), "/feedback-dev/feedback");
            assertThat(matcher.matches(request)).isFalse();
        }

        @Test
        @DisplayName("POST sur /feedback/addFeedback ne doit pas correspondre (endpoint exclu)")
        void shouldNotMatchAddFeedbackEndpoint() {
            RequestMatcher matcher = CsrfSecurityConfig.buildCsrfProtectionMatcher();
            MockHttpServletRequest request = new MockHttpServletRequest(HttpMethod.POST.name(), "/feedback-dev/addFeedback");
            assertThat(matcher.matches(request)).isFalse();
        }

        @Test
        @DisplayName("POST sur /feedback/stepup/bapi/f3cDemo ne doit pas correspondre (endpoint exclu)")
        void shouldNotMatchStepupEndpoint() {
            RequestMatcher matcher = CsrfSecurityConfig.buildCsrfProtectionMatcher();
            MockHttpServletRequest request = new MockHttpServletRequest(HttpMethod.POST.name(), "/feedback-dev/stepup/bapi/f3cDemo");
            assertThat(matcher.matches(request)).isFalse();
        }

        @Test
        @DisplayName("PUT sur /feedback/utilisateurs/1/code doit correspondre (protégé)")
        void shouldMatchPutOnProtectedPath() {
            RequestMatcher matcher = CsrfSecurityConfig.buildCsrfProtectionMatcher();
            MockHttpServletRequest request = new MockHttpServletRequest(HttpMethod.PUT.name(), "/feedback-dev/utilisateurs/1/code");
            assertThat(matcher.matches(request)).isTrue();
        }

        @Test
        @DisplayName("DELETE sur /feedback/admin/users/1 doit correspondre (protégé)")
        void shouldMatchDeleteOnProtectedPath() {
            RequestMatcher matcher = CsrfSecurityConfig.buildCsrfProtectionMatcher();
            MockHttpServletRequest request = new MockHttpServletRequest(HttpMethod.DELETE.name(), "/feedback-dev/admin/users/1");
            assertThat(matcher.matches(request)).isTrue();
        }

        @Test
        @DisplayName("PATCH sur /feedback/admin/users/1 doit correspondre (protégé)")
        void shouldMatchPatchOnProtectedPath() {
            RequestMatcher matcher = CsrfSecurityConfig.buildCsrfProtectionMatcher();
            MockHttpServletRequest request = new MockHttpServletRequest(HttpMethod.PATCH.name(), "/feedback-dev/admin/users/1");
            assertThat(matcher.matches(request)).isTrue();
        }
    }

    // -------------------------------------------------------------------------
    // disableForTestProfile() — couverture via intégration Spring
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("disableForTestProfile()")
    class DisableForTestProfileTests {

        @Test
        @DisplayName("buildCsrfTokenRepository() ne doit pas retourner null (méthode indépendante)")
        void buildCsrfTokenRepositoryShouldBeCallableMultipleTimes() {
            // Valide que la méthode statique est idempotente et ne lève pas d'exception
            CsrfTokenRepository repo1 = CsrfSecurityConfig.buildCsrfTokenRepository();
            CsrfTokenRepository repo2 = CsrfSecurityConfig.buildCsrfTokenRepository();
            assertThat(repo1).isNotNull();
            assertThat(repo2).isNotNull();
            // Deux appels retournent des instances distinctes
            assertThat(repo1).isNotSameAs(repo2);
        }
    }
}
