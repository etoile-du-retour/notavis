package fr.bpce.digital.outilfeedback.config;

import fr.bpce.digital.outilfeedback.config.security.CustomAuthenticationSuccessHandler;
import fr.bpce.digital.outilfeedback.config.security.MustChangePasswordFilter;
import fr.bpce.digital.outilfeedback.dto.FeedbackDTO;
import fr.bpce.digital.outilfeedback.logger.LoggerWrapper;
import fr.bpce.digital.outilfeedback.model.Feedback;
import fr.bpce.digital.outilfeedback.service.CustomUserDetailsService;

import fr.bpce.digital.outilfeedback.exception.SecurityConfigException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfiguration;

import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.List;
import java.util.logging.Logger;

import org.modelmapper.ModelMapper;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Classe de configuration centrale de l'application Spring.
 *
 * <p>Regroupe l'ensemble des beans et réglages nécessaires au fonctionnement de l'application :</p>
 * <ul>
 *   <li><strong>Sécurité</strong> — chaîne de filtres Spring Security, CORS, CSRF, HSTS,
 *       contrôles d'accès par rôle (RBAC) et filtre {@link MustChangePasswordFilter}</li>
 *   <li><strong>Web MVC</strong> — résolution des vues, ressources statiques, view controllers</li>
 *   <li><strong>Templates</strong> — moteur Thymeleaf ({@link SpringTemplateEngine},
 *       {@link ClassLoaderTemplateResolver}, {@link ThymeleafViewResolver})</li>
 *   <li><strong>Sérialisation JSON</strong> — {@link ObjectMapper} Jackson configuré</li>
 *   <li><strong>Mapping objet</strong> — {@link ModelMapper} avec règles anti-Mass Assignment</li>
 *   <li><strong>Infrastructure</strong> — {@link Logger}, {@link PasswordEncoder} BCrypt</li>
 * </ul>
 *
 * @see WebMvcConfigurer
 * @see SecurityFilterChain
 * @since 1.0
 */
@EnableWebSecurity
@EnableWebMvc
@Configuration
public class AppConfig implements WebMvcConfigurer {

    /**
     * Liste restrictive des origines autorisées pour les requêtes CORS.
     * Inclut les environnements de développement local et l'environnement de test.
     */
    private static final String[] ALLOWED_ORIGINS = {
            "http://localhost:5000",
            "http://localhost:4100",
            "http://localhost:4200",
            "http://localhost:8080",
            "http://localhost:8081",
            "https://f3c.dev.mycloud.intrabpce.fr",
            "https://f3c.dev.intranet.caisse-epargne.fr",
            "https://f3c.dev.intranet.banquepopulaire.fr"
    };

    /**
     * Méthodes HTTP acceptées dans les requêtes CORS ({@code GET}, {@code POST},
     * {@code PUT}, {@code OPTIONS}), limitées pour réduire la surface d'attaque.
     */
    private static final String[] ALLOWED_METHODS = {"GET", "POST", "PUT", "OPTIONS"};

    /**
     * En-têtes HTTP autorisés dans les requêtes CORS, limités à
     * {@code Content-Type} et {@code Authorization}.
     */
    private static final String[] ALLOWED_HEADERS = {HttpHeaders.CONTENT_TYPE, HttpHeaders.AUTHORIZATION};

    /** Libellé du rôle administrateur, sans le préfixe {@code ROLE_}. */
    static final String ADMIN_ROLE = "ADMIN";

    /** URL absolue de la page de connexion par formulaire. */
    static final String LOGIN_URL = "/feedback-dev/login";
    private static final String CHANGE_CODE_FIRST_LOGIN_URL = "/feedback-dev/change-code-first-login";

