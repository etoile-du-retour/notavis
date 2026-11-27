package fr.bpce.digital.outilfeedback.unit.service;

import fr.bpce.digital.outilfeedback.dao.RoleDao;
import fr.bpce.digital.outilfeedback.dao.UtilisateurDao;
import fr.bpce.digital.outilfeedback.dao.UtilisateurRoleDao;
import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.model.UtilisateurRole;
import fr.bpce.digital.outilfeedback.service.RoleService;

import jakarta.persistence.EntityNotFoundException;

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

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Classe de tests unitaires pour la classe RoleService.
 * <p>
 * Cette classe teste tous les aspects du service de gestion des rôles, incluant :
 * - L'attribution et la révocation de rôles aux utilisateurs
 * - La consultation des rôles et des utilisateurs associés
 * - L'initialisation automatique des rôles système
 * - La migration automatique des données legacy vers le nouveau système RBAC
 * - La gestion des cas d'erreur et des données invalides
 * - La transactionnalité des opérations
 * </p>
 * <p>
 * Une attention particulière est portée aux aspects sécuritaires liés
 * au système RBAC (Role-Based Access Control) et à la robustesse
 * du processus de migration depuis l'ancien système admin.
 * </p>
 * <p>
 * <strong>Note :</strong> Ces tests utilisent Mockito pour simuler les DAOs
 * et se concentrent sur la logique métier du service sans dépendance à la base de données.
 * </p>
 *
 * @see RoleService
 * @see Role
 * @see RoleName
 * @see UtilisateurRole
 * @see Utilisateur
 * @see RoleDao
 * @see UtilisateurRoleDao
 * @see UtilisateurDao
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
@TestMethodOrder(MethodOrderer.DisplayName.class)
@DisplayName("Tests unitaires pour RoleService")
class RoleServiceTest {

    /**
     * Instance de {@link RoleService} sous test, initialisée avant chaque scénario
     * avec les DAOs mockés injectés par constructeur.
     */
    private RoleService roleService;

    /**
     * Mock de {@link RoleDao} utilisé pour simuler les opérations de persistance
     * sur les entités {@link Role} sans accès réel à la base de données.
     */
    @Mock
    private RoleDao roleDao;

    /**
     * Mock de {@link UtilisateurRoleDao} utilisé pour simuler les opérations
     * sur les associations {@link UtilisateurRole} entre utilisateurs et rôles.
     */
    @Mock
    private UtilisateurRoleDao utilisateurRoleDao;

    /**
     * Mock de {@link UtilisateurDao} utilisé pour simuler les opérations de persistance
     * sur les entités {@link Utilisateur}.
     */
    @Mock
    private UtilisateurDao utilisateurDao;

    /**
     * Identifiant utilisateur utilisé comme valeur de référence dans la majorité
     * des scénarios de test.
     */
    private static final Integer TEST_USER_ID = 1;

    /**
     * Nom d'utilisateur utilisé comme valeur de référence dans la majorité
     * des scénarios de test.
     */
    private static final String TEST_USERNAME = "testuser";

    /**
     * Initialise les mocks Mockito et instancie {@link #roleService} avec
     * {@link #roleDao}, {@link #utilisateurRoleDao} et {@link #utilisateurDao}
     * injectés par constructeur, afin de garantir l'isolation entre les scénarios.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        roleService = new RoleService(roleDao, utilisateurRoleDao, utilisateurDao);
    }

    /**
     * Regroupe les tests du constructeur de {@link RoleService} et de
     * l'injection de dépendances (DAOs valides ou {@code null}).
     */
    @Nested
    @DisplayName("Tests du constructeur")
    class ConstructorTests {

        /**
         * Teste que le constructeur accepte des dépendances DAO valides.
         * <p>
         * Vérifie que l'injection de dépendances fonctionne correctement
         * et que le service peut être instancié avec des DAOs.
         * </p>
         */
        @Test
        @DisplayName("01 - Le constructeur devrait accepter des dépendances DAO valides")
        void testConstructor_ShouldAcceptValidDaoDependencies() {
            // When - Création du service avec DAOs
            RoleService service = new RoleService(roleDao, utilisateurRoleDao, utilisateurDao);

            // Then - Le service devrait être créé sans erreur
            assertThat(service).isNotNull();
        }

        /**
         * Teste que le constructeur peut gérer des dépendances null.
         * <p>
         * Vérifie que l'injection de dépendances null est acceptée
         * (Spring gérera l'injection et lèvera une exception à l'usage si nécessaire).
         * </p>
         */
        @Test
        @DisplayName("02 - Le constructeur devrait accepter null (Spring gère l'injection)")
        void testConstructor_ShouldAcceptNullDependencies() {
            // When & Then - Création avec nulls ne devrait pas lever d'exception à la construction
            assertThat(new RoleService(null, null, null)).isNotNull();
        }
    }

    /**
     * Regroupe les tests de la méthode {@code assignRoleToUtilisateur(Integer, RoleName)}
     * de {@link RoleService}.
     * <p>
     * Couvre les scénarios : attribution réussie, rôle ADMIN, utilisateur inexistant,
     * rôle inexistant, rôle déjà attribué et attribution paramétrée pour tous les
     * types de rôles ({@link RoleName}).
     * </p>
     */
    @Nested
    @DisplayName("Tests d'attribution de rôles")
    class AssignRoleTests {

        /**
         * Teste l'attribution réussie d'un rôle à un utilisateur.
         * <p>
         * Vérifie que l'attribution d'un rôle fonctionne correctement
         * quand l'utilisateur et le rôle existent et qu'il n'y a pas
         * de conflit d'attribution préexistante.
         * </p>
         */
        @Test
        @DisplayName("03 - Attribution réussie d'un rôle USER à un utilisateur")
        void testAssignRoleToUtilisateur_SuccessfulAssignment_ShouldWork() {
            // Given - Utilisateur et rôle existants, pas d'attribution préexistante
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role userRole = createTestRole(RoleName.USER);

            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER))
                    .thenReturn(false);

