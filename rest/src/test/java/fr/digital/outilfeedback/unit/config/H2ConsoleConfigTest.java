package fr.bpce.digital.outilfeedback.unit.config;

import fr.bpce.digital.outilfeedback.config.H2ConsoleConfig;

import org.h2.server.web.JakartaWebServlet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.ServletRegistrationBean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour {@link H2ConsoleConfig}.
 */
@DisplayName("H2ConsoleConfig")
class H2ConsoleConfigTest {

    private H2ConsoleConfig h2ConsoleConfig;

    @BeforeEach
    void setUp() {
        h2ConsoleConfig = new H2ConsoleConfig();
    }

    @Nested
    @DisplayName("h2ConsoleServlet()")
    class H2ConsoleServlet {

        @Test
        @DisplayName("doit retourner un ServletRegistrationBean non null")
        void doitRetournerServletRegistrationBeanNonNull() {
            ServletRegistrationBean<JakartaWebServlet> registration = h2ConsoleConfig.h2ConsoleServlet();

            assertThat(registration).isNotNull();
        }

        @Test
        @DisplayName("doit mapper sur le chemin /h2-console/*")
        void doitMapperSurCheminH2Console() {
            ServletRegistrationBean<JakartaWebServlet> registration = h2ConsoleConfig.h2ConsoleServlet();

            assertThat(registration.getUrlMappings()).contains("/h2-console/*");
        }

        @Test
        @DisplayName("doit utiliser un servlet JakartaWebServlet")
        void doitUtiliserJakartaWebServlet() {
            ServletRegistrationBean<JakartaWebServlet> registration = h2ConsoleConfig.h2ConsoleServlet();

            assertThat(registration.getServlet()).isInstanceOf(JakartaWebServlet.class);
        }

        @Test
        @DisplayName("doit désactiver l'accès externe (webAllowOthers = false)")
        void doitDesactiverAccesExterne() {
            ServletRegistrationBean<JakartaWebServlet> registration = h2ConsoleConfig.h2ConsoleServlet();

            assertThat(registration.getInitParameters())
                    .containsEntry("webAllowOthers", "false");
        }
    }
}
