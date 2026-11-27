package fr.bpce.digital.outilfeedback.unit.config;

import fr.bpce.b3c.framework.common.enums.Channel;
import fr.bpce.b3c.framework.common.models.UserEnvironment;
import fr.bpce.b3c.framework.user.context.filter.AbstractSecurityFilter;
import fr.bpce.b3c.framework.user.context.filter.BapiJwtSecurityFilter;
import fr.bpce.digital.outilfeedback.config.DevSecurityFilter;

import org.junit.jupiter.api.AfterEach;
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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

import java.io.IOException;
import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests unitaires pour {@link DevSecurityFilter}.
 *
 * <p>Couvre :</p>
 * <ul>
 *   <li>{@link DevSecurityFilter#init()} : désactivation du filtre JWT BAPI</li>
 *   <li>{@link DevSecurityFilter#requestContextListener()} : bean de portée requête</li>
 *   <li>{@link DevSecurityFilter#devSecurityFilterRegistration(DevSecurityFilter)} : bean d'enregistrement</li>
 *   <li>{@link DevSecurityFilter#doFilter} : délégation JWT, construction du contexte utilisateur</li>
 *   <li>Constante {@link DevSecurityFilter#USER_CONTEXT_HEADER}</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DevSecurityFilter")
class DevSecurityFilterTest {

    @Mock
    private FilterChain filterChain;

    @Mock
    private BapiJwtSecurityFilter bapiJwtSecurityFilter;

    @Mock
    @SuppressWarnings("unchecked")
    private FilterRegistrationBean<BapiJwtSecurityFilter> bapiJwtRegistration;

    private DevSecurityFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        filter = new DevSecurityFilter();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        // Initialise le RequestContextHolder requis par storeUserEnvironment()
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    // -------------------------------------------------------------------------
    // Constante
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("USER_CONTEXT_HEADER")
    class UserContextHeaderConstant {

        @Test
        @DisplayName("doit valoir 'User-Context'")
        void doitValoir() {
            assertThat(DevSecurityFilter.USER_CONTEXT_HEADER).isEqualTo("User-Context");
        }
    }

    // -------------------------------------------------------------------------
    // init()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("init()")
    class Init {

        @Test
        @DisplayName("doit désactiver bapiJwtRegistration quand il est présent")
        void doitDesactiverBapiJwtRegistration() throws Exception {
            injectField(filter, "bapiJwtRegistration", bapiJwtRegistration);

            filter.init();

            verify(bapiJwtRegistration).setEnabled(false);
        }

        @Test
        @DisplayName("ne doit pas lever d'exception quand bapiJwtRegistration est null")
        void neDoitPasLeverExceptionSiBapiJwtRegistrationNull() {
            // bapiJwtRegistration est null par défaut (@Autowired(required=false))
            org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> filter.init());
        }

        @Test
        @DisplayName("ne doit pas appeler setEnabled quand bapiJwtRegistration est null")
        void neDoitPasAppelerSetEnabledSiNull() throws Exception {
            // Pas d'injection → bapiJwtRegistration reste null
            filter.init();

            verifyNoInteractions(bapiJwtRegistration);
        }
    }

    // -------------------------------------------------------------------------
    // requestContextListener()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("requestContextListener()")
    class RequestContextListenerBean {

        @Test
        @DisplayName("doit retourner une instance non null")
        void doitRetournerInstanceNonNull() {
            assertThat(filter.requestContextListener()).isNotNull();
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
    // doFilter() — délégation au filtre JWT BAPI
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("doFilter() — délégation JWT")
    class DoFilterJwtDelegation {

        @Test
        @DisplayName("doit déléguer à bapiJwtSecurityFilter si X-Downstream-JWT-Token est présent et filtre disponible")
        void doitDeleguerSiJwtHeaderPresent() throws IOException, ServletException {
            injectField(filter, "bapiJwtSecurityFilter", bapiJwtSecurityFilter);
            request.addHeader("X-Downstream-JWT-Token", "eyJhbGciOiJSUzI1NiJ9.payload.signature");
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            verify(bapiJwtSecurityFilter).doFilter(request, response, filterChain);
            verifyNoInteractions(filterChain);
        }

        @Test
        @DisplayName("ne doit pas déléguer à bapiJwtSecurityFilter si le filtre est null")
        void neDoitPasDeleguerSiBapiJwtNull() throws IOException, ServletException {
            // bapiJwtSecurityFilter reste null
            request.addHeader("X-Downstream-JWT-Token", "some-token");
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("ne doit pas déléguer à bapiJwtSecurityFilter si le chemin est stepup")
        void neDoitPasDeleguerSiCheminStepup() throws IOException, ServletException {
            injectField(filter, "bapiJwtSecurityFilter", bapiJwtSecurityFilter);
            request.addHeader("X-Downstream-JWT-Token", "some-token");
            request.setServletPath("/feedback-dev/stepup/validate");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(bapiJwtSecurityFilter);
        }

        @Test
        @DisplayName("ne doit pas déléguer à bapiJwtSecurityFilter si X-Downstream-JWT-Token est absent")
        void neDoitPasDeleguerSiPasDeJwtHeader() throws IOException, ServletException {
            injectField(filter, "bapiJwtSecurityFilter", bapiJwtSecurityFilter);
            request.setServletPath("/feedback-dev/feedback/all");
            // Pas d'en-tête JWT

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(bapiJwtSecurityFilter);
        }

        @Test
        @DisplayName("ne doit pas déléguer pour /feedback-dev/stepup/ même si JWT header présent")
        void neDoitPasDeleguerPourStepupRootPath() throws IOException, ServletException {
            injectField(filter, "bapiJwtSecurityFilter", bapiJwtSecurityFilter);
            request.addHeader("X-Downstream-JWT-Token", "some-token");
            request.setServletPath("/feedback-dev/stepup/");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(bapiJwtSecurityFilter);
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
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.getUserId()).isEqualTo("135694379");
            assertThat(stored.getEnvCobp()).isEqualTo("11315");
        }

        @Test
        @DisplayName("doit positionner le channel à INTERNET")
        void doitPositionnerChannelInternet() throws IOException, ServletException {
            request.addHeader("User-Context", "userA;bankB");
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.getChannel()).isEqualTo(Channel.INTERNET);
        }

        @Test
        @DisplayName("doit positionner companyCode avec le bid de l'en-tête")
        void doitPositionnerCompanyCode() throws IOException, ServletException {
            request.addHeader("User-Context", "cidTest;bidTest");
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.getCompanyCode()).isEqualTo("bidTest");
        }

        @Test
        @DisplayName("doit transmettre la requête à la chaîne après stockage du contexte")
        void doitTransmettreRequeteApresStockage() throws IOException, ServletException {
            request.addHeader("User-Context", "abc;def");
            request.setServletPath("/feedback-dev/feedback/all");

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
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.getUserId()).isEqualTo("prospect123");
        }

        @Test
        @DisplayName("doit utiliser ProspectUserId si User-Context est mal formé")
        void doitUtiliserProspectUserIdSiUserContextMalForme() throws IOException, ServletException {
            // Sans séparateur ';' → split()[1] provoque ArrayIndexOutOfBoundsException
            request.addHeader("User-Context", "mauvais-format");
            request.addHeader("ProspectUserId", "prospect456");
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.getUserId()).isEqualTo("prospect456");
        }

        @Test
        @DisplayName("le bid de fallback doit être '11315' quand ProspectUserId est utilisé")
        void doitUtiliserBidDefautAvecProspectUserId() throws IOException, ServletException {
            request.addHeader("ProspectUserId", "prospectX");
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.getEnvCobp()).isEqualTo("11315");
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
            request.setServletPath("/feedback-dev/feedback/all");
            // Aucun en-tête User-Context ni ProspectUserId

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.getUserId()).isEqualTo("135694379");
        }

        @Test
        @DisplayName("le bid de fallback doit être '11315' quand aucun en-tête n'est fourni")
        void doitUtiliserBidParDefaut() throws IOException, ServletException {
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            UserEnvironment stored = getStoredUserEnvironment();
            assertThat(stored).isNotNull();
            assertThat(stored.getEnvCobp()).isEqualTo("11315");
        }

        @Test
        @DisplayName("doit transmettre la requête à la chaîne même avec le fallback par défaut")
        void doitTransmettreRequeteAvecFallback() throws IOException, ServletException {
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
        }
    }

    // -------------------------------------------------------------------------
    // doFilter() — chemin stepup avec délégation annulée
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("doFilter() — chemin stepup")
    class DoFilterStepupPath {

        @Test
        @DisplayName("ne doit pas déléguer au filtre JWT pour /feedback-dev/stepup/validate même avec JWT header")
        void neDoitPasDeleguerPourStepupValidate() throws IOException, ServletException {
            injectField(filter, "bapiJwtSecurityFilter", bapiJwtSecurityFilter);
            request.addHeader("X-Downstream-JWT-Token", "some-token");
            request.setServletPath("/feedback-dev/stepup/validate");

            filter.doFilter(request, response, filterChain);

            verifyNoInteractions(bapiJwtSecurityFilter);
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("ne doit pas déléguer au filtre JWT pour /feedback-dev/stepup/any/sub/path")
        void neDoitPasDeleguerPourStepupSousChemins() throws IOException, ServletException {
            injectField(filter, "bapiJwtSecurityFilter", bapiJwtSecurityFilter);
            request.addHeader("X-Downstream-JWT-Token", "some-token");
            request.setServletPath("/feedback-dev/stepup/iag/check");

            filter.doFilter(request, response, filterChain);

            verifyNoInteractions(bapiJwtSecurityFilter);
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("doit déléguer au filtre JWT pour les chemins hors stepup")
        void doitDeleguerPourCheminHorsStepup() throws IOException, ServletException {
            injectField(filter, "bapiJwtSecurityFilter", bapiJwtSecurityFilter);
            request.addHeader("X-Downstream-JWT-Token", "some-token");
            request.setServletPath("/feedback-dev/feedback/all");

            filter.doFilter(request, response, filterChain);

            verify(bapiJwtSecurityFilter).doFilter(request, response, filterChain);
            verifyNoInteractions(filterChain);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Récupère le {@link UserEnvironment} stocké comme attribut de requête
     * par {@link AbstractSecurityFilter#storeUserEnvironment(UserEnvironment)}.
     */
    private UserEnvironment getStoredUserEnvironment() {
        return (UserEnvironment) request.getAttribute(
                AbstractSecurityFilter.USER_ENVIRONMENT_REQUEST_ATTRIBUTE);
    }

    /**
     * Injecte une valeur dans un champ privé ou package-private par réflexion.
     */
    private static void injectField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Impossible d'injecter le champ '" + fieldName + "'", e);
        }
    }
}
