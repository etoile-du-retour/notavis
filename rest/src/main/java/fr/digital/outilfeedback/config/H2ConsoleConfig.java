package fr.bpce.digital.outilfeedback.config;

import org.h2.server.web.JakartaWebServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Configuration du servlet de la console H2, active uniquement sur le profil {@code test}.
 *
 * <p>{@code @EnableWebMvc} dans {@link AppConfig} désactive l'auto-configuration Spring Boot
 * qui enregistre normalement ce servlet automatiquement quand {@code spring.h2.console.enabled=true}.
 * Cette classe le réenregistre manuellement sur le chemin {@code /h2-console/*}.</p>
 */
@Configuration
@Profile("test")
public class H2ConsoleConfig {

    /**
     * Enregistre le servlet de la console H2 sur le chemin {@code /h2-console/*}.
     *
     * <p>L'accès depuis d'autres hôtes est explicitement désactivé
     * ({@code webAllowOthers=false}) pour des raisons de sécurité.
     * Le servlet est chargé au démarrage ({@code loadOnStartup=1}).</p>
     *
     * @return un {@link ServletRegistrationBean} configuré pour la console H2
     */
    @Bean
    public ServletRegistrationBean<JakartaWebServlet> h2ConsoleServlet() {
        ServletRegistrationBean<JakartaWebServlet> registration =
                new ServletRegistrationBean<>(new JakartaWebServlet(), "/h2-console/*");
        registration.addInitParameter("webAllowOthers", "false");
        registration.setLoadOnStartup(1);
        return registration;
    }
}
