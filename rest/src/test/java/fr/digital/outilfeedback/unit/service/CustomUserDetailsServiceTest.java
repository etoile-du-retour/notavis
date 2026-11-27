package fr.bpce.digital.outilfeedback.unit.service;

import fr.bpce.digital.outilfeedback.dao.UtilisateurDao;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.service.CustomUserDetailsService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

/**
 * Classe de tests unitaires pour la classe CustomUserDetailsService.
 * <p>
 * Cette classe teste tous les aspects du service d'authentification personnalisé, incluant :
 * - Le chargement des détails utilisateur pour l'authentification Spring Security
 * - La gestion hybride des rôles (nouveau système + compatibilité legacy).
 * - La construction des autorités Spring Security à partir des rôles
 * - Les méthodes utilitaires de vérification des rôles et permissions
 * - La gestion des cas d'erreur et des utilisateurs inexistants
 * - Le support du changement obligatoire de mot de passe
 * </p>
 * <p>
 * Une attention particulière est portée aux aspects sécuritaires liés
 * à l'authentification et à la gestion des autorisations, ainsi qu'à la
 * compatibilité entre l'ancien et le nouveau système de rôles.
 * </p>
 * <p>
 * <strong>Note :</strong> Ces tests utilisent Mockito pour simuler le DAO
 * et se concentrent sur la logique métier du service sans dépendance à la base de données.
 * </p>
 *
 * @see CustomUserDetailsService
 * @see org.springframework.security.core.userdetails.UserDetailsService
 * @see Utilisateur
 * @see RoleName
 * @see UtilisateurDao
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
@TestMethodOrder(MethodOrderer.DisplayName.class)
@DisplayName("Tests unitaires pour CustomUserDetailsService")
class CustomUserDetailsServiceTest {

    /**
     * Instance de {@link CustomUserDetailsService} sous test, initialisée avant chaque
     * scénario avec le {@link UtilisateurDao} mocké injecté par constructeur.
     */
    private CustomUserDetailsService customUserDetailsService;

    /**
     * Mock de {@link UtilisateurDao} injecté dans {@link #customUserDetailsService}
     * pour isoler les tests de toute dépendance à la base de données.
     */
    @Mock
    private UtilisateurDao utilisateurDao;

    /**
     * Nom d'utilisateur utilisé comme valeur de référence dans la majorité des scénarios
     * de test pour identifier l'utilisateur soumis aux opérations du service.
     */
    private static final String TEST_USERNAME = "testuser";

    /**
     * Mot de passe encodé (format BCrypt) retourné par le mock {@link Utilisateur}
     * via {@code getCode()} dans tous les scénarios de test.
     */
    private static final String TEST_ENCODED_PASSWORD = "$2a$10$encodedPasswordHash";

    /**
     * Configuration initiale des mocks et du service à tester.
     * <p>
     * Cette méthode initialise les mocks Mockito et crée une instance
     * du service avec le DAO mocké injecté.
     * </p>
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        customUserDetailsService = new CustomUserDetailsService(utilisateurDao);
    }

    /**
     * Regroupe les tests liés au constructeur de {@link CustomUserDetailsService}
     * et à l'injection de dépendances, notamment la gestion d'un {@link UtilisateurDao}
     * valide ou {@code null}.
     */
    @Nested
    @DisplayName("Tests du constructeur")
    class ConstructorTests {

        /**
         * Teste que le constructeur accepte une dépendance DAO valide.
         * <p>
         * Vérifie que l'injection de dépendances fonctionne correctement
         * et que le service peut être instancié avec un DAO.
         * </p>
         */
        @Test
        @DisplayName("01 - Le constructeur devrait accepter une dépendance DAO valide")
        void testConstructor_ShouldAcceptValidDaoDependency() {
            // When - Création du service avec DAO
            CustomUserDetailsService service = new CustomUserDetailsService(utilisateurDao);

            // Then - Le service devrait être créé sans erreur
            assertThat(service).isNotNull();
        }

        /**
         * Teste que le constructeur accepte {@code null} sans lever d'exception.
         * <p>
         * Spring gère l'injection de dépendances et lèvera une exception à l'usage
         * si le DAO est {@code null}, pas à la construction.
         * </p>
         */
        @Test
        @DisplayName("02 - Le constructeur devrait accepter null (Spring gère l'injection)")
        void testConstructor_ShouldAcceptNullDependency() {
            // When & Then - Création avec null ne devrait pas lever d'exception à la construction
            // Note: Spring gérera l'injection et lèvera une exception à l'usage si nécessaire
            assertDoesNotThrow(() -> new CustomUserDetailsService(null));
        }
    }

    /**
     * Regroupe les tests de la méthode {@code loadUserByUsername(String)} de
     * {@link CustomUserDetailsService}, implémentation de
     * {@link org.springframework.security.core.userdetails.UserDetailsService}.
     * <p>
     * Couvre les scénarios : utilisateur valide avec différents rôles, sans rôle,
     * avec changement de mot de passe obligatoire, utilisateur inexistant et
     * nom d'utilisateur {@code null}.
     * </p>
     */
    @Nested
    @DisplayName("Tests de loadUserByUsername")
    class LoadUserByUsernameTests {

        /**
         * Teste le chargement d'un utilisateur valide avec rôle USER.
         * <p>
         * Vérifie que la méthode principale d'authentification fonctionne
         * correctement avec un utilisateur standard.
         * </p>
         */
        @Test
        @DisplayName("03 - Chargement d'un utilisateur valide avec rôle USER")
        void testLoadUserByUsername_ValidUserWithUserRole_ShouldReturnUserDetails() {
            // Given - Utilisateur avec rôle USER
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Chargement des détails utilisateur
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(TEST_USERNAME);

            // Then - Vérification des détails
            assertThat(userDetails).isNotNull();
            assertThat(userDetails.getUsername()).isEqualTo(TEST_USERNAME);
            assertThat(userDetails.getPassword()).isEqualTo(TEST_ENCODED_PASSWORD);
            assertThat(userDetails.isEnabled()).isTrue();

            // Vérification des autorités
            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertThat(authorities).hasSize(1);
            assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_USER");

            // Vérification de l'appel au DAO
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }

        /**
         * Teste le chargement d'un utilisateur avec rôle ADMIN.
         * <p>
         * Vérifie que les utilisateurs administrateurs sont correctement chargés
         * avec les bonnes autorités.
         * </p>
         */
        @Test
        @DisplayName("04 - Chargement d'un utilisateur avec rôle ADMIN")
        void testLoadUserByUsername_UserWithAdminRole_ShouldReturnCorrectAuthorities() {
            // Given - Utilisateur avec rôle ADMIN
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.ADMIN), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Chargement des détails utilisateur
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(TEST_USERNAME);

            // Then - Vérification des autorités admin
            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertThat(authorities).hasSize(1);
            assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_ADMIN");
        }

        /**
         * Teste le chargement d'un utilisateur avec plusieurs rôles.
         * <p>
         * Vérifie que la gestion multiple des rôles fonctionne correctement.
         * </p>
         */
        @Test
        @DisplayName("05 - Chargement d'un utilisateur avec plusieurs rôles")
        void testLoadUserByUsername_UserWithMultipleRoles_ShouldReturnAllAuthorities() {
            // Given - Utilisateur avec plusieurs rôles
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER, RoleName.ADMIN), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Chargement des détails utilisateur
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(TEST_USERNAME);

            // Then - Vérification de toutes les autorités
            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertThat(authorities).hasSize(2);
            assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                    .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
        }

        /**
         * Teste le chargement d'un utilisateur sans rôles définis.
         * <p>
         * Vérifie que le système attribue automatiquement ROLE_USER
         * si aucun rôle n'est défini.
         * </p>
         */
        @Test
        @DisplayName("06 - Chargement d'un utilisateur sans rôles devrait attribuer ROLE_USER par défaut")
        void testLoadUserByUsername_UserWithoutRoles_ShouldGetDefaultUserRole() {
            // Given - Utilisateur sans rôles
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Chargement des détails utilisateur
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(TEST_USERNAME);

            // Then - Vérification du rôle par défaut
            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertThat(authorities).hasSize(1);
            assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_USER");
        }

        /**
         * Teste le chargement d'un utilisateur devant changer son mot de passe.
         * <p>
         * Vérifie que l'autorité spéciale ROLE_MUST_CHANGE_PASSWORD
         * est correctement ajoutée.
         * </p>
         */
        @Test
        @DisplayName("07 - Chargement d'un utilisateur devant changer son mot de passe")
        void testLoadUserByUsername_UserMustChangePassword_ShouldAddSpecialAuthority() {
            // Given - Utilisateur devant changer son mot de passe
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), true);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Chargement des détails utilisateur
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(TEST_USERNAME);

            // Then - Vérification des autorités incluant le changement de mot de passe
            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertThat(authorities).hasSize(2);
            assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                    .containsExactlyInAnyOrder("ROLE_USER", "ROLE_MUST_CHANGE_PASSWORD");
        }

        /**
         * Teste le comportement avec un utilisateur inexistant.
         * <p>
         * Vérifie que l'exception UsernameNotFoundException est correctement levée
         * quand l'utilisateur n'est pas trouvé en base.
         * </p>
         */
        @Test
        @DisplayName("08 - Chargement d'un utilisateur inexistant devrait lever UsernameNotFoundException")
        void testLoadUserByUsername_UserNotFound_ShouldThrowUsernameNotFoundException() {
            // Given - Aucun utilisateur trouvé
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of());

            // When & Then - Exception attendue
            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(TEST_USERNAME))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessageContaining("Utilisateur non trouvé : " + TEST_USERNAME);

            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }

        /**
         * Teste le comportement avec un nom d'utilisateur null.
         * <p>
         * Vérifie que les paramètres invalides sont correctement gérés.
         * </p>
         */
        @Test
        @DisplayName("09 - Chargement avec nom d'utilisateur null devrait être transmis au DAO")
        void testLoadUserByUsername_NullUsername_ShouldPassToDao() {
            // Given - Username null
            when(utilisateurDao.findByUsernameWithRoles(null)).thenReturn(List.of());

            // When & Then - Exception attendue
            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(null))
                    .isInstanceOf(UsernameNotFoundException.class);

            verify(utilisateurDao).findByUsernameWithRoles(null);
        }
    }

    /**
     * Regroupe les tests de la méthode {@code userMustChangePassword(String)}
     * de {@link CustomUserDetailsService}.
     * <p>
     * Couvre les scénarios : flag {@code mustChangeCode} à {@code true}, à {@code false},
     * à {@code null} (retour {@code true} par sécurité) et utilisateur inexistant.
     * </p>
     */
    @Nested
    @DisplayName("Tests de userMustChangePassword")
    class UserMustChangePasswordTests {

        /**
         * Teste la vérification avec un utilisateur devant changer son mot de passe.
         * <p>
         * Vérifie que la méthode retourne true quand l'utilisateur
         * a le flag mustChangeCode à true.
         * </p>
         */
        @Test
        @DisplayName("10 - Utilisateur devant changer son mot de passe devrait retourner true")
        void testUserMustChangePassword_UserMustChange_ShouldReturnTrue() {
            // Given - Utilisateur devant changer son mot de passe
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), true);
            when(utilisateurDao.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(utilisateur));

            // When - Vérification du changement de mot de passe
            boolean result = customUserDetailsService.userMustChangePassword(TEST_USERNAME);

            // Then - Devrait retourner true
            assertThat(result).isTrue();
            verify(utilisateurDao).findByUsername(TEST_USERNAME);
        }

        /**
         * Teste la vérification avec un utilisateur ne devant pas changer son mot de passe.
         * <p>
         * Vérifie que la méthode retourne false quand l'utilisateur
         * a le flag mustChangeCode à false.
         * </p>
         */
        @Test
        @DisplayName("11 - Utilisateur ne devant pas changer son mot de passe devrait retourner false")
        void testUserMustChangePassword_UserDoesNotNeedToChange_ShouldReturnFalse() {
            // Given - Utilisateur ne devant pas changer son mot de passe
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), false);
            when(utilisateurDao.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(utilisateur));

            // When - Vérification du changement de mot de passe
            boolean result = customUserDetailsService.userMustChangePassword(TEST_USERNAME);

            // Then - Devrait retourner false
            assertThat(result).isFalse();
            verify(utilisateurDao).findByUsername(TEST_USERNAME);
        }

        /**
         * Teste la vérification avec un utilisateur ayant mustChangeCode null.
         * <p>
         * Vérifie que la méthode retourne true par défaut quand
         * le flag mustChangeCode est null (sécurité).
         * </p>
         */
        @Test
        @DisplayName("12 - Utilisateur avec mustChangeCode null devrait retourner true par sécurité")
        void testUserMustChangePassword_NullMustChangeCode_ShouldReturnTrueForSecurity() {
            // Given - Utilisateur avec mustChangeCode null
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), null);
            when(utilisateurDao.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(utilisateur));

            // When - Vérification du changement de mot de passe
            boolean result = customUserDetailsService.userMustChangePassword(TEST_USERNAME);

            // Then - Devrait retourner true par sécurité
            assertThat(result).isTrue();
        }

        /**
         * Teste la vérification avec un utilisateur inexistant.
         * <p>
         * Vérifie que la méthode retourne false quand l'utilisateur
         * n'existe pas.
         * </p>
         */
        @Test
        @DisplayName("13 - Utilisateur inexistant devrait retourner false")
        void testUserMustChangePassword_UserNotFound_ShouldReturnFalse() {
            // Given - Utilisateur inexistant
            when(utilisateurDao.findByUsername(TEST_USERNAME)).thenReturn(Optional.empty());

            // When - Vérification du changement de mot de passe
            boolean result = customUserDetailsService.userMustChangePassword(TEST_USERNAME);

            // Then - Devrait retourner false
            assertThat(result).isFalse();
            verify(utilisateurDao).findByUsername(TEST_USERNAME);
        }
    }

    /**
     * Regroupe les tests de la méthode {@code getUtilisateurByUsername(String)}
     * de {@link CustomUserDetailsService}.
     * <p>
     * Couvre les scénarios : utilisateur existant (retour de l'instance) et
     * utilisateur inexistant (retour {@code null}).
     * </p>
     */
    @Nested
    @DisplayName("Tests de getUtilisateurByUsername")
    class GetUtilisateurByUsernameTests {

        /**
         * Teste la récupération d'un utilisateur existant.
         * <p>
         * Vérifie que la méthode retourne correctement l'utilisateur
         * quand il existe en base.
         * </p>
         */
        @Test
        @DisplayName("14 - Récupération d'un utilisateur existant devrait retourner l'utilisateur")
        void testGetUtilisateurByUsername_ExistingUser_ShouldReturnUser() {
            // Given - Utilisateur existant
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), false);
            when(utilisateurDao.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(utilisateur));

            // When - Récupération de l'utilisateur
            Utilisateur result = customUserDetailsService.getUtilisateurByUsername(TEST_USERNAME);

            // Then - Devrait retourner l'utilisateur
            assertThat(result).isNotNull();
            assertThat(result.getUsername()).isEqualTo(TEST_USERNAME);
            assertThat(result).isSameAs(utilisateur);
            verify(utilisateurDao).findByUsername(TEST_USERNAME);
        }

        /**
         * Teste la récupération d'un utilisateur inexistant.
         * <p>
         * Vérifie que la méthode retourne null quand l'utilisateur
         * n'existe pas.
         * </p>
         */
        @Test
        @DisplayName("15 - Récupération d'un utilisateur inexistant devrait retourner null")
        void testGetUtilisateurByUsername_NonExistingUser_ShouldReturnNull() {
            // Given - Utilisateur inexistant
            when(utilisateurDao.findByUsername(TEST_USERNAME)).thenReturn(Optional.empty());

            // When - Récupération de l'utilisateur
            Utilisateur result = customUserDetailsService.getUtilisateurByUsername(TEST_USERNAME);

            // Then - Devrait retourner null
            assertThat(result).isNull();
            verify(utilisateurDao).findByUsername(TEST_USERNAME);
        }
    }

    /**
     * Regroupe les tests de la méthode {@code userHasRole(String, RoleName)}
     * de {@link CustomUserDetailsService}.
     * <p>
     * Couvre les scénarios : utilisateur possédant le rôle, ne le possédant pas,
     * utilisateur inexistant, et vérification paramétrée sur tous les {@link RoleName}.
     * </p>
     */
    @Nested
    @DisplayName("Tests de userHasRole")
    class UserHasRoleTests {

        /**
         * Teste la vérification de rôle avec un utilisateur ayant le rôle.
         * <p>
         * Vérifie que la méthode retourne true quand l'utilisateur
         * possède effectivement le rôle demandé.
         * </p>
         */
        @Test
        @DisplayName("16 - Utilisateur ayant le rôle devrait retourner true")
        void testUserHasRole_UserHasRole_ShouldReturnTrue() {
            // Given - Utilisateur avec rôle ADMIN
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.ADMIN, RoleName.USER), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Vérification du rôle ADMIN
            boolean result = customUserDetailsService.userHasRole(TEST_USERNAME, RoleName.ADMIN);

            // Then - Devrait retourner true
            assertThat(result).isTrue();
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }

        /**
         * Teste la vérification de rôle avec un utilisateur n'ayant pas le rôle.
         * <p>
         * Vérifie que la méthode retourne false quand l'utilisateur
         * ne possède pas le rôle demandé.
         * </p>
         */
        @Test
        @DisplayName("17 - Utilisateur n'ayant pas le rôle devrait retourner false")
        void testUserHasRole_UserDoesNotHaveRole_ShouldReturnFalse() {
            // Given - Utilisateur sans rôle ADMIN
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Vérification du rôle ADMIN
            boolean result = customUserDetailsService.userHasRole(TEST_USERNAME, RoleName.ADMIN);

            // Then - Devrait retourner false
            assertThat(result).isFalse();
        }

        /**
         * Teste la vérification de rôle avec un utilisateur inexistant.
         * <p>
         * Vérifie que la méthode retourne false quand l'utilisateur
         * n'existe pas.
         * </p>
         */
        @Test
        @DisplayName("18 - Utilisateur inexistant devrait retourner false")
        void testUserHasRole_UserNotFound_ShouldReturnFalse() {
            // Given - Utilisateur inexistant
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of());

            // When - Vérification d'un rôle
            boolean result = customUserDetailsService.userHasRole(TEST_USERNAME, RoleName.ADMIN);

            // Then - Devrait retourner false
            assertThat(result).isFalse();
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }

        /**
         * Teste la vérification avec tous les rôles disponibles.
         * <p>
         * Vérifie que la méthode fonctionne correctement avec
         * tous les types de rôles définis.
         * </p>
         */
        @ParameterizedTest
        @DisplayName("19 - Vérification de tous les types de rôles")
        @EnumSource(RoleName.class)
        void testUserHasRole_AllRoleTypes_ShouldWorkCorrectly(RoleName role) {
            // Given - Utilisateur avec tous les rôles
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.values()), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Vérification du rôle
            boolean result = customUserDetailsService.userHasRole(TEST_USERNAME, role);

            // Then - Devrait retourner true pour tous les rôles
            assertThat(result).isTrue();
        }
    }

    /**
     * Regroupe les tests de la méthode {@code getUserRoles(String)}
     * de {@link CustomUserDetailsService}.
     * <p>
     * Couvre les scénarios : utilisateur avec plusieurs rôles, sans rôle
     * et utilisateur inexistant (retour d'un ensemble vide dans les deux derniers cas).
     * </p>
     */
    @Nested
    @DisplayName("Tests de getUserRoles")
    class GetUserRolesTests {

        /**
         * Teste la récupération des rôles d'un utilisateur existant.
         * <p>
         * Vérifie que la méthode retourne correctement l'ensemble
         * des rôles de l'utilisateur.
         * </p>
         */
        @Test
        @DisplayName("20 - Récupération des rôles d'un utilisateur existant")
        void testGetUserRoles_ExistingUser_ShouldReturnUserRoles() {
            // Given - Utilisateur avec plusieurs rôles
            Set<RoleName> expectedRoles = Set.of(RoleName.USER, RoleName.ADMIN);
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, expectedRoles, false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Récupération des rôles
            Set<RoleName> result = customUserDetailsService.getUserRoles(TEST_USERNAME);

            // Then - Devrait retourner les rôles
            assertThat(result)
                    .isNotNull()
                    .isEqualTo(expectedRoles);
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }

        /**
         * Teste la récupération des rôles d'un utilisateur sans rôles.
         * <p>
         * Vérifie que la méthode retourne un ensemble vide quand
         * l'utilisateur n'a pas de rôles.
         * </p>
         */
        @Test
        @DisplayName("21 - Utilisateur sans rôles devrait retourner un ensemble vide")
        void testGetUserRoles_UserWithoutRoles_ShouldReturnEmptySet() {
            // Given - Utilisateur sans rôles
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Récupération des rôles
            Set<RoleName> result = customUserDetailsService.getUserRoles(TEST_USERNAME);

            // Then - Devrait retourner un ensemble vide
            assertThat(result)
                    .isNotNull()
                    .isEmpty();
        }

        /**
         * Teste la récupération des rôles d'un utilisateur inexistant.
         * <p>
         * Vérifie que la méthode retourne un ensemble vide quand
         * l'utilisateur n'existe pas.
         * </p>
         */
        @Test
        @DisplayName("22 - Utilisateur inexistant devrait retourner un ensemble vide")
        void testGetUserRoles_UserNotFound_ShouldReturnEmptySet() {
            // Given - Utilisateur inexistant
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of());

            // When - Récupération des rôles
            Set<RoleName> result = customUserDetailsService.getUserRoles(TEST_USERNAME);

            // Then - Devrait retourner un ensemble vide
            assertThat(result)
                    .isNotNull()
                    .isEmpty();
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }
    }
    /**
     * Regroupe les tests de la méthode {@code isUserAdmin(String)}
     * de {@link CustomUserDetailsService}.
     * <p>
     * Couvre les scénarios : utilisateur possédant {@link RoleName#ADMIN},
     * ne le possédant pas et utilisateur inexistant.
     * La détermination du statut admin repose exclusivement sur
     * {@code Utilisateur#hasRole(RoleName.ADMIN)} (la méthode {@code isAdmin()} est dépréciée).
     * </p>
     */
    @Nested
    @DisplayName("Tests de isUserAdmin")
    class IsUserAdminTests {

        /**
         * Teste que {@code isUserAdmin()} retourne {@code true} lorsque
         * {@code Utilisateur#hasRole(RoleName.ADMIN)} retourne {@code true}.
         * <p>
         * Vérifie également que {@code hasRole(RoleName.ADMIN)} est bien appelé
         * sur l'entité {@link Utilisateur} et que le DAO est interrogé une fois.
         * </p>
         */
        @Test
        @DisplayName("23 - Utilisateur administrateur devrait retourner true")
        void testIsUserAdmin_UserWithAdminRole_ShouldReturnTrue() {
            // Given
            Utilisateur utilisateur = mock(Utilisateur.class);
            when(utilisateur.hasRole(RoleName.ADMIN)).thenReturn(true);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When
            boolean result = customUserDetailsService.isUserAdmin(TEST_USERNAME);

            // Then
            assertThat(result).isTrue();
            verify(utilisateur).hasRole(RoleName.ADMIN);
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }

        /**
         * Teste que {@code isUserAdmin()} retourne {@code false} lorsque
         * {@code Utilisateur#hasRole(RoleName.ADMIN)} retourne {@code false}.
         * <p>
         * Vérifie également que {@code hasRole(RoleName.ADMIN)} est bien appelé
         * sur l'entité {@link Utilisateur} et que le DAO est interrogé une fois.
         * </p>
         */
        @Test
        @DisplayName("24 - Utilisateur sans rôle ADMIN devrait retourner false")
        void testIsUserAdmin_UserWithoutAdminRole_ShouldReturnFalse() {
            // Given
            Utilisateur utilisateur = mock(Utilisateur.class);
            when(utilisateur.hasRole(RoleName.ADMIN)).thenReturn(false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When
            boolean result = customUserDetailsService.isUserAdmin(TEST_USERNAME);

            // Then
            assertThat(result).isFalse();
            verify(utilisateur).hasRole(RoleName.ADMIN);
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }

        /**
         * Teste que {@code isUserAdmin()} retourne {@code false} lorsque
         * l'utilisateur n'est pas trouvé dans la base de données.
         * <p>
         * Vérifie que l'absence de l'utilisateur est gérée sans exception
         * et que le DAO est interrogé une fois.
         * </p>
         */
        @Test
        @DisplayName("25 - Utilisateur inexistant devrait retourner false")
        void testIsUserAdmin_UserNotFound_ShouldReturnFalse() {
            // Given - L'utilisateur n'est pas trouvé
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of());

            // When - Vérification admin
            boolean result = customUserDetailsService.isUserAdmin(TEST_USERNAME);

            // Then - Devrait retourner false
            assertThat(result).isFalse();
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }
    }

    /**
     * Regroupe les tests de la méthode {@code getUserAuthorities(String)}
     * de {@link CustomUserDetailsService}.
     * <p>
     * Couvre les scénarios : utilisateur standard ({@code ROLE_USER}), admin
     * ({@code ROLE_ADMIN}), multi-rôles, changement de mot de passe obligatoire
     * ({@code ROLE_MUST_CHANGE_PASSWORD}), sans rôle (attribution de {@code ROLE_USER}
     * par défaut) et utilisateur inexistant (ensemble vide).
     * </p>
     */
    @Nested
    @DisplayName("Tests de getUserAuthorities")
    class GetUserAuthoritiesTests {

        /**
         * Teste la récupération des autorités d'un utilisateur standard.
         * <p>
         * Vérifie que les autorités sont correctement construites
         * à partir des rôles de l'utilisateur.
         * </p>
         */
        @Test
        @DisplayName("26 - Récupération des autorités d'un utilisateur standard")
        void testGetUserAuthorities_StandardUser_ShouldReturnCorrectAuthorities() {
            // Given - Utilisateur avec rôle USER
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Récupération des autorités
            Set<String> authorities = customUserDetailsService.getUserAuthorities(TEST_USERNAME);

            // Then - Vérification des autorités
            assertThat(authorities)
                    .isNotNull()
                    .hasSize(1)
                    .containsExactly("ROLE_USER");
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }

        /**
         * Teste la récupération des autorités d'un utilisateur admin.
         * <p>
         * Vérifie que les autorités d'administration sont correctement
         * générées.
         * </p>
         */
        @Test
        @DisplayName("27 - Récupération des autorités d'un utilisateur admin")
        void testGetUserAuthorities_AdminUser_ShouldReturnAdminAuthorities() {
            // Given - Utilisateur avec rôle ADMIN
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.ADMIN), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Récupération des autorités
            Set<String> authorities = customUserDetailsService.getUserAuthorities(TEST_USERNAME);

            // Then - Vérification des autorités admin
            assertThat(authorities)
                    .hasSize(1)
                    .containsExactly("ROLE_ADMIN");
        }

        /**
         * Teste la récupération des autorités d'un utilisateur avec plusieurs rôles.
         * <p>
         * Vérifie que toutes les autorités sont correctement générées
         * quand l'utilisateur a plusieurs rôles.
         * </p>
         */
        @Test
        @DisplayName("28 - Utilisateur avec plusieurs rôles devrait retourner toutes les autorités")
        void testGetUserAuthorities_MultipleRoles_ShouldReturnAllAuthorities() {
            // Given - Utilisateur avec plusieurs rôles
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER, RoleName.ADMIN), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Récupération des autorités
            Set<String> authorities = customUserDetailsService.getUserAuthorities(TEST_USERNAME);

            // Then - Vérification de toutes les autorités
            assertThat(authorities)
                    .hasSize(2)
                    .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
        }

        /**
         * Teste la récupération des autorités avec changement de mot de passe requis.
         * <p>
         * Vérifie que l'autorité spéciale de changement de mot de passe
         * est incluse dans les autorités.
         * </p>
         */
        @Test
        @DisplayName("29 - Utilisateur devant changer son mot de passe devrait avoir l'autorité spéciale")
        void testGetUserAuthorities_MustChangePassword_ShouldIncludeSpecialAuthority() {
            // Given - Utilisateur devant changer son mot de passe
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER), true);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Récupération des autorités
            Set<String> authorities = customUserDetailsService.getUserAuthorities(TEST_USERNAME);

            // Then - Vérification de l'autorité spéciale
            assertThat(authorities)
                    .hasSize(2)
                    .containsExactlyInAnyOrder("ROLE_USER", "ROLE_MUST_CHANGE_PASSWORD");
        }

        /**
         * Teste la récupération des autorités d'un utilisateur sans rôles.
         * <p>
         * Vérifie que ROLE_USER est attribué par défaut même si
         * l'utilisateur n'a pas de rôles définis.
         * </p>
         */
        @Test
        @DisplayName("30 - Utilisateur sans rôles devrait recevoir ROLE_USER par défaut")
        void testGetUserAuthorities_NoRoles_ShouldGetDefaultRole() {
            // Given - Utilisateur sans rôles
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Récupération des autorités
            Set<String> authorities = customUserDetailsService.getUserAuthorities(TEST_USERNAME);

            // Then - Vérification du rôle par défaut
            assertThat(authorities)
                    .hasSize(1)
                    .containsExactly("ROLE_USER");
        }

        /**
         * Teste la récupération des autorités d'un utilisateur inexistant.
         * <p>
         * Vérifie que la méthode retourne un ensemble vide quand
         * l'utilisateur n'existe pas.
         * </p>
         */
        @Test
        @DisplayName("31 - Utilisateur inexistant devrait retourner un ensemble vide")
        void testGetUserAuthorities_UserNotFound_ShouldReturnEmptySet() {
            // Given - Utilisateur inexistant
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of());

            // When - Récupération des autorités
            Set<String> authorities = customUserDetailsService.getUserAuthorities(TEST_USERNAME);

            // Then - Devrait retourner un ensemble vide
            assertThat(authorities)
                    .isNotNull()
                    .isEmpty();
            verify(utilisateurDao).findByUsernameWithRoles(TEST_USERNAME);
        }
    }

    /**
     * Regroupe les tests de gestion des erreurs et des cas limites
     * de {@link CustomUserDetailsService}.
     * <p>
     * Couvre les scénarios : noms d'utilisateur invalides (vide, espaces seuls)
     * traités gracieusement par toutes les méthodes, et propagation des exceptions
     * levées par le {@link UtilisateurDao}.
     * </p>
     */
    @Nested
    @DisplayName("Tests de gestion des erreurs")
    class ErrorHandlingTests {

        /**
         * Teste le comportement avec des paramètres de noms d'utilisateur invalides.
         * <p>
         * Vérifie que les méthodes gèrent correctement les paramètres
         * null et vides.
         * </p>
         */
        @ParameterizedTest
        @DisplayName("32 - Gestion des noms d'utilisateur invalides")
        @ValueSource(strings = {"", "   "})
        void testMethods_InvalidUsernames_ShouldBeHandledGracefully(String invalidUsername) {
            // Given - Username invalide
            when(utilisateurDao.findByUsername(invalidUsername)).thenReturn(Optional.empty());
            when(utilisateurDao.findByUsernameWithRoles(invalidUsername)).thenReturn(List.of());

            // When & Then - Les méthodes devraient gérer gracieusement les cas invalides
            assertThat(customUserDetailsService.userMustChangePassword(invalidUsername)).isFalse();
            assertThat(customUserDetailsService.getUtilisateurByUsername(invalidUsername)).isNull();
            assertThat(customUserDetailsService.userHasRole(invalidUsername, RoleName.USER)).isFalse();
            assertThat(customUserDetailsService.getUserRoles(invalidUsername)).isEmpty();
            assertThat(customUserDetailsService.isUserAdmin(invalidUsername)).isFalse();
            assertThat(customUserDetailsService.getUserAuthorities(invalidUsername)).isEmpty();

            // loadUserByUsername devrait lever une exception
            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(invalidUsername))
                    .isInstanceOf(UsernameNotFoundException.class);
        }

        /**
         * Teste le comportement avec une exception du DAO.
         * <p>
         * Vérifie que les exceptions du DAO sont correctement propagées
         * ou gérées selon les cas.
         * </p>
         */
        @Test
        @DisplayName("33 - Exception du DAO devrait être propagée")
        void testLoadUserByUsername_DaoException_ShouldPropagateException() {
            // Given - Exception du DAO
            RuntimeException daoException = new RuntimeException("Erreur base de données");
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenThrow(daoException);

            // When & Then - L'exception devrait être propagée
            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(TEST_USERNAME))
                    .isSameAs(daoException);
        }
    }

    /**
     * Regroupe les tests d'intégration et de cohérence entre les méthodes
     * de {@link CustomUserDetailsService}.
     * <p>
     * Couvre la cohérence des autorités entre {@code loadUserByUsername} et
     * {@code getUserAuthorities}, la cohérence entre {@code userHasRole} et
     * {@code getUserRoles}, et un scénario complet d'authentification de bout en bout.
     * </p>
     */
    @Nested
    @DisplayName("Tests d'intégration")
    class IntegrationTests {

        /**
         * Teste la cohérence entre loadUserByUsername et getUserAuthorities.
         * <p>
         * Vérifie que les autorités retournées par ces deux méthodes
         * sont identiques pour le même utilisateur.
         * </p>
         */
        @Test
        @DisplayName("34 - Cohérence entre loadUserByUsername et getUserAuthorities")
        void testConsistency_LoadUserAndGetAuthorities_ShouldReturnSameAuthorities() {
            // Given - Utilisateur avec rôles multiples et changement de mot de passe
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.USER, RoleName.ADMIN), true);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));
            when(utilisateurDao.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(utilisateur));

            // When - Récupération via les deux méthodes
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(TEST_USERNAME);
            Set<String> authoritiesFromMethod = customUserDetailsService.getUserAuthorities(TEST_USERNAME);

            // Then - Les autorités devraient être identiques
            Collection<? extends GrantedAuthority> authoritiesFromUserDetails = userDetails.getAuthorities();
            Set<String> authoritiesFromUserDetailsAsStrings = authoritiesFromUserDetails.stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(java.util.stream.Collectors.toSet());

            assertThat(authoritiesFromUserDetailsAsStrings).isEqualTo(authoritiesFromMethod);
            assertThat(authoritiesFromMethod).containsExactlyInAnyOrder(
                    "ROLE_USER", "ROLE_ADMIN", "ROLE_MUST_CHANGE_PASSWORD");
        }

        /**
         * Teste la cohérence entre userHasRole et getUserRoles.
         * <p>
         * Vérifie que userHasRole retourne true pour tous les rôles
         * présents dans l'ensemble retourné par getUserRoles.
         * </p>
         */
        @Test
        @DisplayName("35 - Cohérence entre userHasRole et getUserRoles")
        void testConsistency_UserHasRoleAndGetUserRoles_ShouldBeConsistent() {
            // Given - Utilisateur avec plusieurs rôles
            Set<RoleName> userRoles = Set.of(RoleName.USER, RoleName.ADMIN);
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, userRoles, false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));

            // When - Récupération des rôles et vérification individuelle
            Set<RoleName> rolesFromMethod = customUserDetailsService.getUserRoles(TEST_USERNAME);

            // Then - userHasRole devrait retourner true pour tous les rôles récupérés
            for (RoleName role : rolesFromMethod) {
                assertThat(customUserDetailsService.userHasRole(TEST_USERNAME, role))
                        .as("L'utilisateur devrait avoir le rôle %s", role)
                        .isTrue();
            }

            // Et false pour les rôles non possédés
            for (RoleName role : RoleName.values()) {
                if (!rolesFromMethod.contains(role)) {
                    assertThat(customUserDetailsService.userHasRole(TEST_USERNAME, role))
                            .as("L'utilisateur ne devrait pas avoir le rôle %s", role)
                            .isFalse();
                }
            }
        }

        /**
         * Teste un scénario complet d'authentification.
         * <p>
         * Simule un processus d'authentification complet avec vérification
         * de toutes les propriétés de l'utilisateur.
         * </p>
         */
        @Test
        @DisplayName("36 - Scénario complet d'authentification")
        void testCompleteAuthenticationScenario_ShouldWorkEndToEnd() {
            // Given - Utilisateur complet pour authentification
            Utilisateur utilisateur = createTestUser(TEST_USERNAME, Set.of(RoleName.ADMIN), false);
            when(utilisateurDao.findByUsernameWithRoles(TEST_USERNAME)).thenReturn(List.of(utilisateur));
            when(utilisateurDao.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(utilisateur));

            // When - Simulation du processus d'authentification

            // 1. Chargement des détails utilisateur (Spring Security)
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(TEST_USERNAME);

            // 2. Vérifications post-authentification
            boolean mustChangePassword = customUserDetailsService.userMustChangePassword(TEST_USERNAME);
            boolean isAdmin = customUserDetailsService.isUserAdmin(TEST_USERNAME);
            boolean hasAdminRole = customUserDetailsService.userHasRole(TEST_USERNAME, RoleName.ADMIN);
            Set<RoleName> allRoles = customUserDetailsService.getUserRoles(TEST_USERNAME);

            // Then - Vérifications complètes

            // Détails utilisateur
            assertThat(userDetails.getUsername()).isEqualTo(TEST_USERNAME);
            assertThat(userDetails.getPassword()).isEqualTo(TEST_ENCODED_PASSWORD);
            assertThat(userDetails.isEnabled()).isTrue();

            // Autorités
            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertThat(authorities).hasSize(1);
            assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_ADMIN");

            // Propriétés métier
            assertThat(mustChangePassword).isFalse();
            assertThat(isAdmin).isTrue(); // Dépend de la logique de l'entité
            assertThat(hasAdminRole).isTrue();
            assertThat(allRoles).containsExactly(RoleName.ADMIN);

            // Vérification des appels DAO
            verify(utilisateurDao, atLeast(1)).findByUsernameWithRoles(TEST_USERNAME);
            verify(utilisateurDao, atLeast(1)).findByUsername(TEST_USERNAME);
        }
    }

    // =========================================================================
    // Méthodes utilitaires pour la création d'objets de test
    // =========================================================================

    /**
     * Crée un mock de {@link Utilisateur} configuré avec les paramètres spécifiés.
     * <p>
     * Cette méthode utilitaire centralise la création des mocks {@link Utilisateur}
     * utilisés dans les scénarios de test. Elle configure :
     * <ul>
     *   <li>{@code getUsername()} : retourne {@code username}</li>
     *   <li>{@code getCode()} : retourne {@link #TEST_ENCODED_PASSWORD}</li>
     *   <li>{@code isMustChangeCode()} : retourne {@code mustChangeCode}</li>
     *   <li>{@code getRoles()} : retourne une copie défensive de {@code roles}
     *       (ou un ensemble vide si {@code null})</li>
     *   <li>{@code hasRole(RoleName)} : retourne {@code true} si le rôle est
     *       présent dans l'ensemble des rôles, {@code false} sinon (null-safe)</li>
     * </ul>
     * </p>
     * <p>
     * <strong>Note :</strong> {@code isAdmin()} n'est pas configuré car cette méthode
     * est dépréciée ; la logique d'administration repose uniquement sur
     * {@code hasRole(RoleName.ADMIN)}.
     * </p>
     *
     * @param username      le nom d'utilisateur à retourner par {@code getUsername()}
     * @param roles         l'ensemble des rôles à attribuer ({@code null} accepté,
     *                      traité comme un ensemble vide)
     * @param mustChangeCode le flag de changement de mot de passe obligatoire
     *                       ({@code null} accepté pour tester le comportement par sécurité)
     * @return un mock de {@link Utilisateur} configuré
     */
    private Utilisateur createTestUser(String username, Set<RoleName> roles, Boolean mustChangeCode) {
        Utilisateur utilisateur = mock(Utilisateur.class);

        // Configuration des propriétés de base
        when(utilisateur.getUsername()).thenReturn(username);
        when(utilisateur.getCode()).thenReturn(TEST_ENCODED_PASSWORD);
        when(utilisateur.isMustChangeCode()).thenReturn(mustChangeCode);

        // Configuration des rôles avec gestion null-safe
        Set<RoleName> safeRoles = roles != null ? new HashSet<>(roles) : new HashSet<>();
        when(utilisateur.getRoles()).thenReturn(safeRoles);

        // hasRole() délègue à la vérification de présence dans safeRoles (null-safe)
        when(utilisateur.hasRole(any(RoleName.class))).thenAnswer(invocation -> {
            RoleName role = invocation.getArgument(0);
            if (role == null) {
                return false;
            }
            return safeRoles.contains(role);
        });

        return utilisateur;
    }

    /**
     * Surcharge de {@link #createTestUser(String, Set, Boolean)} acceptant un
     * {@code boolean} primitif pour {@code mustChangeCode}.
     * <p>
     * Permet d'appeler la méthode sans boxing explicite dans les scénarios
     * où la valeur est connue à la compilation ({@code true} ou {@code false}).
     * </p>
     *
     * @param username       le nom d'utilisateur
     * @param roles          l'ensemble des rôles à attribuer
     * @param mustChangeCode le flag de changement de mot de passe (primitif)
     * @return un mock de {@link Utilisateur} configuré
     */
    private Utilisateur createTestUser(String username, Set<RoleName> roles, boolean mustChangeCode) {
        return createTestUser(username, roles, Boolean.valueOf(mustChangeCode));
    }
}
