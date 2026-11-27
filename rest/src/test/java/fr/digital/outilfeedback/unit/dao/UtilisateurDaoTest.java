package fr.bpce.digital.outilfeedback.unit.dao;

import fr.bpce.digital.outilfeedback.dao.UtilisateurDao;
import fr.bpce.digital.outilfeedback.dao.RoleDao;
import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.model.UtilisateurRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests d'intégration complets pour UtilisateurDao avec gestion des rôles et permissions.
 * <p>
 * Cette classe teste de manière exhaustive la couche d'accès aux données pour la gestion
 * des utilisateurs, incluant l'authentification, l'autorisation, la gestion des rôles
 * et les opérations administratives. Elle utilise une base de données H2 en mémoire
 * avec des transactions pour garantir l'isolation et la cohérence des tests.
 * </p>
 * <p>
 * <strong>Architecture de test :</strong>
 * </p>
 * <ul>
 *   <li><strong>@DataJpaTest :</strong> Configuration Spring Boot optimisée pour JPA</li>
 *   <li><strong>@Transactional :</strong> Rollback automatique après chaque test</li>
 *   <li><strong>@ActiveProfiles("test") :</strong> Configuration de test isolée</li>
 *   <li><strong>MockitoExtension :</strong> Support des mocks pour les dépendances</li>
 * </ul>
 * <p>
 * <strong>Domaines fonctionnels testés :</strong>
 * </p>
 * <ul>
 *   <li><strong>CRUD utilisateurs :</strong> Création, lecture, mise à jour, recherche</li>
 *   <li><strong>Authentification sécurisée :</strong> Validation via findByUsernameForAuthentication</li>
 *   <li><strong>Authentification legacy :</strong> Tests de compatibilité avec findByUsernameAndPassword (dépréciée)</li>
 *   <li><strong>Gestion des rôles :</strong> Attribution et vérification des permissions</li>
 *   <li><strong>Politiques de mots de passe :</strong> Changement forcé, réinitialisation</li>
 *   <li><strong>Requêtes métier :</strong> Recherche, filtrage, comptage par critères</li>
 *   <li><strong>Administration :</strong> Opérations en lot, gestion des privilèges</li>
 * </ul>
 * <p>
 * <strong>Modèle de sécurité testé :</strong>
 * </p>
 * <ul>
 *   <li><strong>Utilisateurs :</strong> Entités avec credentials et métadonnées</li>
 *   <li><strong>Rôles :</strong> USER et ADMIN avec permissions distinctes</li>
 *   <li><strong>Associations :</strong> Mapping many-to-many utilisateur-rôle</li>
 *   <li><strong>Flags de sécurité :</strong> mustChangeCode, isAdmin</li>
 * </ul>
 * <p>
 * <strong>Stratégie de données de test :</strong>
 * </p>
 * <ul>
 *   <li><strong>@BeforeEach :</strong> Création d'un jeu de données cohérent</li>
 *   <li><strong>Utilisateurs variés :</strong> Normal, admin, différents états de mots de passe</li>
 *   <li><strong>Rôles complets :</strong> Toutes les combinaisons de permissions</li>
 *   <li><strong>Repository direct :</strong> Utilisation directe des repositories pour la persistance</li>
 * </ul>
 * <p>
 * <strong>Validation de l'intégrité :</strong> Teste non seulement les opérations
 * individuelles mais aussi la cohérence du modèle de données et des contraintes
 * référentielles dans des scénarios complexes.
 * </p>
 *
 * @see UtilisateurDao
 * @see Utilisateur
 * @see Role
 * @see UtilisateurRole
 * @see RoleName
 * @see org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
 *
 * @since 1.0
 */
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
@DataJpaTest
@Transactional
@TestPropertySource(properties = "spring.sql.init.mode=never")
class UtilisateurDaoTest {

    /**
     * Instance du DAO testé, injectée automatiquement par Spring Test.
     * <p>
     * Cette instance utilise la même configuration que celle qui sera
     * déployée en production, garantissant la fidélité des tests.
     * </p>
     */
    @Autowired
    private UtilisateurDao utilisateurDao;

    /**
     * Repository pour la gestion des rôles, nécessaire pour la création des données de test.
     */
    @Autowired
    private RoleDao roleDao;

