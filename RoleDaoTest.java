package fr.bpce.digital.outilfeedback.unit.dao;

import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.dao.RoleDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires de la couche d'accès aux données {@link RoleDao}.
 *
 * <p>Valide les opérations CRUD héritées de {@link org.springframework.data.jpa.repository.JpaRepository}
 * ainsi que les méthodes de recherche personnalisées exposées par {@link RoleDao} :
 * recherche unitaire par nom ({@link RoleDao#findByRoleName}),
 * recherche par liste ({@link RoleDao#findByRoleNameIn})
 * et vérification d'existence ({@link RoleDao#existsByRoleName}).</p>
 *
 * <p><strong>Infrastructure de test :</strong></p>
 * <ul>
 *   <li>{@link org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest @DataJpaTest} —
 *       charge uniquement le contexte JPA et applique un rollback automatique après chaque test</li>
 *   <li>{@link org.springframework.boot.jpa.test.autoconfigure.TestEntityManager @TestEntityManager} —
 *       permet la persistance directe d'entités sans passer par le DAO testé</li>
 *   <li>{@link org.springframework.test.context.ActiveProfiles @ActiveProfiles("test")} —
 *       active le profil {@code test} pour isoler la configuration de la base de données</li>
 *   <li>{@link org.junit.jupiter.api.TestMethodOrder @TestMethodOrder(DisplayName)} —
 *       ordonne l'exécution des tests selon leur {@link org.junit.jupiter.api.DisplayName}</li>
 * </ul>
 *
 * <p><strong>Jeu de données commun :</strong> deux rôles ({@link RoleName#ADMIN} et
 * {@link RoleName#USER}) sont insérés avant chaque test via {@link #setUp()},
 * puis supprimés par le rollback automatique de {@code @DataJpaTest}.</p>
 *
 * @see RoleDao
 * @see Role
 * @see RoleName
 * @since 1.0
 */
@DataJpaTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.DisplayName.class)
@DisplayName("Tests unitaires pour RoleDao")
@TestPropertySource(properties = "spring.sql.init.mode=never")
class RoleDaoTest {

    @Autowired
    private TestEntityManager entityManager;

    /**
     * Repository testé — injecté par {@code @DataJpaTest} depuis le contexte JPA de test.
     */
    @Autowired
    private RoleDao roleDao;

    /**
     * Rôle {@link RoleName#ADMIN} persisté par {@link #setUp()} avant chaque test.
     * Référence mise à jour après {@code persistAndFlush} pour disposer de l'identifiant généré.
     */
    private Role adminRole;

    /**
     * Rôle {@link RoleName#USER} persisté par {@link #setUp()} avant chaque test.
     * Référence mise à jour après {@code persistAndFlush} pour disposer de l'identifiant généré.
     */
    private Role userRole;

    /**
     * Initialise le jeu de données commun avant chaque test.
     *
     * <p><strong>Nettoyage :</strong> Supprime tous les rôles éventuellement présents
     * via une requête JPQL {@code DELETE FROM Role}, puis vide le cache de premier niveau
     * ({@code flush/clear}) pour garantir un état initial propre. L'exception est silencieusement
     * ignorée si la table n'existe pas encore au premier démarrage.</p>
     *
     * <p><strong>Persistance :</strong> Crée et persiste deux rôles via {@code persistAndFlush},
     * ce qui force l'écriture immédiate en base et peuple les identifiants générés :</p>
     * <ul>
     *   <li>{@link #adminRole} — {@link RoleName#ADMIN}, sans description</li>
     *   <li>{@link #userRole} — {@link RoleName#USER}, sans description</li>
     * </ul>
     * <p>Le rollback automatique de {@code @DataJpaTest} garantit l'isolation entre les tests.</p>
     */
    @BeforeEach
    void setUp() {
        // Nettoyage explicite de la base avant chaque test
        try {
            entityManager.getEntityManager()
                    .createQuery("DELETE FROM Role")
                    .executeUpdate();
            entityManager.flush();
            entityManager.clear();
        } catch (Exception e) {
            // Ignore si la table n'existe pas encore
        }

        // Création des rôles de test
        adminRole = new Role();
        adminRole.setRoleName(RoleName.ADMIN);

        userRole = new Role();
        userRole.setRoleName(RoleName.USER);

        // Persistance des entités de test
        adminRole = entityManager.persistAndFlush(adminRole);
        userRole = entityManager.persistAndFlush(userRole);
    }

    /**
     * Teste que {@link RoleDao#findByRoleName(RoleName)} retourne un {@link Optional} non vide
     * lorsque le rôle recherché existe en base.
     *
     * <p><strong>Arrange :</strong> {@link RoleName#ADMIN} est disponible grâce à {@link #setUp()}.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Présence :</strong> L'{@link Optional} retourné est non vide ({@code isPresent()})</li>
     *   <li><strong>Contenu :</strong> Le {@link RoleName} de l'entité retournée correspond
     *       exactement à {@link RoleName#ADMIN}</li>
     * </ul>
     */
    @Test
    @DisplayName("01 - findByRoleName devrait retourner un rôle existant")
    @Rollback
    void testFindByRoleName_WhenRoleExists_ShouldReturnRole() {
        // Given - Un nom de rôle existant
        RoleName roleName = RoleName.ADMIN;

        // When - Recherche du rôle par son nom
        Optional<Role> result = roleDao.findByRoleName(roleName);

        // Then - Vérification que le rôle est trouvé
        assertThat(result).isPresent();
        assertThat(result.get().getRoleName()).isEqualTo(roleName);
    }

    /**
     * Teste que {@link RoleDao#findByRoleName(RoleName)} retourne {@link Optional#empty()}
     * lorsque le rôle recherché n'existe pas en base.
     *
     * <p><strong>Arrange :</strong> {@link #adminRole} est supprimé via {@link RoleDao#delete}
     * pour simuler l'absence du rôle {@link RoleName#ADMIN}.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Absence :</strong> L'{@link Optional} retourné est vide ({@code isEmpty()})</li>
     * </ul>
     */
    @Test
    @DisplayName("02 - findByRoleName devrait retourner Optional.empty() pour un rôle inexistant")
    @Rollback
    void testFindByRoleName_WhenRoleDoesNotExist_ShouldReturnEmpty() {
        // Given - On supprime le rôle ADMIN pour simuler son absence
        roleDao.delete(adminRole);

        RoleName nonExistentRoleName = RoleName.ADMIN;

        // When - Recherche du rôle inexistant
        Optional<Role> result = roleDao.findByRoleName(nonExistentRoleName);

        // Then - Vérification que l'Optional est vide
        assertThat(result).isEmpty();
    }

    /**
     * Teste que {@link RoleDao#findByRoleNameIn(List)} retourne tous les rôles
     * correspondant aux noms fournis lorsqu'ils existent tous en base.
     *
     * <p><strong>Arrange :</strong> {@link RoleName#ADMIN} et {@link RoleName#USER}
     * sont disponibles grâce à {@link #setUp()}.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Taille :</strong> La liste retournée contient exactement 2 éléments</li>
     *   <li><strong>Contenu :</strong> Les deux {@link RoleName} ({@code ADMIN} et {@code USER})
     *       sont présents, sans contrainte d'ordre ({@code containsExactlyInAnyOrder})</li>
     * </ul>
     */
    @Test
    @DisplayName("03 - findByRoleNameIn devrait retourner tous les rôles correspondants")
    @Rollback
    void testFindByRoleNameIn_WhenRolesExist_ShouldReturnMatchingRoles() {
        // Given - Une liste de noms de rôles existants
        List<RoleName> roleNames = Arrays.asList(RoleName.ADMIN, RoleName.USER);

        // When - Recherche des rôles par leurs noms
        List<Role> result = roleDao.findByRoleNameIn(roleNames);

        // Then - Vérification que tous les rôles sont trouvés
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(Role::getRoleName)
                .containsExactlyInAnyOrder(RoleName.ADMIN, RoleName.USER);
    }

    /**
     * Teste que {@link RoleDao#findByRoleNameIn(List)} retourne une liste vide
     * lorsque la liste de noms fournie en entrée est vide.
     *
     * <p><strong>Arrange :</strong> Une liste vide ({@code Arrays.asList()}) est passée
     * en paramètre ; aucune modification du jeu de données du {@link #setUp()} n'est nécessaire.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Liste vide :</strong> La liste retournée ne contient aucun élément ({@code isEmpty()})</li>
     * </ul>
     *
     * <p><strong>Cas limite :</strong> Valide que la clause JPQL {@code IN} avec une collection
     * vide ne lève pas d'exception et retourne un résultat cohérent.</p>
     */
    @Test
    @DisplayName("04 - findByRoleNameIn devrait retourner une liste vide pour une liste vide")
    @Rollback
    void testFindByRoleNameIn_WhenEmptyList_ShouldReturnEmptyList() {
        // Given - Une liste vide de noms de rôles
        List<RoleName> emptyRoleNames = Arrays.asList();

        // When - Recherche avec une liste vide
        List<Role> result = roleDao.findByRoleNameIn(emptyRoleNames);

        // Then - Vérification que la liste retournée est vide
        assertThat(result).isEmpty();
    }

    /**
     * Teste que {@link RoleDao#findByRoleNameIn(List)} retourne uniquement les rôles
     * effectivement présents en base lorsque la liste d'entrée contient des noms inexistants.
     *
     * <p><strong>Arrange :</strong> {@link #userRole} ({@link RoleName#USER}) est supprimé
     * via {@link RoleDao#delete} ; la liste passée contient néanmoins {@code ADMIN} et {@code USER}.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Taille :</strong> Un seul rôle est retourné (le {@link RoleName#ADMIN} restant)</li>
     *   <li><strong>Contenu :</strong> L'unique élément porte bien le nom {@link RoleName#ADMIN}</li>
     * </ul>
     *
     * <p><strong>Cas limite :</strong> Valide que la requête filtre silencieusement
     * les noms sans correspondance, sans lever d'exception.</p>
     */
    @Test
    @DisplayName("05 - findByRoleNameIn devrait retourner seulement les rôles existants")
    @Rollback
    void testFindByRoleNameIn_WhenSomeRolesExist_ShouldReturnOnlyExistingRoles() {
        // Given - Suppression du rôle USER pour simuler son absence
        roleDao.delete(userRole);

        // Créer une liste avec un rôle existant (ADMIN) et un rôle inexistant (USER supprimé)
        List<RoleName> roleNames = Arrays.asList(RoleName.ADMIN, RoleName.USER);

        // When - Recherche incluant un rôle inexistant (supprimé)
        List<Role> result = roleDao.findByRoleNameIn(roleNames);

        // Then - Vérification que seul le rôle existant est retourné
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRoleName()).isEqualTo(RoleName.ADMIN);
    }

    /**
     * Teste que {@link RoleDao#existsByRoleName(RoleName)} retourne {@code true}
     * lorsque le rôle spécifié existe en base.
     *
     * <p><strong>Arrange :</strong> {@link RoleName#USER} est disponible grâce à {@link #setUp()}.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Existence confirmée :</strong> Le résultat booléen est {@code true}</li>
     * </ul>
     *
     * <p><strong>Remarque :</strong> {@code existsByRoleName} n'effectue pas de chargement
     * de l'entité ; seule une vérification d'existence est réalisée en base.</p>
     */
    @Test
    @DisplayName("06 - existsByRoleName devrait retourner true pour un rôle existant")
    @Rollback
    void testExistsByRoleName_WhenRoleExists_ShouldReturnTrue() {
        // Given - Un nom de rôle existant
        RoleName roleName = RoleName.USER;

        // When - Vérification de l'existence du rôle
        boolean result = roleDao.existsByRoleName(roleName);

        // Then - Vérification que le rôle existe
        assertThat(result).isTrue();
    }

    /**
     * Teste que {@link RoleDao#existsByRoleName(RoleName)} retourne {@code false}
     * lorsque le rôle spécifié n'existe pas en base.
     *
     * <p><strong>Arrange :</strong> {@link #userRole} ({@link RoleName#USER}) est supprimé
     * via {@link RoleDao#delete} pour simuler son absence.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Absence confirmée :</strong> Le résultat booléen est {@code false}</li>
     * </ul>
     */
    @Test
    @DisplayName("07 - existsByRoleName devrait retourner false pour un rôle inexistant")
    @Rollback
    void testExistsByRoleName_WhenRoleDoesNotExist_ShouldReturnFalse() {
        // Given - Suppression du rôle USER pour simuler son absence
        roleDao.delete(userRole);

        RoleName nonExistentRoleName = RoleName.USER;

        // When - Vérification de l'existence du rôle supprimé
        boolean result = roleDao.existsByRoleName(nonExistentRoleName);

        // Then - Vérification que le rôle n'existe pas
        assertThat(result).isFalse();
    }

    /**
     * Teste les opérations CRUD héritées de {@link org.springframework.data.jpa.repository.JpaRepository}
     * sur l'entité {@link Role}.
     *
     * <p><strong>Arrange :</strong> Utilise {@link #userRole} persisté par {@link #setUp()}
     * comme point de départ ; aucun rôle supplémentaire n'est créé afin de respecter
     * la contrainte d'unicité sur {@code roleName}.</p>
     *
     * <p><strong>Séquence d'opérations validées :</strong></p>
     * <ol>
     *   <li><strong>Read ({@code findById}) :</strong> L'entité est retrouvée par son identifiant
     *       et son {@link RoleName} correspond à {@link RoleName#USER}</li>
     *   <li><strong>Update ({@code save}) :</strong> La description est modifiée et sauvegardée ;
     *       l'identifiant reste inchangé et la valeur est persistée en base
     *       (vérifiée par un second {@code findById})</li>
     *   <li><strong>Read all ({@code findAll}) :</strong> Le nombre total de rôles
     *       reste identique après la mise à jour</li>
     *   <li><strong>Delete ({@code delete}) :</strong> L'entité est supprimée ;
     *       un {@code findById} ultérieur retourne {@link Optional#empty()}
     *       et le comptage total diminue de 1</li>
     * </ol>
     */
    @Test
    @DisplayName("08 - Les opérations CRUD de base devraient fonctionner correctement")
    @Rollback
    void testBasicCrudOperations_ShouldWorkCorrectly() {
        // Given - Test avec modification d'un rôle existant au lieu d'en créer un nouveau
        Integer originalCount = roleDao.findAll().size();

        // Test de la lecture d'un rôle existant
        Optional<Role> existingRole = roleDao.findById(userRole.getIdRole());
        assertThat(existingRole).isPresent();
        assertThat(existingRole.get().getRoleName()).isEqualTo(RoleName.USER);

        // Test de modification de la description
        Role roleToUpdate = existingRole.get();
        String newDescription = "Description modifiée pour test";
        roleToUpdate.setDescription(newDescription);

        // When & Then - Test de la sauvegarde (mise à jour)
        Role updatedRole = roleDao.save(roleToUpdate);
        assertThat(updatedRole.getIdRole()).isEqualTo(userRole.getIdRole());
        assertThat(updatedRole.getRoleName()).isEqualTo(RoleName.USER);
        assertThat(updatedRole.getDescription()).isEqualTo(newDescription);

        // Vérification que la mise à jour a bien eu lieu en base
        Optional<Role> reloadedRole = roleDao.findById(userRole.getIdRole());
        assertThat(reloadedRole).isPresent();
        assertThat(reloadedRole.get().getDescription()).isEqualTo(newDescription);

        // Test de la liste complète (devrait rester identique)
        List<Role> allRoles = roleDao.findAll();
        assertThat(allRoles).hasSize(originalCount); // Pas de changement du nombre

        // Test de la suppression
        roleDao.delete(updatedRole);
        Optional<Role> deletedRole = roleDao.findById(userRole.getIdRole());
        assertThat(deletedRole).isEmpty();

        // Vérification que le nombre de rôles a diminué
        List<Role> finalRoles = roleDao.findAll();
        assertThat(finalRoles).hasSize(originalCount - 1);
    }

    /**
     * Teste la cohérence croisée des résultats entre les différentes méthodes de {@link RoleDao}.
     *
     * <p><strong>Arrange :</strong> Jeu de données fourni exclusivement par {@link #setUp()} —
     * exactement 2 rôles ({@link RoleName#ADMIN} et {@link RoleName#USER}) sont présents.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Comptage initial :</strong> {@link RoleDao#count()} retourne {@code 2}</li>
     *   <li><strong>Cohérence individuelle :</strong> Pour chaque rôle retourné par {@code findAll()},
     *       {@link RoleDao#existsByRoleName} retourne {@code true} et
     *       {@link RoleDao#findByRoleName} retourne un {@link Optional} non vide</li>
     *   <li><strong>Cohérence de liste :</strong> {@link RoleDao#findByRoleNameIn} avec
     *       {@code [ADMIN, USER]} retourne le même nombre d'éléments que {@code findAll()}</li>
     * </ul>
     */
    @Test
    @DisplayName("09 - La cohérence des données devrait être maintenue")
    @Rollback
    void testDataConsistency_ShouldBePreserved() {
        // Given - État initial connu (seulement ADMIN et USER)
        long initialCount = roleDao.count();
        assertThat(initialCount).isEqualTo(2);

        // When - Vérification de cohérence entre les méthodes
        List<Role> allRoles = roleDao.findAll();

        // Then - Vérification que chaque rôle trouvé par findAll existe aussi individuellement
        for (Role role : allRoles) {
            assertThat(roleDao.existsByRoleName(role.getRoleName())).isTrue();
            assertThat(roleDao.findByRoleName(role.getRoleName())).isPresent();
        }

        // Vérification que findByRoleNameIn retourne le même nombre d'éléments
        List<RoleName> allRoleNames = Arrays.asList(RoleName.ADMIN, RoleName.USER);
        List<Role> rolesByNames = roleDao.findByRoleNameIn(allRoleNames);
        assertThat(rolesByNames).hasSameSizeAs(allRoles);
    }
}