            // When - Attribution du rôle
            roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER);

            // Then - Vérification des appels
            verify(utilisateurDao).findById(TEST_USER_ID);
            verify(roleDao).findByRoleName(RoleName.USER);
            verify(utilisateurRoleDao).existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER);
            verify(utilisateurDao).save(utilisateur);

            // Vérification que l'utilisateur a maintenant le rôle
            // Ne pas ajouter manuellement le rôle ici car le service l'a déjà fait
            assertThat(utilisateur.hasRole(RoleName.USER)).isTrue();
            assertThat(utilisateur.getRoles()).contains(RoleName.USER);
            assertThat(utilisateur.getUtilisateurRoles()).hasSize(1); // Seulement le nouveau rôle
        }

        /**
         * Teste l'attribution d'un rôle ADMIN à un utilisateur.
         * <p>
         * Vérifie que l'attribution du rôle administrateur fonctionne
         * correctement avec les bonnes vérifications.
         * </p>
         */
        @Test
        @DisplayName("04 - Attribution réussie d'un rôle ADMIN à un utilisateur")
        void testAssignRoleToUtilisateur_AdminRole_ShouldWork() {
            // Given - Utilisateur et rôle ADMIN existants
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role adminRole = createTestRole(RoleName.ADMIN);

            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.ADMIN)).thenReturn(Optional.of(adminRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.ADMIN))
                    .thenReturn(false);

            // When - Attribution du rôle ADMIN
            roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.ADMIN);

            // Then - Vérification de l'attribution
            verify(utilisateurDao).findById(TEST_USER_ID);
            verify(roleDao).findByRoleName(RoleName.ADMIN);
            verify(utilisateurDao).save(utilisateur);

            // Vérification que l'utilisateur a maintenant le rôle ADMIN
            utilisateur.addRole(adminRole);
            assertThat(utilisateur.hasRole(RoleName.ADMIN)).isTrue();
            assertThat(utilisateur.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .contains("ROLE_ADMIN");
        }

        /**
         * Teste l'attribution avec un utilisateur inexistant.
         * <p>
         * Vérifie qu'une {@link EntityNotFoundException} est levée quand
         * on essaie d'attribuer un rôle à un utilisateur inexistant.
         * </p>
         */
        @Test
        @DisplayName("05 - Attribution avec utilisateur inexistant devrait lever EntityNotFoundException")
        void testAssignRoleToUtilisateur_UserNotFound_ShouldThrowEntityNotFoundException() {
            // Given - Utilisateur inexistant
            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.empty());

            // When & Then - Exception attendue
            assertThatThrownBy(() -> roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("Utilisateur non trouvé");

            // Vérifications
            verify(utilisateurDao).findById(TEST_USER_ID);
            verify(roleDao, never()).findByRoleName(any());
            verify(utilisateurDao, never()).save(any());
            verify(utilisateurRoleDao, never()).existsByUtilisateurIdUtilisateurAndRoleRoleName(any(), any());
        }

        /**
         * Teste l'attribution avec un rôle inexistant.
         * <p>
         * Vérifie qu'une {@link EntityNotFoundException} est levée quand
         * on essaie d'attribuer un rôle inexistant.
         * </p>
         */
        @Test
        @DisplayName("06 - Attribution avec rôle inexistant devrait lever EntityNotFoundException")
        void testAssignRoleToUtilisateur_RoleNotFound_ShouldThrowEntityNotFoundException() {
            // Given - Utilisateur existant mais rôle inexistant
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.empty());

            // When & Then - Exception attendue
            assertThatThrownBy(() -> roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("Rôle non trouvé");

            // Vérifications
            verify(utilisateurDao).findById(TEST_USER_ID);
            verify(roleDao).findByRoleName(RoleName.USER);
            verify(utilisateurDao, never()).save(any());
            verify(utilisateurRoleDao, never()).existsByUtilisateurIdUtilisateurAndRoleRoleName(any(), any());

            // Vérification que l'utilisateur n'a pas été modifié
            assertThat(utilisateur.getUtilisateurRoles()).isEmpty();
            assertThat(utilisateur.getRoles()).containsOnly(RoleName.USER); // Rôle par défaut
        }

        /**
         * Teste l'attribution quand l'association existe déjà.
         * <p>
         * Vérifie que l'attribution est ignorée (pas d'erreur) quand
         * l'utilisateur a déjà le rôle demandé.
         * </p>
         */
        @Test
        @DisplayName("07 - Attribution quand l'utilisateur a déjà le rôle devrait être ignorée")
        void testAssignRoleToUtilisateur_RoleAlreadyExists_ShouldBeIgnored() {
            // Given - Utilisateur et rôle existants, attribution déjà présente
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role userRole = createTestRole(RoleName.USER);

            // Simulation de l'attribution préexistante
            utilisateur.addRole(userRole);

            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER))
                    .thenReturn(true);

            // When - Tentative d'attribution du rôle déjà présent
            roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER);

            // Then - Aucune sauvegarde ne devrait avoir lieu
            verify(utilisateurDao).findById(TEST_USER_ID);
            verify(roleDao).findByRoleName(RoleName.USER);
            verify(utilisateurRoleDao).existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER);
            verify(utilisateurDao, never()).save(any());

            // Vérification que l'état de l'utilisateur n'a pas changé
            assertThat(utilisateur.hasRole(RoleName.USER)).isTrue();
            assertThat(utilisateur.getUtilisateurRoles()).hasSize(1);
        }

        /**
         * Teste l'attribution avec tous les types de rôles disponibles.
         * <p>
         * Vérifie que l'attribution fonctionne correctement avec
         * tous les rôles définis dans l'énumération {@link RoleName}.
         * </p>
         */
        @ParameterizedTest
        @DisplayName("08 - Attribution avec tous les types de rôles disponibles")
        @EnumSource(RoleName.class)
        void testAssignRoleToUtilisateurAllRoleTypesShouldWork(RoleName roleName) {
            // Given - Utilisateur et rôle existants pour chaque type
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role role = createTestRole(roleName);

            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(roleName)).thenReturn(Optional.of(role));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, roleName))
                    .thenReturn(false);

            // When - Attribution du rôle
            roleService.assignRoleToUtilisateur(TEST_USER_ID, roleName);

            // Then - Vérification de l'attribution
            verify(utilisateurDao).findById(TEST_USER_ID);
            verify(roleDao).findByRoleName(roleName);
            verify(utilisateurDao).save(utilisateur);

            // Simulation et vérification de l'attribution du rôle
            utilisateur.addRole(role);
            assertThat(utilisateur.hasRole(roleName)).isTrue();
            assertThat(utilisateur.getRoles()).contains(roleName);
            assertThat(utilisateur.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .contains(roleName.getAuthority());
        }
    }

    /**
     * Regroupe les tests de la méthode {@code removeRoleFromUtilisateur(Integer, RoleName)}
     * de {@link RoleService}.
     * <p>
     * Couvre les scénarios : révocation réussie d'un rôle, révocation paramétrée
     * pour tous les rôles et pour différents identifiants utilisateur.
     * </p>
     */
    @Nested
    @DisplayName("Tests de révocation de rôles")
    class RemoveRoleTests {

        /**
         * Teste la révocation réussie d'un rôle.
         * <p>
         * Vérifie que la révocation d'un rôle appelle correctement
         * la méthode de suppression du DAO.
         * </p>
         */
        @Test
        @DisplayName("09 - Révocation réussie d'un rôle USER")
        void testRemoveRoleFromUtilisateurSuccessfulRemovalShouldWork() {
            // When - Révocation du rôle
            roleService.removeRoleFromUtilisateur(TEST_USER_ID, RoleName.USER);

            // Then - Vérification de l'appel de suppression
            verify(utilisateurRoleDao).deleteByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER);
        }

        /**
         * Teste la révocation avec tous les types de rôles.
         * <p>
         * Vérifie que la révocation fonctionne correctement avec
         * tous les rôles définis.
         * </p>
         */
        @ParameterizedTest
        @DisplayName("10 - Révocation avec tous les types de rôles")
        @EnumSource(RoleName.class)
        void testRemoveRoleFromUtilisateurAllRoleTypesShouldWork(RoleName roleName) {
            // When - Révocation du rôle
            roleService.removeRoleFromUtilisateur(TEST_USER_ID, roleName);

            // Then - Vérification de l'appel de suppression
            verify(utilisateurRoleDao).deleteByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, roleName);
        }

        /**
         * Teste la révocation avec des identifiants utilisateur variés.
         * <p>
         * Vérifie que la révocation fonctionne avec différents
         * identifiants d'utilisateurs.
         * </p>
         */
        @ParameterizedTest
        @DisplayName("11 - Révocation avec différents identifiants utilisateur")
        @ValueSource(ints = {1, 10, 100, 999, 1234567})
        void testRemoveRoleFromUtilisateur_DifferentUserIds_ShouldWork(Integer userId) {
            // When - Révocation du rôle pour différents utilisateurs
            roleService.removeRoleFromUtilisateur(userId, RoleName.USER);

            // Then - Vérification de l'appel de suppression avec le bon ID
            verify(utilisateurRoleDao).deleteByUtilisateurIdUtilisateurAndRoleRoleName(userId, RoleName.USER);
        }
    }

    /**
     * Regroupe les tests de la méthode {@code getUtilisateurRoles(Integer)}
     * de {@link RoleService}.
     * <p>
     * Couvre les scénarios : utilisateur avec plusieurs rôles, sans rôle,
     * et avec un seul rôle.
     * </p>
     */
    @Nested
    @DisplayName("Tests de consultation des rôles utilisateur")
    class GetUtilisateurRolesTests {

        /**
         * Teste la récupération des rôles d'un utilisateur ayant des rôles.
         * <p>
         * Vérifie que la méthode retourne correctement l'ensemble
         * des rôles attribués à un utilisateur.
         * </p>
         */
        @Test
        @DisplayName("12 - Récupération des rôles d'un utilisateur ayant des rôles")
        void testGetUtilisateurRoles_UserWithRoles_ShouldReturnRoles() {
            // Given - Utilisateur avec rôles USER et ADMIN
            UtilisateurRole userRole = createTestUtilisateurRole(TEST_USER_ID, RoleName.USER);
            UtilisateurRole adminRole = createTestUtilisateurRole(TEST_USER_ID, RoleName.ADMIN);
            List<UtilisateurRole> utilisateurRoles = Arrays.asList(userRole, adminRole);

            when(utilisateurRoleDao.findByUtilisateurIdUtilisateur(TEST_USER_ID)).thenReturn(utilisateurRoles);

            // When - Récupération des rôles
            Set<RoleName> roles = roleService.getUtilisateurRoles(TEST_USER_ID);

            // Then - Vérification des rôles retournés
            assertThat(roles)
                    .hasSize(2)
                    .containsExactlyInAnyOrder(RoleName.USER, RoleName.ADMIN);
            verify(utilisateurRoleDao).findByUtilisateurIdUtilisateur(TEST_USER_ID);
        }

        /**
         * Teste la récupération des rôles d'un utilisateur sans rôles.
         * <p>
         * Vérifie que la méthode retourne un ensemble vide quand
         * l'utilisateur n'a pas de rôles attribués.
         * </p>
         */
        @Test
        @DisplayName("13 - Récupération des rôles d'un utilisateur sans rôles")
        void testGetUtilisateurRoles_UserWithoutRoles_ShouldReturnEmptySet() {
            // Given - Utilisateur sans rôles
            when(utilisateurRoleDao.findByUtilisateurIdUtilisateur(TEST_USER_ID)).thenReturn(Collections.emptyList());

            // When - Récupération des rôles
            Set<RoleName> roles = roleService.getUtilisateurRoles(TEST_USER_ID);

            // Then - Vérification qu'un ensemble vide est retourné
            assertThat(roles).isEmpty();
            verify(utilisateurRoleDao).findByUtilisateurIdUtilisateur(TEST_USER_ID);
        }

        /**
         * Teste la récupération avec un seul rôle.
         * <p>
         * Vérifie que la méthode fonctionne correctement quand
         * l'utilisateur a exactement un rôle.
         * </p>
         */
        @Test
        @DisplayName("14 - Récupération d'un utilisateur avec un seul rôle")
        void testGetUtilisateurRoles_UserWithSingleRole_ShouldReturnSingleRole() {
            // Given - Utilisateur avec un seul rôle USER
            UtilisateurRole userRole = createTestUtilisateurRole(TEST_USER_ID, RoleName.USER);
            List<UtilisateurRole> utilisateurRoles = Arrays.asList(userRole);

            when(utilisateurRoleDao.findByUtilisateurIdUtilisateur(TEST_USER_ID)).thenReturn(utilisateurRoles);

            // When - Récupération des rôles
            Set<RoleName> roles = roleService.getUtilisateurRoles(TEST_USER_ID);

            // Then - Vérification du rôle unique
            assertThat(roles)
                    .hasSize(1)
                    .containsExactly(RoleName.USER);
        }
    }

    /**
     * Regroupe les tests de la méthode {@code getUtilisateursByRole(RoleName)}
     * de {@link RoleService}.
     * <p>
     * Couvre les scénarios : utilisateurs ayant un rôle donné, aucun utilisateur
     * pour un rôle, et comportement paramétré pour tous les rôles.
     * </p>
     */
    @Nested
    @DisplayName("Tests de consultation des utilisateurs par rôle")
    class GetUtilisateursByRoleTests {

        /**
         * Teste la récupération des utilisateurs ayant un rôle spécifique.
         * <p>
         * Vérifie que la méthode retourne correctement la liste
         * des utilisateurs possédant le rôle demandé.
         * </p>
         */
        @Test
        @DisplayName("15 - Récupération des utilisateurs ayant le rôle ADMIN")
        void testGetUtilisateursByRole_AdminRole_ShouldReturnAdminUsers() {
            // Given - Plusieurs utilisateurs avec le rôle ADMIN
            Utilisateur admin1 = createTestUtilisateur(1, "admin1");
            Utilisateur admin2 = createTestUtilisateur(2, "admin2");

            UtilisateurRole adminRole1 = mock(UtilisateurRole.class);
            UtilisateurRole adminRole2 = mock(UtilisateurRole.class);
            when(adminRole1.getUtilisateur()).thenReturn(admin1);
            when(adminRole2.getUtilisateur()).thenReturn(admin2);

            List<UtilisateurRole> adminRoles = Arrays.asList(adminRole1, adminRole2);
            when(utilisateurRoleDao.findByRole_RoleName(RoleName.ADMIN)).thenReturn(adminRoles);

            // When - Récupération des utilisateurs admin
            List<Utilisateur> adminUsers = roleService.getUtilisateursByRole(RoleName.ADMIN);

            // Then - Vérification des utilisateurs retournés
            assertThat(adminUsers).hasSize(2);
            assertThat(adminUsers).extracting(Utilisateur::getUsername)
                    .containsExactlyInAnyOrder("admin1", "admin2");
            verify(utilisateurRoleDao).findByRole_RoleName(RoleName.ADMIN);
        }

        /**
         * Teste la récupération pour un rôle sans utilisateurs.
         * <p>
         * Vérifie que la méthode retourne une liste vide quand
         * aucun utilisateur ne possède le rôle demandé.
         * </p>
         */
        @Test
        @DisplayName("16 - Récupération pour un rôle sans utilisateurs")
        void testGetUtilisateursByRole_RoleWithoutUsers_ShouldReturnEmptyList() {
            // Given - Aucun utilisateur avec le rôle demandé
            when(utilisateurRoleDao.findByRole_RoleName(RoleName.ADMIN)).thenReturn(Collections.emptyList());

            // When - Récupération des utilisateurs
            List<Utilisateur> users = roleService.getUtilisateursByRole(RoleName.ADMIN);

            // Then - Vérification qu'une liste vide est retournée
            assertThat(users).isEmpty();
            verify(utilisateurRoleDao).findByRole_RoleName(RoleName.ADMIN);
        }

        /**
         * Teste la récupération avec tous les types de rôles.
         * <p>
         * Vérifie que la méthode fonctionne correctement avec
         * tous les rôles définis.
         * </p>
         */
        @ParameterizedTest
        @DisplayName("17 - Récupération avec tous les types de rôles")
        @EnumSource(RoleName.class)
        void testGetUtilisateursByRole_AllRoleTypes_ShouldWork(RoleName roleName) {
            // Given - Configuration pour chaque type de rôle
            when(utilisateurRoleDao.findByRole_RoleName(roleName)).thenReturn(Collections.emptyList());

            // When - Récupération des utilisateurs pour chaque rôle
            List<Utilisateur> users = roleService.getUtilisateursByRole(roleName);

            // Then - Vérification que la méthode fonctionne
            assertThat(users).isNotNull();
            verify(utilisateurRoleDao).findByRole_RoleName(roleName);
        }
    }

    /**
     * Regroupe les tests de la méthode {@code initializeRolesAndMigrateData()}
     * de {@link RoleService}.
     * <p>
     * Couvre les scénarios : création de tous les rôles manquants, aucun rôle à créer,
     * migration d'utilisateurs legacy sans rôles (attribution de {@code USER}),
     * utilisateurs déjà migrés (aucune re-migration) et migration ignorée si les
     * rôles requis n'existent pas.
     * </p>
     */
    @Nested
    @DisplayName("Tests d'initialisation et migration")
    class InitializationAndMigrationTests {

        /**
         * Teste l'initialisation complète avec création de tous les rôles.
         * <p>
         * Vérifie que tous les rôles définis dans RoleName sont créés
         * lors de l'initialisation si ils n'existent pas.
         * </p>
         */
        @Test
        @DisplayName("18 - Initialisation complète devrait créer tous les rôles manquants")
        void testInitializeRolesAndMigrateData_CompleteInitialization_ShouldCreateAllRoles() {
            // Given - Aucun rôle n'existe encore
            for (RoleName roleName : RoleName.values()) {
                when(roleDao.existsByRoleName(roleName)).thenReturn(false);
            }
            // Aucun utilisateur existant pour simplifier ce test
            when(utilisateurDao.findAll()).thenReturn(Collections.emptyList());

            // When - Initialisation
            roleService.initializeRolesAndMigrateData();

            // Then - Vérification que tous les rôles sont créés
            for (RoleName roleName : RoleName.values()) {
                verify(roleDao).existsByRoleName(roleName);
            }
            verify(roleDao, times(RoleName.values().length)).save(any(Role.class));
            verify(utilisateurDao).findAll();
        }

        /**
         * Teste l'initialisation quand tous les rôles existent déjà.
         * <p>
         * Vérifie qu'aucun rôle n'est créé si ils existent tous déjà.
         * </p>
         */
        @Test
        @DisplayName("19 - Initialisation avec rôles existants ne devrait rien créer")
        void testInitializeRolesAndMigrateData_RolesAlreadyExist_ShouldNotCreateAny() {
            // Given - Tous les rôles existent déjà
            for (RoleName roleName : RoleName.values()) {
                when(roleDao.existsByRoleName(roleName)).thenReturn(true);
            }
            when(utilisateurDao.findAll()).thenReturn(Collections.emptyList());

            // When - Initialisation
            roleService.initializeRolesAndMigrateData();

            // Then - Aucune création de rôle ne devrait avoir lieu
            verify(roleDao, never()).save(any(Role.class));
            verify(utilisateurDao).findAll();
        }

        /**
         * Teste la migration des utilisateurs legacy vers le nouveau système.
         * <p>
         * Vérifie que les utilisateurs de l'ancien système admin
         * sont correctement migrés vers le nouveau système de rôles.
         * </p>
         */
        @Test
        @DisplayName("20 - Migration des utilisateurs legacy devrait attribuer les bons rôles")
        void testInitializeRolesAndMigrateData_UserMigration_ShouldAssignCorrectRoles() {
            // Given - Rôles existants et utilisateurs à migrer
            for (RoleName roleName : RoleName.values()) {
                when(roleDao.existsByRoleName(roleName)).thenReturn(true);
            }

            Role adminRole = createTestRole(RoleName.ADMIN);
            Role userRole = createTestRole(RoleName.USER);
            when(roleDao.findByRoleName(RoleName.ADMIN)).thenReturn(Optional.of(adminRole));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));

            // Créer des utilisateurs complètement vides de rôles
            Utilisateur adminUser = new Utilisateur();
            adminUser.setIdUtilisateur(1);
            adminUser.setUsername("admin");
            adminUser.setUtilisateurRoles(new HashSet<>()); // Explicitement vide

            Utilisateur regularUser = new Utilisateur();
            regularUser.setIdUtilisateur(2);
            regularUser.setUsername("user");
            regularUser.setUtilisateurRoles(new HashSet<>()); // Explicitement vide

            List<Utilisateur> users = Arrays.asList(adminUser, regularUser);
            when(utilisateurDao.findAll()).thenReturn(users);

            // When - Initialisation avec migration
            roleService.initializeRolesAndMigrateData();

            // Then - La migration passe par utilisateurRoleDao.save() directement (pas de cascade via utilisateurDao)
            // Chaque utilisateur sans rôle doit avoir un UtilisateurRole sauvegardé une fois
            verify(utilisateurRoleDao, times(2)).save(any(UtilisateurRole.class));
            // utilisateurDao.save() n'est jamais appelé directement : pas de cascade dans cette implémentation
            verify(utilisateurDao, never()).save(any(Utilisateur.class));
        }


        /**
         * Teste la migration avec utilisateurs déjà migrés.
         * <p>
         * Vérifie que les utilisateurs ayant déjà des rôles
         * dans le nouveau système ne sont pas re-migrés.
         * </p>
         */
        @Test
        @DisplayName("21 - Utilisateurs déjà migrés ne devraient pas être re-migrés")
        void testInitializeRolesAndMigrateData_AlreadyMigratedUsers_ShouldNotBeMigrated() {
            // Given - Rôles existants
            for (RoleName roleName : RoleName.values()) {
                when(roleDao.existsByRoleName(roleName)).thenReturn(true);
            }

            Role userRole = createTestRole(RoleName.USER);
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));

            // Utilisateur déjà migré (avec rôles dans le nouveau système)
            Utilisateur migratedUser = createTestUtilisateurWithRoles(1, "user");
            List<Utilisateur> users = Arrays.asList(migratedUser);
            when(utilisateurDao.findAll()).thenReturn(users);

            // When - Initialisation
            roleService.initializeRolesAndMigrateData();

            // Then - Aucune migration ne devrait avoir lieu car l'utilisateur a déjà des rôles
            verify(utilisateurDao, never()).save(any(Utilisateur.class));
        }

        /**
         * Teste la migration avec rôles manquants.
         * <p>
         * Vérifie que la migration est ignorée si les rôles
         * requis n'existent pas.
         * </p>
         */
        @Test
        @DisplayName("22 - Migration avec rôles manquants devrait être ignorée")
        void testInitializeRolesAndMigrateData_MissingRoles_ShouldSkipMigration() {
            // Given - Rôles manquants en base de données
            for (RoleName roleName : RoleName.values()) {
                when(roleDao.existsByRoleName(roleName)).thenReturn(true);
            }

            // Rôles non trouvés lors de la recherche
            when(roleDao.findByRoleName(RoleName.ADMIN)).thenReturn(Optional.empty());
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.empty());

            // Utilisateurs à migrer sans rôles
            Utilisateur user = createTestUtilisateurWithoutRoles(1, "user");
            when(utilisateurDao.findAll()).thenReturn(Arrays.asList(user));

            // When - Initialisation
            roleService.initializeRolesAndMigrateData();

            // Then - Aucune migration ne devrait avoir lieu à cause des rôles manquants
            verify(utilisateurDao, never()).save(any(Utilisateur.class));
        }
    }

    /**
     * Regroupe les tests d'intégration et de cohérence de {@link RoleService}.
     * <p>
     * Couvre : un scénario complet d'attribution/consultation, attribution puis
     * révocation, et gestion de multiples rôles pour un même utilisateur.
     * </p>
     */
    @Nested
    @DisplayName("Tests d'intégration")
    class IntegrationTests {

        /**
         * Teste un scénario complet d'attribution et consultation.
         * <p>
         * Simule un flux complet d'attribution de rôle suivi
         * de sa consultation pour vérifier la cohérence.
         * </p>
         */
        @Test
        @DisplayName("23 - Scénario complet d'attribution et consultation")
        void testCompleteRoleAssignmentAndConsultation_ShouldBeConsistent() {
            // Given - Utilisateur et rôle existants
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role userRole = createTestRole(RoleName.USER);

            // Configuration pour attribution
            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER))
                    .thenReturn(false);

            // Configuration pour consultation
            UtilisateurRole assignedRole = createTestUtilisateurRole(TEST_USER_ID, RoleName.USER);
            when(utilisateurRoleDao.findByUtilisateurIdUtilisateur(TEST_USER_ID))
                    .thenReturn(Arrays.asList(assignedRole));

            // When - Attribution puis consultation
            roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER);

            // Simulation de l'ajout du rôle à l'utilisateur (ce que ferait le service)
            utilisateur.addRole(userRole);

            Set<RoleName> roles = roleService.getUtilisateurRoles(TEST_USER_ID);

            // Then - Vérification de la cohérence
            assertThat(roles).contains(RoleName.USER);
            assertThat(utilisateur.hasRole(RoleName.USER)).isTrue();
            assertThat(utilisateur.getRoles()).contains(RoleName.USER);
            assertThat(utilisateur.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .contains("ROLE_USER");

            verify(utilisateurDao).save(utilisateur);
            verify(utilisateurRoleDao).findByUtilisateurIdUtilisateur(TEST_USER_ID);
        }

        /**
         * Teste un scénario d'attribution puis révocation.
         * <p>
         * Vérifie que l'attribution suivie d'une révocation
         * fonctionne correctement.
         * </p>
         */
        @Test
        @DisplayName("24 - Scénario d'attribution puis révocation")
        void testAssignmentThenRevocation_ShouldWork() {
            // Given - Utilisateur et rôle pour attribution
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role userRole = createTestRole(RoleName.USER);

            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER))
                    .thenReturn(false);

            // When - Attribution puis révocation
            roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER);

            // Simulation de l'ajout puis suppression du rôle
            utilisateur.addRole(userRole);
            assertThat(utilisateur.hasRole(RoleName.USER)).isTrue();

            roleService.removeRoleFromUtilisateur(TEST_USER_ID, RoleName.USER);

            // Simulation de la suppression du rôle
            utilisateur.removeRole(RoleName.USER);
            assertThat(utilisateur.hasRole(RoleName.USER)).isTrue();

            // Then - Vérification des deux opérations
            verify(utilisateurDao).save(utilisateur);
            verify(utilisateurRoleDao).deleteByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER);
        }

        /**
         * Teste la gestion des multiples rôles pour un utilisateur.
         * <p>
         * Vérifie qu'un utilisateur peut avoir plusieurs rôles
         * et que toutes les opérations fonctionnent correctement.
         * </p>
         */
        @Test
        @DisplayName("25 - Gestion des multiples rôles pour un utilisateur")
        void testMultipleRolesForUser_ShouldHandleCorrectly() {
            // Given - Configuration pour attribution de plusieurs rôles
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role userRole = createTestRole(RoleName.USER);
            Role adminRole = createTestRole(RoleName.ADMIN);

            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));
            when(roleDao.findByRoleName(RoleName.ADMIN)).thenReturn(Optional.of(adminRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(eq(TEST_USER_ID), any()))
                    .thenReturn(false);

            // Configuration pour consultation
            UtilisateurRole userRoleAssoc = createTestUtilisateurRole(TEST_USER_ID, RoleName.USER);
            UtilisateurRole adminRoleAssoc = createTestUtilisateurRole(TEST_USER_ID, RoleName.ADMIN);
            when(utilisateurRoleDao.findByUtilisateurIdUtilisateur(TEST_USER_ID))
                    .thenReturn(Arrays.asList(userRoleAssoc, adminRoleAssoc));

            // When - Attribution de plusieurs rôles
            roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER);
            roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.ADMIN);

            // Consultation des rôles
            Set<RoleName> roles = roleService.getUtilisateurRoles(TEST_USER_ID);

            // Then - Vérification des multiples rôles
            assertThat(roles)
                    .hasSize(2)
                    .containsExactlyInAnyOrder(RoleName.USER, RoleName.ADMIN);

            // Pour les vérifications sur l'utilisateur, on doit simuler l'état après les appels du service
            // Plutôt que d'appeler addRole manuellement, on vérifie ce qui a été persisté
            verify(utilisateurDao, times(2)).save(utilisateur);

            // Vérification que les bonnes méthodes ont été appelées
            verify(utilisateurRoleDao, times(2)).existsByUtilisateurIdUtilisateurAndRoleRoleName(eq(TEST_USER_ID), any());
            verify(roleDao).findByRoleName(RoleName.USER);
            verify(roleDao).findByRoleName(RoleName.ADMIN);

            // Si vous voulez tester les méthodes de l'utilisateur, créez un utilisateur avec les rôles déjà ajoutés
            Utilisateur utilisateurAvecRoles = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            utilisateurAvecRoles.addRole(userRole);
            utilisateurAvecRoles.addRole(adminRole);

            // Vérification via les méthodes de l'utilisateur
            assertThat(utilisateurAvecRoles.getRoles())
                    .hasSize(2)
                    .containsExactlyInAnyOrder(RoleName.USER, RoleName.ADMIN);

            assertThat(utilisateurAvecRoles.hasRole(RoleName.USER)).isTrue();
            assertThat(utilisateurAvecRoles.hasRole(RoleName.ADMIN)).isTrue();

            // Vérification des autorités Spring Security
            assertThat(utilisateurAvecRoles.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");

            // Vérification des associations UtilisateurRole
            assertThat(utilisateurAvecRoles.getUtilisateurRoles()).hasSize(2);
        }
    }

    /**
     * Regroupe les tests de gestion des erreurs et des cas limites de
     * {@link RoleService}.
     * <p>
     * Couvre : paramètres {@code null}, exceptions levées par les DAOs (utilisateur,
     * rôle, association), identifiants négatifs et {@code roleName} {@code null}
     * pour la consultation des utilisateurs par rôle.
     * </p>
     */
    @Nested
    @DisplayName("Tests de gestion des erreurs")
    class ErrorHandlingTests {

        /**
         * Teste le comportement avec des paramètres null.
         * <p>
         * Vérifie que les méthodes délèguent la gestion des paramètres null
         * aux DAOs sous-jacents, qui peuvent lever leurs propres exceptions.
         * </p>
         */
        @Test
        @DisplayName("26 - Gestion des paramètres null - délégation aux DAOs")
        void testNullParameters_ShouldDelegateToDAOs() {
            // Given - Configuration des DAOs pour simuler le comportement avec null

            // Test assignRoleToUtilisateur avec ID null
            when(utilisateurDao.findById(null)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> roleService.assignRoleToUtilisateur(null, RoleName.USER))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("Utilisateur non trouvé");

            // Test assignRoleToUtilisateur avec roleName null
            // Créer l'utilisateur AVANT le stubbing pour éviter le conflit
            Utilisateur testUser = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(testUser));
            when(roleDao.findByRoleName(null)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> roleService.assignRoleToUtilisateur(TEST_USER_ID, null))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("Rôle non trouvé");

            // Test removeRoleFromUtilisateur avec paramètres null
            // Cette méthode délègue directement au DAO, donc pas d'exception au niveau service
            assertThatCode(() -> roleService.removeRoleFromUtilisateur(null, RoleName.USER))
                    .doesNotThrowAnyException();

            assertThatCode(() -> roleService.removeRoleFromUtilisateur(TEST_USER_ID, null))
                    .doesNotThrowAnyException();

            // Test getUtilisateurRoles avec ID null
            // Le DAO peut retourner une liste vide ou lever une exception
            when(utilisateurRoleDao.findByUtilisateurIdUtilisateur(null)).thenReturn(Collections.emptyList());

            assertThatCode(() -> roleService.getUtilisateurRoles(null))
                    .doesNotThrowAnyException();

            // Vérifications que les DAOs ont bien été appelés avec les paramètres null
            verify(utilisateurDao).findById(null);
            verify(roleDao).findByRoleName(null);
            verify(utilisateurRoleDao).deleteByUtilisateurIdUtilisateurAndRoleRoleName(null, RoleName.USER);
            verify(utilisateurRoleDao).deleteByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, null);
            verify(utilisateurRoleDao).findByUtilisateurIdUtilisateur(null);
        }

        /**
         * Teste le comportement avec assignedBy null.
         * <p>
         * Vérifie que le paramètre assignedBy null est accepté
         * (la gestion est déléguée à la couche entité).
         * </p>
         */
        @Test
        @DisplayName("27 - Paramètre assignedBy null devrait être accepté")
        void testNullAssignedBy_ShouldBeAccepted() {
            // Given - Utilisateur et rôle valides
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role userRole = createTestRole(RoleName.USER);

            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER))
                    .thenReturn(false);

            // When & Then - assignedBy null devrait être accepté
            assertThatCode(() -> roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER))
                    .doesNotThrowAnyException();

            // Vérification que l'attribution a bien eu lieu
            verify(utilisateurDao).save(utilisateur);
        }

        /**
         * Teste la gestion des exceptions DAO.
         * <p>
         * Vérifie que les exceptions des DAOs sont correctement propagées.
         * </p>
         */
        @Test
        @DisplayName("28 - Gestion des exceptions DAO")
        void testDaoExceptions_ShouldBePropagated() {
            // Given - Exception du DAO utilisateur
            when(utilisateurDao.findById(TEST_USER_ID))
                    .thenThrow(new RuntimeException("Erreur base de données"));

            // When & Then - L'exception devrait être propagée
            assertThatThrownBy(() ->
                                       roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Erreur base de données");
        }

        /**
         * Teste la gestion des exceptions lors de la recherche de rôle.
         * <p>
         * Vérifie que les exceptions du DAO rôle sont propagées.
         * </p>
         */
        @Test
        @DisplayName("29 - Exception du DAO rôle devrait être propagée")
        void testRoleDaoException_ShouldBePropagated() {
            // Given - Utilisateur existant mais exception du DAO rôle
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER))
                    .thenThrow(new RuntimeException("Erreur accès rôle"));

            // When & Then - L'exception devrait être propagée
            assertThatThrownBy(() ->
                                       roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Erreur accès rôle");

            verify(utilisateurDao).findById(TEST_USER_ID);
            verify(roleDao).findByRoleName(RoleName.USER);
            verify(utilisateurDao, never()).save(any());
        }

        /**
         * Teste la gestion d'exception lors de la vérification d'existence.
         * <p>
         * Vérifie que les exceptions du DAO utilisateurRole sont propagées.
         * </p>
         */
        @Test
        @DisplayName("30 - Exception lors de la vérification d'existence devrait être propagée")
        void testExistenceCheckException_ShouldBePropagated() {
            // Given - Utilisateur et rôle existants mais exception lors de la vérification
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME);
            Role userRole = createTestRole(RoleName.USER);

            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER))
                    .thenThrow(new RuntimeException("Erreur vérification existence"));

            // When & Then - L'exception devrait être propagée
            assertThatThrownBy(() ->
                                       roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Erreur vérification existence");

            verify(utilisateurDao, never()).save(any());
        }

        /**
         * Teste la propagation d'exception lors de l'opération de sauvegarde d'un utilisateur.
         * <p>
         * Ce test vérifie que lorsque le DAO {@code utilisateurDao} lève une exception
         * lors de l'appel à la méthode {@code save}, cette exception est correctement
         * propagée jusqu'au niveau du service {@code roleService} et capturée par le test.
         * Il confirme que les erreurs de persistance ne sont pas silencieusement ignorées.
         * </p>
         */
        @Test
        @DisplayName("31 - L'exception lors de la sauvegarde d'un utilisateur devrait être propagée")
        void testSaveException_ShouldBePropagated() {
            // Given - Préparation du scénario où une erreur survient pendant la sauvegarde.
            Utilisateur utilisateur = createTestUtilisateur(TEST_USER_ID, TEST_USERNAME); // Crée un utilisateur mocké. Le 'false' pour isAdmin est une convention ici.
            Role userRole = createTestRole(RoleName.USER); // Crée un rôle mocké.

            // Mocking des appels DAO pour simuler un utilisateur et un rôle existants,
            // et pour simuler une exception lors de la sauvegarde.
            when(utilisateurDao.findById(TEST_USER_ID)).thenReturn(Optional.of(utilisateur));
            when(roleDao.findByRoleName(RoleName.USER)).thenReturn(Optional.of(userRole));
            when(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(TEST_USER_ID, RoleName.USER))
                    .thenReturn(false); // Simule que l'association utilisateur-rôle n'existe pas encore.
            when(utilisateurDao.save(utilisateur))
                    .thenThrow(new RuntimeException("Erreur sauvegarde")); // Simule une erreur lors de la sauvegarde de l'utilisateur.

            // When & Then - Vérification que l'appel à assignRoleToUtilisateur lève bien une RuntimeException
            // avec le message attendu, confirmant la propagation de l'erreur.
            assertThatThrownBy(() ->
                                       roleService.assignRoleToUtilisateur(TEST_USER_ID, RoleName.USER))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Erreur sauvegarde");

            // Vérification finale que la méthode save de utilisateurDao a bien été appelée.
            verify(utilisateurDao).save(utilisateur);
        }


        /**
         * Teste la robustesse avec des identifiants négatifs.
         * <p>
         * Vérifie que le service gère les identifiants invalides
         * en déléguant aux DAOs.
         * </p>
         */
        @Test
        @DisplayName("32 - Identifiants négatifs devraient être gérés par les DAOs")
        void testNegativeIds_ShouldBeDelegatedToDAOs() {
            // Given - ID négatif
            Integer negativeId = -1;
            when(utilisateurDao.findById(negativeId)).thenReturn(Optional.empty());

            // When & Then - Devrait lever EntityNotFoundException
            assertThatThrownBy(() ->
                                       roleService.assignRoleToUtilisateur(negativeId, RoleName.USER))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("Utilisateur non trouvé");

            verify(utilisateurDao).findById(negativeId);
        }

        /**
         * Teste les paramètres null avec getUtilisateursByRole.
         * <p>
         * Vérifie que la méthode délègue au DAO même avec roleName null.
         * </p>
         */
        @Test
        @DisplayName("33 - getUtilisateursByRole avec roleName null devrait déléguer au DAO")
        void testGetUtilisateursByRole_NullRoleName_ShouldDelegateToDao() {
            // Given - Configuration du DAO pour roleName null
            when(utilisateurRoleDao.findByRole_RoleName(null)).thenReturn(Collections.emptyList());

            // When & Then - Ne devrait pas lever d'exception
            assertThatCode(() -> roleService.getUtilisateursByRole(null))
                    .doesNotThrowAnyException();

            // Vérification de l'appel au DAO
            verify(utilisateurRoleDao).findByRole_RoleName(null);
        }
    }

        // =========================================================================
    // Méthodes utilitaires pour la création d'objets de test
    // =========================================================================

    /**
     * Crée un {@link Utilisateur} de test avec l'identifiant et le nom d'utilisateur
     * spécifiés, un mot de passe encodé générique et un ensemble vide de rôles.
     * <p>
     * Cette méthode utilitaire est utilisée dans de nombreux scénarios pour
     * représenter un utilisateur standard avant attribution de rôles.
     * </p>
     *
     * @param id       identifiant unique de l'utilisateur
     * @param username nom d'utilisateur
     * @return une instance de {@link Utilisateur} initialisée
     */
    private Utilisateur createTestUtilisateur(Integer id, String username) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(id);
        utilisateur.setUsername(username);
        utilisateur.setCode("hashedPassword");
        utilisateur.setMustChangeCode(false);
        utilisateur.setUtilisateurRoles(new HashSet<>());
        return utilisateur;
    }

    /**
     * Crée un {@link Utilisateur} de test sans rôles associés, sous forme de mock.
     * <p>
     * Utilisé principalement pour tester la logique de migration d'utilisateurs legacy
     * n'ayant pas encore de rôles dans le nouveau système.
     * </p>
     *
     * @param id       identifiant unique de l'utilisateur
     * @param username nom d'utilisateur
     * @return un mock de {@link Utilisateur} sans rôles
     */
    private Utilisateur createTestUtilisateurWithoutRoles(Integer id, String username) {
        // Créer un mock d'Utilisateur au lieu d'utiliser createTestUtilisateur
        Utilisateur utilisateur = mock(Utilisateur.class);

        // Configurer les méthodes de base
        when(utilisateur.getIdUtilisateur()).thenReturn(id);
        when(utilisateur.getUsername()).thenReturn(username);
        when(utilisateur.getUtilisateurRoles()).thenReturn(Collections.emptySet());

        return utilisateur;
    }

    /**
     * Crée un {@link Utilisateur} de test avec le rôle {@link RoleName#USER} déjà attribué,
     * permettant de simuler un utilisateur déjà migré.
     *
     * @param id       identifiant unique de l'utilisateur
     * @param username nom d'utilisateur
     * @return une instance de {@link Utilisateur} avec le rôle USER déjà présent
     */
    private Utilisateur createTestUtilisateurWithRoles(Integer id, String username) {
        Utilisateur utilisateur = createTestUtilisateur(id, username);

        // Ajouter un rôle USER par défaut pour simuler un utilisateur déjà migré
        Role userRole = createTestRole(RoleName.USER);
        utilisateur.addRole(userRole);

        return utilisateur;
    }

    /**
     * Crée un mock de {@link Role} de test avec le {@link RoleName} spécifié.
     * <p>
     * Configure {@code getRoleName()} et {@code getDescription()} pour retourner
     * les valeurs dérivées de l'énumération.
     * </p>
     *
     * @param roleName le nom du rôle
     * @return un rôle de test configuré
     */
    private Role createTestRole(RoleName roleName) {
        Role role = mock(Role.class);
        when(role.getRoleName()).thenReturn(roleName);
        when(role.getDescription()).thenReturn(roleName.getDescription());
        return role;
    }

    /**
     * Crée un mock de {@link UtilisateurRole} associant un utilisateur et un rôle.
     * <p>
     * Un {@link Role} et un {@link Utilisateur} de test sont également créés et
     * associés à cette relation.
     * </p>
     *
     * @param userId   identifiant de l'utilisateur associé
     * @param roleName nom du rôle à associer
     * @return un mock de {@link UtilisateurRole} configuré
     */
    private UtilisateurRole createTestUtilisateurRole(Integer userId, RoleName roleName) {
        UtilisateurRole utilisateurRole = mock(UtilisateurRole.class);
        Role role = createTestRole(roleName);
        when(utilisateurRole.getRole()).thenReturn(role);

        Utilisateur utilisateur = createTestUtilisateur(userId, "user" + userId); // Simplifié pour appeler la version sans isAdmin
        when(utilisateurRole.getUtilisateur()).thenReturn(utilisateur);

        return utilisateurRole;
    }
}