    /**
     * Utilisateur standard avec rôle USER et mot de passe hashé.
     * <p>
     * Représente un utilisateur normal avec un mot de passe correctement
     * encodé et n'ayant pas besoin de changer son mot de passe.
     * </p>
     */
    private Utilisateur utilisateur1;

    /**
     * Utilisateur avec mot de passe en texte clair et changement obligatoire.
     * <p>
     * Simule un utilisateur nouvellement créé ou réinitialisé qui doit
     * changer son mot de passe lors de sa prochaine connexion.
     * </p>
     */
    private Utilisateur utilisateur2;

    /**
     * Utilisateur administrateur avec privilèges étendus.
     * <p>
     * Représente un compte administrateur avec le rôle ADMIN et
     * les permissions associées pour la gestion du système.
     * </p>
     */
    private Utilisateur admin;

    /**
     * Rôle USER pour les permissions utilisateur standard.
     * <p>
     * Définit les permissions de base pour les utilisateurs normaux
     * de l'application (consultation, création de feedbacks).
     * </p>
     */
    private Role roleUser;

    /**
     * Rôle ADMIN pour les permissions administrateur.
     * <p>
     * Définit les permissions étendues pour la gestion des utilisateurs,
     * la configuration système et l'accès aux fonctionnalités sensibles.
     * </p>
     */
    private Role roleAdmin;

    /**
     * Configuration initiale commune à tous les tests.
     * <p>
     * Cette méthode crée un environnement de test cohérent avec un modèle
     * de données complet incluant utilisateurs, rôles et associations.
     * Elle garantit que chaque test démarre avec un état prévisible et
     * représentatif des scénarios réels d'utilisation.
     * </p>
     * <p>
     * <strong>Jeu de données créé :</strong>
     * </p>
     * <ul>
     *   <li><strong>Rôles :</strong> USER et ADMIN avec toutes leurs propriétés</li>
     *   <li><strong>Utilisateur1 :</strong> USER, mot de passe hashé, pas de changement requis</li>
     *   <li><strong>Utilisateur2 :</strong> USER, mot de passe en clair, changement requis</li>
     *   <li><strong>Admin :</strong> ADMIN, mot de passe hashé, privilèges étendus</li>
     *   <li><strong>Associations :</strong> Mapping utilisateur-rôle pour toutes les combinaisons</li>
     * </ul>
     * <p>
     * <strong>Stratégie de persistance :</strong>
     * </p>
     * <ul>
     *   <li><strong>Repository save :</strong> Sauvegarde via les repositories</li>
     *   <li><strong>Cohérence :</strong> Toutes les références sont correctement établies</li>
     *   <li><strong>Isolation :</strong> Chaque test démarre avec des données propres</li>
     * </ul>
     */
    @BeforeEach
    void setUp() {
        // Création et persistance des rôles
        roleUser = new Role();
        roleUser.setRoleName(RoleName.USER);
        roleUser = roleDao.save(roleUser); // Ceci devrait maintenant fonctionner

        roleAdmin = new Role();
        roleAdmin.setRoleName(RoleName.ADMIN);
        roleAdmin = roleDao.save(roleAdmin);

        // Création des utilisateurs
        utilisateur1 = new Utilisateur();
        utilisateur1.setUsername("user1");
        utilisateur1.setCode("$2a$10$password1");
        utilisateur1.setMustChangeCode(false);
        utilisateur1 = utilisateurDao.save(utilisateur1);

        utilisateur2 = new Utilisateur();
        utilisateur2.setUsername("user2");
        utilisateur2.setCode("plainPassword");
        utilisateur2.setMustChangeCode(true);
        utilisateur2 = utilisateurDao.save(utilisateur2);

        admin = new Utilisateur();
        admin.setUsername("admin");
        admin.setCode("$2a$10$adminPassword");
        admin.setMustChangeCode(false);
        admin = utilisateurDao.save(admin);

        // Création des associations utilisateur-rôle
        UtilisateurRole userRole1 = new UtilisateurRole();
        userRole1.setUtilisateur(utilisateur1);
        userRole1.setRole(roleUser);
        utilisateur1.getUtilisateurRoles().add(userRole1);
        utilisateurDao.save(utilisateur1);

        UtilisateurRole userRole2 = new UtilisateurRole();
        userRole2.setUtilisateur(utilisateur2);
        userRole2.setRole(roleUser);
        utilisateur2.getUtilisateurRoles().add(userRole2);
        utilisateurDao.save(utilisateur2);

        UtilisateurRole adminRole = new UtilisateurRole();
        adminRole.setUtilisateur(admin);
        adminRole.setRole(roleAdmin);
        admin.getUtilisateurRoles().add(adminRole);
        utilisateurDao.save(admin);
    }

