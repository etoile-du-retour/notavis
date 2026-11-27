package fr.digital.notavis.unit.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import fr.digital.notavis.config.AppConfig;
import fr.digital.notavis.config.TestSecurityConfig;
import fr.digital.notavis.config.security.CustomAuthenticationSuccessHandler;
import fr.digital.notavis.config.security.MustChangePasswordFilter;
import fr.digital.notavis.logger.LoggerWrapper;
import fr.digital.notavis.service.CustomUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@SpringBootTest(classes = {AppConfig.class, TestSecurityConfig.class})
@ActiveProfiles("test")
@DisplayName("AppConfig — Tests unitaires")
class AppConfigTest {

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

    @MockitoBean
    private MustChangePasswordFilter mustChangePasswordFilter;

    @Autowired
    private AppConfig appConfig;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Logger logger;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Autowired
    private DaoAuthenticationProvider authenticationProvider;

    @Autowired
    private FilterRegistrationBean<MustChangePasswordFilter> mustChangePasswordFilterRegistration;

    @Autowired
    private ClassLoaderTemplateResolver templateResolver;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Autowired
    private ThymeleafViewResolver viewResolver;

    // -------------------------------------------------------------------------
    // ObjectMapper
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("ObjectMapper")
    class ObjectMapperTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(objectMapper).isNotNull();
        }

        @Test
        @DisplayName("Doit avoir INDENT_OUTPUT activé")
        void shouldHaveIndentOutputEnabled() {
            assertThat(objectMapper.isEnabled(SerializationFeature.INDENT_OUTPUT)).isTrue();
        }

        @Test
        @DisplayName("Doit ignorer les propriétés inconnues")
        void shouldIgnoreUnknownProperties() {
            assertThat(objectMapper.isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)).isFalse();
        }
    }

    // -------------------------------------------------------------------------
    // ModelMapper
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("ModelMapper")
    class ModelMapperTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(modelMapper).isNotNull();
        }

        @Test
        @DisplayName("Doit être une instance de ModelMapper")
        void shouldBeInstanceOfModelMapper() {
            assertThat(modelMapper).isInstanceOf(ModelMapper.class);
        }
    }

    // -------------------------------------------------------------------------
    // Logger
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Logger")
    class LoggerTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(logger).isNotNull();
        }

        @Test
        @DisplayName("Doit avoir le nom de LoggerWrapper")
        void shouldHaveLoggerWrapperName() {
            assertThat(logger.getName()).isEqualTo(LoggerWrapper.class.getName());
        }
    }

    // -------------------------------------------------------------------------
    // PasswordEncoder
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("PasswordEncoder")
    class PasswordEncoderTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(passwordEncoder).isNotNull();
        }

        @Test
        @DisplayName("Doit être une instance de BCryptPasswordEncoder")
        void shouldBeBCryptPasswordEncoder() {
            assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
        }

        @Test
        @DisplayName("Doit encoder et vérifier un mot de passe correctement")
        void shouldEncodeAndMatchPassword() {
            String rawPassword = "monCodeSecret";
            String encoded = passwordEncoder.encode(rawPassword);
            assertThat(passwordEncoder.matches(rawPassword, encoded)).isTrue();
        }

        @Test
        @DisplayName("Ne doit pas correspondre à un mot de passe incorrect")
        void shouldNotMatchWrongPassword() {
            String encoded = passwordEncoder.encode("bonCode");
            assertThat(passwordEncoder.matches("mauvaisCode", encoded)).isFalse();
        }
    }

    // -------------------------------------------------------------------------
    // CORS
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("CORS")
    class CorsTests {

        private CorsConfiguration corsConfig;

        @BeforeEach
        void setUp() {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.setRequestURI("/feedback/addFeedback");
            corsConfig = corsConfigurationSource.getCorsConfiguration(request);
        }

        @Test
        @DisplayName("La source CORS doit être non nulle")
        void sourceShouldNotBeNull() {
            assertThat(corsConfigurationSource).isNotNull();
        }

        @ParameterizedTest
        @ValueSource(strings = {"/notavis/dashboard", "/notavis/utilisateurs/all",
                                "/feedback/addFeedback", "/feedback/all"})
        @DisplayName("La configuration CORS doit couvrir /notavis/** et les deux endpoints /feedback")
        void configShouldNotBeNullForCoveredPaths(String uri) {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.setRequestURI(uri);
            assertThat(corsConfigurationSource.getCorsConfiguration(request)).isNotNull();
        }

        @Test
        @DisplayName("Doit autoriser les origines configurées")
        void shouldAllowConfiguredOrigins() {
            assertThat(corsConfig.getAllowedOrigins()).containsExactlyInAnyOrder(
                    appConfig.getAllowedOrigins()
            );
        }

        @Test
        @DisplayName("Doit autoriser les méthodes HTTP configurées")
        void shouldAllowConfiguredMethods() {
            assertThat(corsConfig.getAllowedMethods()).containsExactlyInAnyOrder(
                    appConfig.getAllowedMethods()
            );
        }

        @Test
        @DisplayName("Doit autoriser les en-têtes configurés")
        void shouldAllowConfiguredHeaders() {
            assertThat(corsConfig.getAllowedHeaders()).containsExactlyInAnyOrder(
                    HttpHeaders.CONTENT_TYPE,
                    HttpHeaders.AUTHORIZATION
            );
        }

        @Test
        @DisplayName("Doit autoriser les credentials")
        void shouldAllowCredentials() {
            assertThat(corsConfig.getAllowCredentials()).isTrue();
        }

        @ParameterizedTest
        @ValueSource(strings = {"/autre-chemin/resource", "/feedback/utilisateurs/all", "/feedback/dashboard"})
        @DisplayName("Ne doit pas retourner de config CORS pour un chemin non couvert")
        void shouldReturnNullForUncoveredPath(String uri) {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.setRequestURI(uri);
            CorsConfiguration config = corsConfigurationSource.getCorsConfiguration(request);
            assertThat(config).isNull();
        }
    }

    // -------------------------------------------------------------------------
    // SecurityFilterChain
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("SecurityFilterChain")
    class SecurityFilterChainTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(securityFilterChain).isNotNull();
        }

        @Test
        @DisplayName("Doit contenir des filtres")
        void shouldContainFilters() {
            assertThat(securityFilterChain.getFilters()).isNotEmpty();
        }

        @Test
        @DisplayName("Doit contenir MustChangePasswordFilter dans la chaîne")
        void shouldContainMustChangePasswordFilter() {
            boolean contains = securityFilterChain.getFilters().stream()
                    .anyMatch(MustChangePasswordFilter.class::isInstance);
            assertThat(contains).isTrue();
        }
    }

    // -------------------------------------------------------------------------
    // Thymeleaf — TemplateResolver
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Thymeleaf — ClassLoaderTemplateResolver")
    class TemplateResolverTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(templateResolver).isNotNull();
        }

        @Test
        @DisplayName("Doit avoir le préfixe /templates/")
        void shouldHaveCorrectPrefix() {
            assertThat(templateResolver.getPrefix()).isEqualTo("/templates/");
        }

        @Test
        @DisplayName("Doit avoir le suffixe .html")
        void shouldHaveCorrectSuffix() {
            assertThat(templateResolver.getSuffix()).isEqualTo(".html");
        }

        @Test
        @DisplayName("Doit avoir l'encodage UTF-8")
        void shouldHaveUtf8Encoding() {
            assertThat(templateResolver.getCharacterEncoding()).isEqualTo("UTF-8");
        }

        @Test
        @DisplayName("Le cache doit être désactivé")
        void shouldHaveCacheDisabled() {
            assertThat(templateResolver.isCacheable()).isFalse();
        }
    }

    // -------------------------------------------------------------------------
    // Thymeleaf — SpringTemplateEngine
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Thymeleaf — SpringTemplateEngine")
    class TemplateEngineTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(templateEngine).isNotNull();
        }

        @Test
        @DisplayName("Doit avoir un résolveur de templates configuré")
        void shouldHaveTemplateResolverConfigured() {
            assertThat(templateEngine.getTemplateResolvers()).isNotEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // Thymeleaf — ThymeleafViewResolver
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Thymeleaf — ThymeleafViewResolver")
    class ViewResolverTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(viewResolver).isNotNull();
        }

        @Test
        @DisplayName("Doit avoir l'ordre 1")
        void shouldHaveOrderOne() {
            assertThat(viewResolver.getOrder()).isEqualTo(1);
        }

        @Test
        @DisplayName("Doit avoir l'encodage UTF-8")
        void shouldHaveUtf8Encoding() {
            assertThat(viewResolver.getCharacterEncoding()).isEqualTo("UTF-8");
        }
    }

    // -------------------------------------------------------------------------
    // Accesseurs publics
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Accesseurs publics")
    class AccessorTests {

        @Test
        @DisplayName("getAllowedOrigins() doit retourner les origines configurées (serveur de dev du front Angular)")
        void shouldReturnAllowedOrigins() {
            assertThat(appConfig.getAllowedOrigins()).containsExactly("http://localhost:4200");
        }

        @Test
        @DisplayName("getAllowedMethods() doit retourner les méthodes configurées")
        void shouldReturnAllowedMethods() {
            assertThat(appConfig.getAllowedMethods())
                    .containsExactlyInAnyOrder("GET", "POST", "PUT", "OPTIONS");
        }

        @Test
        @DisplayName("getAllowedHeaders() doit retourner les en-têtes configurés")
        void shouldReturnAllowedHeaders() {
            assertThat(appConfig.getAllowedHeaders())
                    .containsExactlyInAnyOrder(HttpHeaders.CONTENT_TYPE, HttpHeaders.AUTHORIZATION);
        }

        @Test
        @DisplayName("getLoginUrl() doit retourner l'URL de login")
        void shouldReturnLoginUrl() {
            assertThat(appConfig.getLoginUrl()).isEqualTo("/notavis/login");
        }

        @Test
        @DisplayName("getChangeCodeFirstLoginUrl() doit retourner l'URL de changement de code")
        void shouldReturnChangeCodeFirstLoginUrl() {
            assertThat(appConfig.getChangeCodeFirstLoginUrl())
                    .isEqualTo("/notavis/change-code-first-login");
        }
    }

    // -------------------------------------------------------------------------
    // DaoAuthenticationProvider
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("DaoAuthenticationProvider")
    class AuthenticationProviderTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(authenticationProvider).isNotNull();
        }

        @Test
        @DisplayName("Doit être une instance de DaoAuthenticationProvider")
        void shouldBeDaoAuthenticationProvider() {
            assertThat(authenticationProvider).isInstanceOf(DaoAuthenticationProvider.class);
        }
    }

    // -------------------------------------------------------------------------
    // FilterRegistrationBean — MustChangePasswordFilter désactivé
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("FilterRegistrationBean<MustChangePasswordFilter>")
    class MustChangePasswordFilterRegistrationTests {

        @Test
        @DisplayName("Doit être non null")
        void shouldNotBeNull() {
            assertThat(mustChangePasswordFilterRegistration).isNotNull();
        }

        @Test
        @DisplayName("Doit être désactivé pour éviter le double enregistrement")
        void shouldBeDisabled() {
            assertThat(mustChangePasswordFilterRegistration.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("Doit encapsuler le MustChangePasswordFilter")
        void shouldWrapMustChangePasswordFilter() {
            assertThat(mustChangePasswordFilterRegistration.getFilter())
                    .isInstanceOf(MustChangePasswordFilter.class);
        }
    }

    // -------------------------------------------------------------------------
    // WebMvcConfigurer — View Controllers & Resource Handlers
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("WebMvcConfigurer")
    class WebMvcConfigurerTests {

        @Test
        @DisplayName("addViewControllers() ne doit pas lever d'exception")
        void addViewControllersShouldNotThrow() {
            ViewControllerRegistry registry = mock(ViewControllerRegistry.class,
                                                   org.mockito.Mockito.RETURNS_DEEP_STUBS);
            org.junit.jupiter.api.Assertions.assertDoesNotThrow(
                    () -> appConfig.addViewControllers(registry)
            );
        }

        @Test
        @DisplayName("addResourceHandlers() ne doit pas lever d'exception")
        void addResourceHandlersShouldNotThrow() {
            ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class,
                                                    org.mockito.Mockito.RETURNS_DEEP_STUBS);
            org.junit.jupiter.api.Assertions.assertDoesNotThrow(
                    () -> appConfig.addResourceHandlers(registry)
            );
        }
    }
}
