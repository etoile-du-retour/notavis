package fr.bpce.digital.outilfeedback.config;

import fr.bpce.digital.outilfeedback.config.security.CustomAuthenticationSuccessHandler;
import fr.bpce.digital.outilfeedback.config.security.MustChangePasswordFilter;
import fr.bpce.digital.outilfeedback.exception.SecurityConfigException;
import fr.bpce.digital.outilfeedback.service.CustomUserDetailsService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Surcharge de la configuration de sécurité Spring Security active uniquement sur le profil {@code test}.
 *
 * <p>Cette configuration remplace {@link AppConfig#securityFilterChain} en profil test afin d'adapter
 * Spring Security aux contraintes des tests d'intégration Karate :</p>
 * <ul>
 *   <li><strong>HTTP Basic</strong> — activé pour permettre à Karate d'authentifier les requêtes
 *       (le form login nécessite une interaction navigateur non disponible dans Karate).</li>
 *   <li><strong>CSRF désactivé</strong> — Karate est un client non-navigateur automatisé ; aucune
 *       attaque CSRF n'est possible dans ce contexte. La désactivation simplifie les tests sans
 *       compromettre la sécurité, ce profil n'étant jamais actif en production.</li>
 *   <li><strong>H2 Console</strong> — accessible sans authentification pour faciliter le débogage
 *       de la base de données H2 en mémoire.</li>
 * </ul>
 *
 * <p>L'annotation {@code @Order(1)} garantit que cette {@link SecurityFilterChain} est évaluée
 * avant celle définie dans {@link AppConfig} (ordre par défaut).</p>
 *
 * @see AppConfig
 * @see H2ConsoleConfig
 */
@Configuration
@Profile("test")
public class TestSecurityConfig {

    /**
     * Chaîne de filtres de sécurité adaptée au profil {@code test}.
     *
     * @param http                               l'objet {@link HttpSecurity} à configurer
     * @param customUserDetailsService           le service de chargement des détails utilisateur
     * @param customAuthenticationSuccessHandler le gestionnaire de succès d'authentification
     * @param mustChangePasswordFilter           le filtre de politique de changement de code
     * @param authenticationProvider             le provider d'authentification configuré avec BCrypt
     * @return le {@link SecurityFilterChain} construit pour le profil test
     * @throws SecurityConfigException en cas d'erreur lors de la construction de la chaîne de filtres
     */
    @Bean
    @Order(1)
    public SecurityFilterChain testSecurityFilterChain(
            HttpSecurity http,
            CustomUserDetailsService customUserDetailsService,
            CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler,
            MustChangePasswordFilter mustChangePasswordFilter,
            DaoAuthenticationProvider authenticationProvider) throws SecurityConfigException {
        try {
            http
                    // Politique CSRF profil test — voir CsrfSecurityConfig et ADR-CSRF-001
                    .csrf(CsrfSecurityConfig::disableForTestProfile)
                    .headers(headers -> headers
                            .httpStrictTransportSecurity(hsts -> hsts
                                    .includeSubDomains(true)
                                    .maxAgeInSeconds(31536000))
                            // SAMEORIGIN requis pour la console H2 qui utilise des iframes (profil test uniquement)
                            .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                    )
                    .authorizeHttpRequests(requests -> requests
                            // H2 Console accessible en profil test
                            .requestMatchers("/h2-console/**").permitAll()

                            // Ressources publiques
                            .requestMatchers("/feedback-dev/resources/**",
                                    AppConfig.LOGIN_URL, "/feedback-dev/addFeedback").permitAll()

                            // Endpoints stepup - publics pour les tests/mocks
                            .requestMatchers(HttpMethod.POST, "/feedback-dev/stepup/**",
                                             "/feedback-dev/stepup/bapi/f3cDemo/v1/stepup",
                                             "/feedback-dev/stepup/mock").permitAll()

                            // Endpoints de changement de code - accessibles aux utilisateurs authentifiés
                            .requestMatchers("/feedback-dev/utilisateurs/current/must-change-code").authenticated()
                            .requestMatchers(HttpMethod.GET,
                                    "/feedback-dev/utilisateurs/change-code-first-login").authenticated()
                            .requestMatchers(HttpMethod.POST,
                                    "/feedback-dev/utilisateurs/change-code-first-login").authenticated()
                            .requestMatchers("/feedback-dev/dashboard").authenticated()
                            .requestMatchers(HttpMethod.POST,
                                    "/feedback-dev/utilisateurs/change-code").authenticated()

                            // Endpoints de gestion de code par userId
                            .requestMatchers(HttpMethod.PUT, "/feedback-dev/utilisateurs/*/code").authenticated()

                            // Endpoint admin pour forcer le changement de code
                            .requestMatchers(HttpMethod.PUT,
                                    "/feedback-dev/utilisateurs/*/force-code-change").hasRole(AppConfig.ADMIN_ROLE)

                            // Listes feedbacks et utilisateurs
                            .requestMatchers(HttpMethod.GET, "/feedback-dev/all",
                                    "/feedback-dev/utilisateurs/all").hasAnyRole(AppConfig.ADMIN_ROLE, "USER")

                            // Endpoints admin
                            .requestMatchers("/feedback-dev/admin/**").hasRole(AppConfig.ADMIN_ROLE)

                            // Tout le reste nécessite authentification
                            .anyRequest().authenticated()
                    )
                    .formLogin(form -> form
                            .loginPage(AppConfig.LOGIN_URL).permitAll()
                            .successHandler(customAuthenticationSuccessHandler)
                            .failureUrl(AppConfig.LOGIN_URL + "?error=true")
                    )
                    // HTTP Basic activé pour Karate (form login nécessite une interaction navigateur)
                    .httpBasic(basic -> {})
                    .userDetailsService(customUserDetailsService)
                    .authenticationProvider(authenticationProvider);

            http.logout(logout -> logout
                    .logoutUrl("/feedback-dev/logout")
                    .logoutSuccessUrl(AppConfig.LOGIN_URL + "?logout=true")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID")
            );

            http.addFilterAfter(mustChangePasswordFilter, UsernamePasswordAuthenticationFilter.class);

            return http.build();
        } catch (Exception e) {
            throw new SecurityConfigException("Erreur lors de la configuration de la chaîne de filtres de sécurité (profil test)", e);
        }
    }
}