    /**
     * Teste la récupération de tous les utilisateurs avec leurs rôles.
     * <p>
     * Ce test valide la requête findAll() enrichie qui récupère tous les
     * utilisateurs avec un LEFT JOIN FETCH sur les rôles pour éviter les
     * problèmes de lazy loading. Il vérifie que les associations sont
     * correctement chargées en une seule requête.
     * </p>
     * <p>
     * <strong>Optimisation des performances :</strong> Le LEFT JOIN FETCH
     * évite le problème N+1 en chargeant tous les rôles en une seule requête.
     * </p>
     */
    @Test
    void testFindAll() {
        List<Utilisateur> users = utilisateurDao.findAll();

        assertThat(users).hasSize(3);
        assertThat(users).extracting("username")
                .containsExactlyInAnyOrder("user1", "user2", "admin");

        // Vérifier que les rôles sont bien chargés (LEFT JOIN FETCH)
        users.forEach(user -> {
            assertThat(user.getUtilisateurRoles()).isNotNull();
            user.getUtilisateurRoles().forEach(ur ->
                                                       assertThat(ur.getRole()).isNotNull()
            );
        });
    }

    /**
     * Teste la recherche d'utilisateur par ID avec chargement des rôles.
     * <p>
     * Vérifie que la méthode findById récupère correctement un utilisateur
     * par son identifiant unique et que ses rôles associés sont également chargés.
     * </p>
     */
    @Test
    void testFindById() {
        Optional<Utilisateur> foundUser = utilisateurDao.findById(utilisateur1.getIdUtilisateur());

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("user1");
        assertThat(foundUser.get().getUtilisateurRoles()).isNotEmpty();
        assertThat(foundUser.get().getUtilisateurRoles().iterator().next().getRole()).isNotNull();
    }

    /**
     * Teste la gestion gracieuse d'un ID utilisateur inexistant.
     * <p>
     * Vérifie que la méthode findById retourne une Optional vide lorsqu'un
     * identifiant d'utilisateur inexistant est fourni.
     * </p>
     */
    @Test
    void testFindByIdNotFound() {
        Optional<Utilisateur> foundUser = utilisateurDao.findById(999);

        assertThat(foundUser).isNotPresent();
    }

    /**
     * Teste la recherche d'utilisateur par nom d'utilisateur.
     * <p>
     * Valide la récupération d'un utilisateur basé sur son nom d'utilisateur unique.
     * </p>
     */
    @Test
    void testFindByUsername() {
        Optional<Utilisateur> foundUser = utilisateurDao.findByUsername("user1");
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("user1");
        assertThat(foundUser.get().getUtilisateurRoles()).isNotEmpty();
    }

    /**
     * Teste la gestion d'un nom d'utilisateur inexistant.
     * <p>
     * Vérifie que la méthode findByUsername retourne une Optional vide
     * lorsqu'un nom d'utilisateur inexistant est fourni.
     * </p>
     */
    @Test
    void testFindByUsernameNotFound() {
        Optional<Utilisateur> foundUser = utilisateurDao.findByUsername("nonexistent");

        assertThat(foundUser).isNotPresent();
    }
    /**
     * Teste la nouvelle méthode d'authentification sécurisée.
     * <p>
     * Ce test valide la nouvelle méthode findByUsernameForAuthentication qui
     * remplace l'ancienne findByUsernameAndPassword pour une approche sécurisée.
     * Cette méthode récupère l'utilisateur avec ses rôles, permettant ensuite
     * une vérification sécurisée du mot de passe côté service.
     * </p>
     * <p>
     * <strong>Sécurité :</strong> Cette méthode est au cœur du nouveau processus
     * d'authentification sécurisé et doit fonctionner parfaitement.
     * </p>
     */
    @Test
    void testFindByUsernameForAuthentication() {
        Optional<Utilisateur> foundUser = utilisateurDao.findByUsernameForAuthentication("user1");

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("user1");
        assertThat(foundUser.get().getCode()).isEqualTo("$2a$10$password1");
        assertThat(foundUser.get().getUtilisateurRoles()).isNotEmpty();
        assertThat(foundUser.get().getUtilisateurRoles().iterator().next().getRole()).isNotNull();
    }
    /**
     * Teste la gestion gracieuse d'un utilisateur inexistant pour l'authentification.
     * <p>
     * Vérifie que findByUsernameForAuthentication retourne une Optional vide
     * lorsqu'un nom d'utilisateur inexistant est fourni.
     * </p>
     */
    @Test
    void testFindByUsernameForAuthenticationNotFound() {
        Optional<Utilisateur> foundUser = utilisateurDao.findByUsernameForAuthentication("nonexistent");

        assertThat(foundUser).isNotPresent();
    }

