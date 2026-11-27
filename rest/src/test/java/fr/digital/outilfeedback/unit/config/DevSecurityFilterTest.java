package fr.digital.outilfeedback.unit.config;

import fr.digital.outilfeedback.config.DevSecurityFilter;
import fr.digital.outilfeedback.config.UserEnvironment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

/**
 * Tests unitaires pour {@link DevSecurityFilter}.
 *
 * <p>Couvre :</p>
 * <ul>
 *   <li>{@link DevSecurityFilter#devSecurityFilterRegistration(DevSecurityFilter)} : bean d'enregistrement</li>
 *   <li>{@link DevSecurityFilter#doFilter} : construction du {@link UserEnvironment} à partir des en-têtes</li>
 *   <li>Constantes {@link DevSecurityFilter#USER_CONTEXT_HEADER} et {@link DevSecurityFilter#PROSPECT_USER_ID_HEADER}</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DevSecurityFilter")
class DevSecurityFilterTest {

    @Mock
    private FilterChain filterChain;

    private DevSecurityFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        filter = new DevSecurityFilter();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        request.setServletPath("/feedback-dev/feedback/all");
    }

    // -------------------------------------------------------------------------
    // Constantes
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constantes")
    class Constantes {

        @Test
        @DisplayName("USER_CONTEXT_HEADER doit valoir 'User-Context'")
        void userContextHeader() {
            assertThat(DevSecurityFilter.USER_CONTEXT_HEADER).isEqualTo("User-Context");
        }

        @Test
        @DisplayName("PROSPECT_USER_ID_HEADER doit valoir 'ProspectUserId'")
        void prospectUserIdHeader() {
            assertThat(DevSecurityFilter.PROSPECT_USER_ID_HEADER).isEqualTo("ProspectUserId");
        }
    }

    // -------------------------------------------------------------------------
    // devSecurityFilterRegistration()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("devSecurityFilterRegistration(DevSecurityFilter)")
    class DevSecurityFilterRegistration {

        @Test
        @DisplayName("doit retourner un FilterRegistrationBean non null")
        void doitRetournerBeanNonNull() {
            FilterRegistrationBean<DevSecurityFilter> bean =
                    filter.devSecurityFilterRegistration(filter);

            assertThat(bean).isNotNull();
        }

        @Test
        @DisplayName("doit être enabled")
        void doitEtreEnabled() {
            FilterRegistrationBean<DevSecurityFilter> bean =
                    filter.devSecurityFilterRegistration(filter);

            assertThat(bean.isEnabled()).isTrue();
        }

        @Test
        @DisplayName("doit contenir l'instance de filtre fournie")
        void doitContenirLeFiltre() {
            FilterRegistrationBean<DevSecurityFilter> bean =
                    filter.devSecurityFilterRegistration(filter);

            assertThat(bean.getFilter()).isSameAs(filter);
        }
    }

    // -------------------------------------------------------------------------
    // doFilter() — construction du UserEnvironment via User-Context header
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("doFilter() — User-Context header")
    class DoFilterUserContextHeader {

        @Test
        @DisplayName("doit construire le UserEnvironment à partir de l'en-tête User-Context (format cid;bid)")
        void doitConstruireContexteDepuisHeader() throws IOException, ServletException {
            request.addHeader("User-Context", "135694379;11315");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.userId()).isEqualTo("135694379");
            assertThat(stored.envCobp()).isEqualTo("11315");
        }

        @Test
        @DisplayName("doit positionner le channel à INTERNET")
        void doitPositionnerChannelInternet() throws IOException, ServletException {
            request.addHeader("User-Context", "userA;bankB");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.channel()).isEqualTo(UserEnvironment.Channel.INTERNET);
        }

        @Test
        @DisplayName("doit positionner companyCode avec le bid de l'en-tête")
        void doitPositionnerCompanyCode() throws IOException, ServletException {
            request.addHeader("User-Context", "cidTest;bidTest");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.companyCode()).isEqualTo("bidTest");
        }

        @Test
        @DisplayName("doit renseigner les valeurs techniques de test")
        void doitRenseignerValeursTechniques() throws IOException, ServletException {
            request.addHeader("User-Context", "cidTest;bidTest");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.issuer()).isEqualTo("testIssuer");
            assertThat(stored.correlationId()).isEqualTo("testCorrelationId");
            assertThat(stored.data()).containsEntry("FromHeader", "User-Context");
        }

        @Test
        @DisplayName("doit transmettre la requête à la chaîne après stockage du contexte")
        void doitTransmettreRequeteApresStockage() throws IOException, ServletException {
            request.addHeader("User-Context", "abc;def");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
        }
    }

    // -------------------------------------------------------------------------
    // doFilter() — fallback via ProspectUserId
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("doFilter() — fallback ProspectUserId")
    class DoFilterProspectUserIdFallback {

        @Test
        @DisplayName("doit utiliser ProspectUserId si User-Context est absent")
        void doitUtiliserProspectUserIdSiUserContextAbsent() throws IOException, ServletException {
            request.addHeader("ProspectUserId", "prospect123");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.userId()).isEqualTo("prospect123");
        }

        @Test
        @DisplayName("doit utiliser ProspectUserId si User-Context n'a pas de séparateur ';'")
        void doitUtiliserProspectUserIdSiUserContextMalForme() throws IOException, ServletException {
            request.addHeader("User-Context", "mauvais-format");
            request.addHeader("ProspectUserId", "prospect456");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.userId()).isEqualTo("prospect456");
        }

        @Test
        @DisplayName("doit utiliser ProspectUserId si User-Context n'a pas de bid après ';'")
        void doitUtiliserProspectUserIdSiBidAbsent() throws IOException, ServletException {
            request.addHeader("User-Context", "cidSeul;");
            request.addHeader("ProspectUserId", "prospect789");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.userId()).isEqualTo("prospect789");
            assertThat(stored.envCobp()).isEqualTo("11315");
        }

        @Test
        @DisplayName("le bid de fallback doit être '11315' quand ProspectUserId est utilisé")
        void doitUtiliserBidDefautAvecProspectUserId() throws IOException, ServletException {
            request.addHeader("ProspectUserId", "prospectX");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.envCobp()).isEqualTo("11315");
        }
    }

    // -------------------------------------------------------------------------
    // doFilter() — fallback userId par défaut
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("doFilter() — fallback userId par défaut")
    class DoFilterDefaultUserIdFallback {

        @Test
        @DisplayName("doit utiliser l'id par défaut '135694379' si aucun en-tête n'est fourni")
        void doitUtiliserIdParDefaut() throws IOException, ServletException {
            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.userId()).isEqualTo("135694379");
        }

        @Test
        @DisplayName("le bid de fallback doit être '11315' quand aucun en-tête n'est fourni")
        void doitUtiliserBidParDefaut() throws IOException, ServletException {
            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.envCobp()).isEqualTo("11315");
        }
    }

    // -------------------------------------------------------------------------
    // doFilter() — en-tête JWT ignoré
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("doFilter() — en-tête X-Downstream-JWT-Token ignoré")
    class DoFilterJwtHeaderIgnore {

        @Test
        @DisplayName("doit construire le contexte depuis User-Context même si un JWT est présent")
        void doitIgnorerJwtHeader() throws IOException, ServletException {
            request.addHeader("X-Downstream-JWT-Token", "eyJhbGciOiJSUzI1NiJ9.payload.signature");
            request.addHeader("User-Context", "cidJwt;bidJwt");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.userId()).isEqualTo("cidJwt");
        }

        @Test
        @DisplayName("doit traiter les chemins stepup comme les autres chemins")
        void doitTraiterCheminStepup() throws IOException, ServletException {
            request.addHeader("X-Downstream-JWT-Token", "some-token");
            request.setServletPath("/feedback-dev/stepup/validate");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            assertThat(getStoredUserEnvironment()).isNotNull();
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Récupère le {@link UserEnvironment} stocké comme attribut de requête par le filtre.
     */
    private UserEnvironment getStoredUserEnvironment() {
        return (UserEnvironment) request.getAttribute(DevSecurityFilter.USER_ENVIRONMENT_REQUEST_ATTRIBUTE);
    }
}