    /**
     * Crée et configure l'{@link ObjectMapper} Jackson utilisé pour la sérialisation JSON.
     *
     * <p>Options activées :</p>
     * <ul>
     *   <li>{@link SerializationFeature#INDENT_OUTPUT} — indentation du JSON pour la lisibilité</li>
     *   <li>{@link DeserializationFeature#FAIL_ON_UNKNOWN_PROPERTIES} à {@code false} — ignore
     *       les propriétés inconnues pour assurer la compatibilité lors de l'évolution des APIs</li>
     * </ul>
     *
     * @return un {@link ObjectMapper} configuré
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return objectMapper;
    }

    /**
     * Crée et configure le {@link ModelMapper} utilisé pour la conversion entre DTOs et entités.
     *
     * <p>Règle de sécurité appliquée : le champ {@code idFeedback} est ignoré lors du mapping
     * {@link FeedbackDTO} → {@link Feedback} afin de prévenir les attaques de type Mass Assignment
     * (modification non autorisée de l'identifiant de l'entité).</p>
     *
     * @return un {@link ModelMapper} configuré avec les règles de mapping sécurisées
     * @see Feedback
     * @see FeedbackDTO
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.typeMap(FeedbackDTO.class, Feedback.class).addMappings(map ->
                                                                                   map.skip((Feedback dest, Integer id) -> dest.setIdFeedback(id))
        );
        return modelMapper;
    }

    /**
     * Crée le {@link Logger} Java standard utilisé par {@link LoggerWrapper}.
     *
     * <p>Le nom du logger est celui de la classe {@link LoggerWrapper} pour assurer
     * une traçabilité cohérente dans les fichiers de log.</p>
     *
     * @return un {@link Logger} identifié par le nom de {@link LoggerWrapper}
     */
    @Bean
    public Logger logger() {
        return Logger.getLogger(LoggerWrapper.class.getName());
    }