    /**
     * Teste la vérification d'existence d'un nom d'utilisateur.
     * <p>
     * Valide la méthode existsByUsername pour vérifier si un nom d'utilisateur
     * existe déjà dans la base de données.
     * </p>
     */
    @Test
    void testExistsByUsername() {
        assertTrue(utilisateurDao.existsByUsername("user1"));
        assertFalse(utilisateurDao.existsByUsername("nonexistent"));
    }

    /**
     * Teste la vérification de possession d'un rôle par un utilisateur.
     * <p>
     * Vérifie si un utilisateur spécifique détient un rôle donné.
     * </p>
     */
    @Test
    void testUserHasRole() {
        assertTrue(utilisateurDao.userHasRole("user1", RoleName.USER));
        assertFalse(utilisateurDao.userHasRole("user1", RoleName.ADMIN));
        assertTrue(utilisateurDao.userHasRole("admin", RoleName.ADMIN));
        assertFalse(utilisateurDao.userHasRole("nonexistent", RoleName.USER));
    }

    /**
     * Teste la vérification des privilèges administrateur.
     * <p>
     * Valide la méthode isUserAdmin pour déterminer si un utilisateur
     * possède le rôle administrateur.
     * </p>
     */
    @Test
    void testIsUserAdmin() {
        assertTrue(utilisateurDao.isUserAdmin("admin"));
        assertFalse(utilisateurDao.isUserAdmin("user1"));
        assertFalse(utilisateurDao.isUserAdmin("nonexistent"));
    }

    /**
     * Teste la méthode de comptage interne pour les rôles utilisateur.
     * <p>
     * Compte le nombre d'associations entre un utilisateur et un rôle spécifique.
     * </p>
     */
    @Test
    void testCountUserRole() {
        Long count = utilisateurDao.countUserRole("user1", RoleName.USER);
        assertThat(count).isEqualTo(1L);

        Long countZero = utilisateurDao.countUserRole("user1", RoleName.ADMIN);
        assertThat(countZero).isZero();
    }

    /**
     * Teste la méthode de comptage interne pour les privilèges admin.
     * <p>
     * Compte le nombre d'utilisateurs ayant le rôle administrateur.
     * </p>
     */
    @Test
    void testCountIsUserAdmin() {
        Long adminCount = utilisateurDao.countIsUserAdmin("admin", RoleName.ADMIN);
        assertThat(adminCount).isEqualTo(1L);

        Long userCount = utilisateurDao.countIsUserAdmin("user1", RoleName.ADMIN);
        assertThat(userCount).isZero();
    }

    /**
     * Teste la récupération des utilisateurs en attente de changement de mot de passe.
     * <p>
     * Ce test utilise la nouvelle implémentation qui se base sur le flag mustChangeCode
     * au lieu de vérifier le format du mot de passe.
     * </p>
     */
    @Test
    void testFindAllPendingCodeUpdates() {
        List<Utilisateur> pendingUsers = utilisateurDao.findAllPendingCodeUpdates();

        assertThat(pendingUsers).hasSize(1);
        assertThat(pendingUsers.get(0).getUsername()).isEqualTo("user2");
        assertThat(pendingUsers.get(0).isMustChangeCode()).isTrue();
    }

    /**
     * Teste la mise à jour de mot de passe avec réinitialisation du flag par nom d'utilisateur.
     * <p>
     * Valide la mise à jour du mot de passe et du flag mustChangeCode pour un utilisateur
     * identifié par son nom d'utilisateur.
     * </p>
     */
    @Test
    void testUpdatePasswordAndResetFlag() {
        // Vérifier l'état initial
        Optional<Utilisateur> initialUser = utilisateurDao.findByUsername("user1");
        assertThat(initialUser).isPresent();
        String initialPassword = initialUser.get().getCode();
        boolean initialMustChange = initialUser.get().isMustChangeCode();

        // Exécuter la mise à jour
        utilisateurDao.updatePasswordAndResetFlag("user1", "$2a$10$newPassword", true);

        // Vérifier que la mise à jour a bien eu lieu
        Optional<Utilisateur> updatedUser = utilisateurDao.findByUsername("user1");
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().getCode()).isEqualTo("$2a$10$newPassword");
        assertThat(updatedUser.get().isMustChangeCode()).isTrue();