    /**
     * Crée le {@link PasswordEncoder} basé sur l'algorithme BCrypt.
     *
     * <p>BCrypt génère un salt unique par code et applique un facteur de coût adaptatif
     * qui ralentit intentionnellement le hachage, offrant une résistance aux attaques
     * par force brute même face à l'évolution de la puissance de calcul.</p>
     *
     * @return un {@link BCryptPasswordEncoder} pour le hachage sécurisé des codes
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Crée et configure le {@link DaoAuthenticationProvider} utilisé par Spring Security
     * pour l'authentification (form login et HTTP Basic).
     *
     * <p>Associe explicitement le {@link CustomUserDetailsService} et le {@link BCryptPasswordEncoder}
     * afin que Spring Security puisse vérifier correctement les codes hachés stockés en base.</p>
     *
     * @param customUserDetailsService le service de chargement des détails utilisateur
     * @return un {@link DaoAuthenticationProvider} configuré avec BCrypt
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(CustomUserDetailsService customUserDetailsService) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * Crée la source de configuration CORS appliquée au pattern {@code /feedback-dev/**}.
     *
     * <p>Politique appliquée :</p>
     * <ul>
     *   <li>Origines autorisées : {@link #ALLOWED_ORIGINS}</li>
     *   <li>Méthodes autorisées : {@link #ALLOWED_METHODS}</li>
     *   <li>En-têtes autorisés : {@link #ALLOWED_HEADERS}</li>
     *   <li>Credentials activés ({@code allowCredentials = true}) pour le support des sessions</li>
     * </ul>
     *
     * @return un {@link CorsConfigurationSource} configuré avec une politique restrictive
     * @see CorsConfiguration
     * @see UrlBasedCorsConfigurationSource
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(ALLOWED_ORIGINS));
        configuration.setAllowedMethods(List.of(ALLOWED_METHODS));
        configuration.setAllowedHeaders(List.of(ALLOWED_HEADERS));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/feedback-dev/**", configuration);
        return source;
    }

    /**
     * Construit et retourne la chaîne de filtres de sécurité Spring Security.
     *
     * <p>Configuration appliquée :</p>
     * <ul>
     *   <li><strong>CORS</strong> — délègue à {@link #corsConfigurationSource()}</li>
     *   <li><strong>CSRF</strong> — token stocké dans un cookie {@code XSRF-TOKEN} sans flag
     *       {@code HttpOnly} (via {@link CookieCsrfTokenRepository#setCookieCustomizer}) afin que
     *       le frontend Angular puisse le lire et l'inclure dans le header {@code X-XSRF-TOKEN}</li>
     *   <li><strong>Headers</strong> — HSTS (1 an, sous-domaines inclus) et
     *       {@code X-Frame-Options: DENY}</li>
     *   <li><strong>Contrôles d'accès</strong> :
     *     <ul>
     *       <li>Public : ressources statiques, {@code POST /feedback-dev/addFeedback},
     *           page de login, endpoints stepup</li>
     *       <li>Authentifié : dashboard, endpoints de changement de code,
     *           {@code PUT /feedback-dev/utilisateurs/{id}/code}</li>
     *       <li>{@code ROLE_ADMIN} : {@code PUT /feedback-dev/utilisateurs/{id}/force-code-change},
     *           {@code /feedback-dev/admin/**}</li>
     *       <li>{@code ROLE_ADMIN} ou {@code ROLE_USER} : listes feedbacks et utilisateurs</li>
     *     </ul>
     *   </li>
     *   <li><strong>Formulaire de login</strong> — page {@value #LOGIN_URL} avec
     *       {@link CustomAuthenticationSuccessHandler} et redirection d'erreur</li>
     *   <li><strong>Logout</strong> — invalidation de session et suppression du cookie
     *       {@code JSESSIONID}</li>
     *   <li><strong>Filtre personnalisé</strong> — {@link MustChangePasswordFilter} inséré
     *       après {@link UsernamePasswordAuthenticationFilter}</li>
     * </ul>
     *
     * @param http                               l'objet {@link HttpSecurity} à configurer
     * @param customUserDetailsService           le service de chargement des détails utilisateur
     * @param customAuthenticationSuccessHandler le gestionnaire de succès d'authentification
     * @param mustChangePasswordFilter           le filtre de politique de changement de code
     * @param authenticationProvider             le provider d'authentification configuré avec BCrypt
     * @return le {@link SecurityFilterChain} construit
     * @throws SecurityConfigException si la construction de la chaîne de filtres échoue
     * @see CustomUserDetailsService
     * @see CustomAuthenticationSuccessHandler
     * @see MustChangePasswordFilter
     */
    @Bean
    @Profile("!test")
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CustomUserDetailsService customUserDetailsService,
            CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler,
            MustChangePasswordFilter mustChangePasswordFilter,
            DaoAuthenticationProvider authenticationProvider) throws SecurityConfigException {

        try {
            http
                    .cors(cors -> cors.configurationSource(corsConfigurationSource()));
            // Politique CSRF centralisée — voir CsrfSecurityConfig et ADR-CSRF-001
            CsrfSecurityConfig.apply(http);
            http
                    .headers(headers -> headers
                            .httpStrictTransportSecurity(hsts -> hsts
                                    .includeSubDomains(true)
                                    .maxAgeInSeconds(31536000))
                            .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)
                    )
                    .authorizeHttpRequests(requests -> requests
                            // Ressources publiques
                            .requestMatchers("/feedback-dev/resources/**", LOGIN_URL, "/feedback-dev/addFeedback")
                            .permitAll()

                            // Endpoints stepup - publics pour les tests/mocks
                            .requestMatchers(HttpMethod.POST, "/feedback-dev/stepup/**",
                                             "/feedback-dev/stepup/bapi/f3cDemo/v1/stepup", "/feedback-dev/stepup/mock")
                            .permitAll()

                            // Endpoints de changement de code - accessibles aux utilisateurs authentifiés
                            .requestMatchers("/feedback-dev/utilisateurs/current/must-change-code").authenticated()
                            .requestMatchers(HttpMethod.GET, "/feedback-dev/utilisateurs/change-code-first-login")
                            .authenticated()
                            .requestMatchers(HttpMethod.POST, "/feedback-dev/utilisateurs/change-code-first-login")
                            .authenticated()
                            .requestMatchers("/feedback-dev/dashboard").authenticated()
                            .requestMatchers(HttpMethod.POST, "/feedback-dev/utilisateurs/change-code").authenticated()

                            // Endpoints de gestion de code par userId - nécessitent authentification
                            .requestMatchers(HttpMethod.PUT, "/feedback-dev/utilisateurs/*/code").authenticated()

                            // Endpoint admin pour forcer le changement de code
                            .requestMatchers(HttpMethod.PUT, "/feedback-dev/utilisateurs/*/force-code-change")
                            .hasRole(ADMIN_ROLE)

                            // Accès à la liste des utilisateurs - ADMIN voient tout, USER voient seulement leur compte
                            .requestMatchers(HttpMethod.GET, "/feedback-dev/all",
                                             "/feedback-dev/utilisateurs/all").hasAnyRole(ADMIN_ROLE, "USER")

                            // Endpoints admin
                            .requestMatchers("/feedback-dev/admin/**").hasRole(ADMIN_ROLE)

                            // Tout le reste nécessite authentification
                            .anyRequest().authenticated()
                    )
                    .formLogin(form -> form
                            .loginPage(LOGIN_URL).permitAll()
                            .successHandler(customAuthenticationSuccessHandler)
                            .failureUrl(LOGIN_URL + "?error=true")
                    )
                    .userDetailsService(customUserDetailsService)
                    .authenticationProvider(authenticationProvider);

            http.logout(logout -> logout
                            .logoutUrl("/feedback-dev/logout")
                            .logoutSuccessUrl(LOGIN_URL + "?logout=true")
                            .invalidateHttpSession(true)
                            .deleteCookies("JSESSIONID")
                    );

            // Ajout du filtre de vérification du changement de code obligatoire
            http.addFilterAfter(mustChangePasswordFilter, UsernamePasswordAuthenticationFilter.class);

            return http.build();
        } catch (SecurityConfigException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityConfigException("Échec de la construction de la chaîne de filtres Spring Security", e);
        }
    }

    /**
     * Désactive l'auto-enregistrement de {@link MustChangePasswordFilter} par Spring Boot.
     *
     * <p>{@link MustChangePasswordFilter} est un {@code @Component} : Spring Boot l'enregistrerait
     * automatiquement dans la chaîne de filtres Servlet EN PLUS de l'enregistrement explicite via
     * {@code http.addFilterAfter()} dans {@link #securityFilterChain}. Ce double enregistrement
     * provoquerait l'exécution du filtre deux fois par requête.
     * Ce bean désactive l'auto-enregistrement pour que Spring Security reste le seul responsable
     * de l'insertion du filtre dans la chaîne.</p>
     *
     * @param mustChangePasswordFilter le filtre à ne pas auto-enregistrer
     * @return un {@link FilterRegistrationBean} désactivé
     */
    @Bean
    public FilterRegistrationBean<MustChangePasswordFilter> mustChangePasswordFilterRegistration(
            MustChangePasswordFilter mustChangePasswordFilter) {
        FilterRegistrationBean<MustChangePasswordFilter> registration = new FilterRegistrationBean<>(mustChangePasswordFilter);
        registration.setEnabled(false);
        return registration;
    }

    /**
     * Crée le résolveur de templates Thymeleaf.
     *
     * <p>Configuration appliquée :</p>
     * <ul>
     *   <li>Préfixe : {@code /templates/}</li>
     *   <li>Suffixe : {@code .html}</li>
     *   <li>Mode : {@code HTML}</li>
     *   <li>Encodage : {@code UTF-8}</li>
     *   <li>Cache : désactivé (rechargement à chaud en développement)</li>
     * </ul>
     *
     * @return un {@link ClassLoaderTemplateResolver} configuré
     */
    @Bean
    public ClassLoaderTemplateResolver templateResolver() {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("/templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCharacterEncoding("UTF-8");
        templateResolver.setCacheable(false);
        return templateResolver;
    }

    /**
     * Crée le moteur de templates Thymeleaf intégré à Spring.
     *
     * <p>Utilise le {@link ClassLoaderTemplateResolver} produit par {@link #templateResolver()}
     * pour localiser et compiler les templates HTML.</p>
     *
     * @return un {@link SpringTemplateEngine} configuré
     * @see #templateResolver()
     */
    @Bean
    public SpringTemplateEngine templateEngine() {
        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(templateResolver());
        return templateEngine;
    }

    /**
     * Crée le résolveur de vues Thymeleaf pour Spring MVC.
     *
     * <p>Intègre Thymeleaf dans la chaîne de résolution de vues de Spring MVC.
     * Configuré avec la priorité {@code 1}, l'encodage {@code UTF-8} et le
     * {@link SpringTemplateEngine} produit par {@link #templateEngine()}.</p>
     *
     * @return un {@link ThymeleafViewResolver} configuré
     * @see #templateEngine()
     */
    @Bean
    public ThymeleafViewResolver viewResolver() {
        ThymeleafViewResolver viewResolver = new ThymeleafViewResolver();
        viewResolver.setTemplateEngine(templateEngine());
        viewResolver.setOrder(1);
        viewResolver.setCharacterEncoding("UTF-8");
        return viewResolver;
    }

    /**
     * Enregistre les mappings directs URL → vue pour les pages sans logique métier.
     *
     * <p>Mappings configurés :</p>
     * <ul>
     *   <li>{@value #LOGIN_URL} → vue {@code login} ({@code login.html})</li>
     *   <li>{@value #CHANGE_CODE_FIRST_LOGIN_URL} → vue {@code change-code-first-login}
     *       ({@code change-code-first-login.html})</li>
     * </ul>
     *
     * @param registry le registre de view controllers Spring MVC
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController(LOGIN_URL).setViewName("login");
        registry.addViewController(CHANGE_CODE_FIRST_LOGIN_URL).setViewName("change-code-first-login");
    }

    /**
     * Configure la gestion des ressources statiques (CSS, JS, images).
     *
     * <p>Le pattern {@code /feedback-dev/resources/**} est mappé vers les emplacements
     * classpath suivants :</p>
     * <ul>
     *   <li>{@code classpath:/static/} — répertoire principal</li>
     *   <li>{@code classpath:/static/css/} — feuilles de style</li>
     *   <li>{@code classpath:/static/images/} — images et icônes</li>
     * </ul>
     *
     * @param registry le registre de gestion des ressources Spring MVC
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/feedback-dev/resources/**")
                .addResourceLocations("classpath:/static/", "classpath:/static/css/", "classpath:/static/images/");
    }

    /**
     * Retourne les origines autorisées pour les requêtes CORS.
     *
     * @return le tableau {@link #ALLOWED_ORIGINS}
     */
    public String[] getAllowedOrigins() {
        return ALLOWED_ORIGINS;
    }

    /**
     * Retourne les méthodes HTTP autorisées pour les requêtes CORS.
     *
     * @return le tableau {@link #ALLOWED_METHODS}
     */
    public String[] getAllowedMethods() {
        return ALLOWED_METHODS;
    }

    /**
     * Retourne les en-têtes HTTP autorisés pour les requêtes CORS.
     *
     * @return le tableau {@link #ALLOWED_HEADERS}
     */
    public String[] getAllowedHeaders() {
        return ALLOWED_HEADERS;
    }

    /**
     * Retourne l'URL de la page de connexion.
     *
     * @return la valeur de {@link #LOGIN_URL}
     */
    public String getLoginUrl() {
        return LOGIN_URL;
    }

    /**
     * Retourne l'URL de la page de changement de code lors de la première connexion.
     *
     * @return la valeur de {@link #CHANGE_CODE_FIRST_LOGIN_URL}
     */
    public String getChangeCodeFirstLoginUrl() {
        return CHANGE_CODE_FIRST_LOGIN_URL;
    }
}