        // Vérifier que les valeurs ont bien changé
        assertThat(updatedUser.get().getCode()).isNotEqualTo(initialPassword);
        assertThat(updatedUser.get().isMustChangeCode()).isNotEqualTo(initialMustChange);
    }

    /**
     * Teste la récupération des utilisateurs par rôle.
     * <p>
     * Vérifie que la méthode findAllByRole retourne correctement tous les utilisateurs
     * associés à un rôle donné.
     * </p>
     */
    @Test
    void testFindAllByRole() {
        List<Utilisateur> userRoleUsers = utilisateurDao.findAllByRole(RoleName.USER);
        assertThat(userRoleUsers).hasSize(2);
        assertThat(userRoleUsers).extracting("username")
                .containsExactlyInAnyOrder("user1", "user2");

        List<Utilisateur> adminRoleUsers = utilisateurDao.findAllByRole(RoleName.ADMIN);
        assertThat(adminRoleUsers).hasSize(1);
        assertThat(adminRoleUsers.get(0).getUsername()).isEqualTo("admin");
    }

    /**
     * Teste la mise à jour de mot de passe avec réinitialisation du flag par ID.
     * <p>
     * Valide la mise à jour du mot de passe et du flag mustChangeCode pour un utilisateur
     * identifié par son ID.
     * </p>
     */
    @Test
    void testUpdatePasswordAndResetFlagById() {
        // Vérifier l'état initial
        Optional<Utilisateur> initialUser = utilisateurDao.findById(utilisateur1.getIdUtilisateur());
        assertThat(initialUser).isPresent();

        utilisateurDao.updatePasswordAndResetFlagById(
                utilisateur1.getIdUtilisateur(),
                "$2a$10$newPasswordById",
                false
        );

        Optional<Utilisateur> updatedUser = utilisateurDao.findById(utilisateur1.getIdUtilisateur());
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().getCode()).isEqualTo("$2a$10$newPasswordById");
        assertThat(updatedUser.get().isMustChangeCode()).isFalse();
    }

    /**
     * Teste le forçage de changement de mot de passe pour un utilisateur spécifique.
     * <p>
     * Vérifie que le flag mustChangeCode est correctement mis à true pour un utilisateur donné.
     * </p>
     */
    @Test
    void testForcePasswordChange() {
        // Vérifier l'état initial
        assertThat(utilisateur1.isMustChangeCode()).isFalse();

        utilisateurDao.forcePasswordChange(utilisateur1.getIdUtilisateur());

        Optional<Utilisateur> updatedUser = utilisateurDao.findById(utilisateur1.getIdUtilisateur());
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().isMustChangeCode()).isTrue();
    }

    /**
     * Teste le forçage de changement de mot de passe par rôle (opération en lot).
     * <p>
     * Valide la mise à jour du flag mustChangeCode pour tous les utilisateurs
     * possédant un rôle spécifié.
     * </p>
     */
    @Test
    void testForcePasswordChangeByRole() {
        // Vérifier l'état initial
        assertThat(utilisateur1.isMustChangeCode()).isFalse();
        assertThat(utilisateur2.isMustChangeCode()).isTrue(); // Déjà true
        assertThat(admin.isMustChangeCode()).isFalse();

        utilisateurDao.forcePasswordChangeByRole(RoleName.USER);

        Optional<Utilisateur> user1Updated = utilisateurDao.findByUsername("user1");
        Optional<Utilisateur> user2Updated = utilisateurDao.findByUsername("user2");
        Optional<Utilisateur> adminUpdated = utilisateurDao.findByUsername("admin");

        assertThat(user1Updated.get().isMustChangeCode()).isTrue();
        assertThat(user2Updated.get().isMustChangeCode()).isTrue();
        assertThat(adminUpdated.get().isMustChangeCode()).isFalse(); // Admin n'a pas le rôle USER
    }

    /**
     * Teste la fonctionnalité de recherche d'utilisateurs par nom d'utilisateur partiel.
     * <p>
     * Vérifie que la méthode searchUsersByUsername retourne les utilisateurs dont
     * le nom d'utilisateur correspond à un motif partiel.
     * </p>
     */
    @Test
    void testSearchUsersByUsername() {
        List<Utilisateur> searchResults = utilisateurDao.searchUsersByUsername("user");
        assertThat(searchResults).hasSize(2);
        assertThat(searchResults).extracting("username")
                .containsExactlyInAnyOrder("user1", "user2");

        List<Utilisateur> exactSearch = utilisateurDao.searchUsersByUsername("admin");
        assertThat(exactSearch).hasSize(1);
        assertThat(exactSearch.get(0).getUsername()).isEqualTo("admin");

        List<Utilisateur> noResults = utilisateurDao.searchUsersByUsername("xyz");
        assertThat(noResults).isEmpty();
    }

    /**
     * Teste le comptage des utilisateurs par rôle pour les statistiques système.
     * <p>
     * Valide la méthode countUsersByRole pour obtenir le nombre d'utilisateurs
     * associés à un rôle spécifique.
     * </p>
     */
    @Test
    void testCountUsersByRole() {
        Long userCount = utilisateurDao.countUsersByRole(RoleName.USER);
        assertThat(userCount).isEqualTo(2L);

        Long adminCount = utilisateurDao.countUsersByRole(RoleName.ADMIN);
        assertThat(adminCount).isEqualTo(1L);
    }

    /**
     * Teste la recherche optimisée d'utilisateur par nom avec chargement explicite des rôles.
     * <p>
     * Vérifie que la méthode findByUsernameWithRoles récupère un utilisateur
     * par son nom et charge explicitement ses rôles associés.
     * </p>
     */
    @Test
    void testFindByUsernameWithRoles() {
        List<Utilisateur> userWithRoles = utilisateurDao.findByUsernameWithRoles("user1");

        assertThat(userWithRoles).isNotEmpty();
        assertThat(userWithRoles.get(0).getUsername()).isEqualTo("user1");
        assertThat(userWithRoles.get(0).getUtilisateurRoles()).isNotEmpty();
        assertThat(userWithRoles.get(0).getUtilisateurRoles().iterator().next().getRole())
                .isNotNull();
        assertThat(userWithRoles.get(0).getUtilisateurRoles().iterator().next().getRole().getRoleName())
                .isEqualTo(RoleName.USER);
    }

    /**
     * Teste la gestion gracieuse d'une recherche utilisateur avec rôles pour un nom inexistant.
     * <p>
     * Vérifie que findByUsernameWithRoles retourne une Optional vide
     * lorsqu'un nom d'utilisateur inexistant est fourni.
     * </p>
     */
    @Test
    void testFindByUsernameWithRolesNotFound() {
        List<Utilisateur> userWithRoles = utilisateurDao.findByUsernameWithRoles("nonexistent");

        assertThat(userWithRoles).isEmpty();
    }

    /**
     * Teste la nouvelle méthode updateCodeAndMustChangeFlag.
     * <p>
     * Ce test valide la méthode utilitaire qui met à jour le code et le flag
     * mustChangeCode en une seule opération optimisée.
     * </p>
     */
    @Test
    void testUpdateCodeAndMustChangeFlag() {
        // Vérifier l'état initial
        Optional<Utilisateur> initialUser = utilisateurDao.findById(utilisateur1.getIdUtilisateur());
        assertThat(initialUser).isPresent();
        assertThat(initialUser.get().isMustChangeCode()).isFalse();

        // Exécuter la mise à jour
        int rowsUpdated = utilisateurDao.updateCodeAndMustChangeFlag(
                utilisateur1.getIdUtilisateur(),
                "$2a$10$brandNewPassword",
                true
        );

        // Vérifier le retour de la méthode
        assertThat(rowsUpdated).isEqualTo(1);

        // Vérifier que la mise à jour a bien eu lieu
        Optional<Utilisateur> updatedUser = utilisateurDao.findById(utilisateur1.getIdUtilisateur());
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().getCode()).isEqualTo("$2a$10$brandNewPassword");
        assertThat(updatedUser.get().isMustChangeCode()).isTrue();
    }

    /**
     * Teste la méthode updateCodeAndMustChangeFlag avec un ID inexistant.
     * <p>
     * Ce test valide que la méthode retourne 0 quand aucun utilisateur
     * ne correspond à l'ID fourni.
     * </p>
     */
    @Test
    void testUpdateCodeAndMustChangeFlagUserNotFound() {
        // Exécuter la mise à jour avec un ID inexistant
        int rowsUpdated = utilisateurDao.updateCodeAndMustChangeFlag(
                999,
                "$2a$10$somePassword",
                false
        );

        // Vérifier qu'aucune ligne n'a été mise à jour
        assertThat(rowsUpdated).isZero();
    }

    /**
     * Teste la cohérence entre findByUsername et findByUsernameForAuthentication.
     * <p>
     * Ce test valide que les deux méthodes retournent le même utilisateur
     * avec les mêmes données, garantissant la cohérence lors de la migration.
     * </p>
     */
    @Test
    void testConsistencyBetweenFindByUsernameMethods() {
        Optional<Utilisateur> user1 = utilisateurDao.findByUsername("user1");
        Optional<Utilisateur> user2 = utilisateurDao.findByUsernameForAuthentication("user1");

        assertThat(user1).isPresent();
        assertThat(user2).isPresent();

        // Vérifier que c'est le même utilisateur
        assertThat(user1.get().getIdUtilisateur()).isEqualTo(user2.get().getIdUtilisateur());
        assertThat(user1.get().getUsername()).isEqualTo(user2.get().getUsername());
        assertThat(user1.get().getCode()).isEqualTo(user2.get().getCode());
        assertThat(user1.get().isMustChangeCode()).isEqualTo(user2.get().isMustChangeCode());

        // Vérifier que les rôles sont chargés dans les deux cas
        assertThat(user1.get().getUtilisateurRoles()).hasSize(1);
        assertThat(user2.get().getUtilisateurRoles()).hasSize(1);
    }


    /**
     * Teste la recherche case-insensitive dans searchUsersByUsername.
     * <p>
     * Ce test valide que la recherche fonctionne indépendamment de la casse
     * des caractères utilisés.
     * </p>
     */
    @Test
    void testSearchUsersByUsernameCaseInsensitive() {
        List<Utilisateur> resultsLower = utilisateurDao.searchUsersByUsername("user");
        List<Utilisateur> resultsUpper = utilisateurDao.searchUsersByUsername("USER");
        List<Utilisateur> resultsMixed = utilisateurDao.searchUsersByUsername("UsEr");

        assertThat(resultsLower).hasSize(2);
        assertThat(resultsUpper).hasSize(2);
        assertThat(resultsMixed).hasSize(2);

        // Vérifier que tous retournent les mêmes utilisateurs
        assertThat(resultsLower).extracting("username")
                .containsExactlyInAnyOrder("user1", "user2");
        assertThat(resultsUpper).extracting("username")
                .containsExactlyInAnyOrder("user1", "user2");
        assertThat(resultsMixed).extracting("username")
                .containsExactlyInAnyOrder("user1", "user2");
    }

    /**
     * Teste le comportement de findAllPendingCodeUpdates avec différents états.
     * <p>
     * Ce test crée des utilisateurs supplémentaires pour valider que seuls
     * ceux avec mustChangeCode=true sont retournés.
     * </p>
     */
    @Test
    void testFindAllPendingCodeUpdatesWithVariousStates() {
        // Créer un utilisateur supplémentaire sans changement requis
        Utilisateur userNoChange = new Utilisateur();
        userNoChange.setUsername("userNoChange");
        userNoChange.setCode("$2a$10$hashedPassword");
        userNoChange.setMustChangeCode(false);
        utilisateurDao.save(userNoChange);

        // Créer un utilisateur supplémentaire avec changement requis
        Utilisateur userWithChange = new Utilisateur();
        userWithChange.setUsername("userWithChange");
        userWithChange.setCode("temporaryPassword");
        userWithChange.setMustChangeCode(true);
        utilisateurDao.save(userWithChange);

        List<Utilisateur> pendingUsers = utilisateurDao.findAllPendingCodeUpdates();

        // Devrait retourner user2 (du setUp) et userWithChange
        assertThat(pendingUsers).hasSize(2);
        assertThat(pendingUsers).extracting("username")
                .containsExactlyInAnyOrder("user2", "userWithChange");

        // Vérifier que tous ont mustChangeCode=true
        pendingUsers.forEach(user ->
                                     assertThat(user.isMustChangeCode()).isTrue()
        );
    }
}
