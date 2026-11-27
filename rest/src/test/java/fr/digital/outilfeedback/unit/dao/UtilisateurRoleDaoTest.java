package fr.digital.outilfeedback.unit.dao;

import fr.digital.outilfeedback.dao.UtilisateurRoleDao;
import fr.digital.outilfeedback.model.Role;
import fr.digital.outilfeedback.model.Utilisateur;
import fr.digital.outilfeedback.model.UtilisateurRole;
import fr.digital.outilfeedback.model.RoleName;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires de la couche d'accès aux données {@link UtilisateurRoleDao}.
 *
 * <p>Valide les opérations CRUD héritées de {@link org.springframework.data.jpa.repository.JpaRepository}
 * ainsi que les méthodes personnalisées exposées par {@link UtilisateurRoleDao} :</p>
 * <ul>
 *   <li>Recherche des associations par identifiant d'utilisateur
 *       ({@link UtilisateurRoleDao#findByUtilisateurIdUtilisateur})</li>
 *   <li>Recherche des associations par nom de rôle
 *       ({@link UtilisateurRoleDao#findByRole_RoleName})</li>
 *   <li>Suppression ciblée d'une association
 *       ({@link UtilisateurRoleDao#deleteByUtilisateurIdUtilisateurAndRoleRoleName})</li>
 *   <li>Vérification d'existence d'une association
 *       ({@link UtilisateurRoleDao#existsByUtilisateurIdUtilisateurAndRoleRoleName})</li>
 * </ul>
 *
 * <p><strong>Infrastructure de test :</strong></p>
 * <ul>
 *   <li>{@link org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest @DataJpaTest} —
 *       charge uniquement le contexte JPA et applique un rollback automatique après chaque test</li>
 *   <li>{@link org.springframework.boot.jpa.test.autoconfigure.TestEntityManager @TestEntityManager} —
 *       permet la persistance directe des entités ({@link Utilisateur}, {@link Role},
 *       {@link UtilisateurRole}) sans passer par le DAO testé</li>
 *   <li>{@link org.springframework.test.context.ActiveProfiles @ActiveProfiles("test")} —
 *       active le profil {@code test} pour isoler la configuration de la base de données</li>
 * </ul>
 *
 * <p><strong>Stratégie de données :</strong> chaque test construit son propre jeu de données
 * via les méthodes utilitaires {@link #createUtilisateur}, {@link #createRole} et
 * {@link #createUtilisateurRole}, puis persiste les entités avec {@code persistAndFlush}
 * avant d'invoquer le DAO. Le rollback automatique garantit l'isolation entre les tests.</p>
 *
 * <p><strong>Cas limites couverts :</strong> utilisateur sans rôle, rôle sans utilisateur,
 * identifiant inexistant ({@code 999}), rôle non attribué — pour chaque méthode testée.</p>
 *
 * @see UtilisateurRoleDao
 * @see UtilisateurRole
 * @see Utilisateur
 * @see Role
 * @see RoleName
 * @since 1.0
 */
@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.sql.init.mode=never")
class UtilisateurRoleDaoTest {

    /**
     * Gestionnaire d'entités de test — permet la persistance directe sans passer par le DAO testé.
     * Injecté par {@code @DataJpaTest} depuis le contexte JPA de test.
     */
    @Autowired
    private TestEntityManager entityManager;

    /**
     * Repository testé — injecté par {@code @DataJpaTest} depuis le contexte JPA de test.
     */
    @Autowired
    private UtilisateurRoleDao utilisateurRoleDao;

    // --------------- Méthodes d'aide pour la création de données de test ---------------

    /**
     * Construit une instance {@link Utilisateur} non persistée avec le nom d'utilisateur
     * et le code fournis.
     *
     * <p>L'entité retournée n'est pas encore gérée par le contexte de persistance ;
     * elle doit être passée à {@code entityManager.persistAndFlush()} avant utilisation
     * dans les assertions.</p>
     *
     * @param username le nom d'utilisateur à affecter
     * @param password le code (mot de passe) à affecter
     * @return une nouvelle instance {@link Utilisateur} non persistée
     */
    private Utilisateur createUtilisateur(String username, String password) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(username); // Assumant que le nom de la propriété est 'identifiant'
        utilisateur.setCode(password);
        return utilisateur;
    }

    /**
     * Construit une instance {@link Role} non persistée avec le nom et la description fournis.
     *
     * <p>L'entité retournée n'est pas encore gérée par le contexte de persistance ;
     * elle doit être passée à {@code entityManager.persistAndFlush()} avant utilisation
     * dans les assertions.</p>
     *
     * @param roleName    le {@link RoleName} à affecter au rôle
     * @param description la description des permissions associées au rôle
     * @return une nouvelle instance {@link Role} non persistée
     */
    private Role createRole(RoleName roleName, String description) {
        Role role = new Role();
        role.setRoleName(roleName);
        role.setDescription(description);
        return role;
    }

    /**
     * Construit une instance {@link UtilisateurRole} non persistée reliant
     * l'{@link Utilisateur} et le {@link Role} fournis.
     *
     * <p>Les deux entités passées en paramètre doivent déjà être persistées
     * (via {@code persistAndFlush}) afin que leurs identifiants soient disponibles
     * pour la clé étrangère de la table de jointure.</p>
     *
     * @param utilisateur l'{@link Utilisateur} déjà persisté à associer
     * @param role        le {@link Role} déjà persisté à associer
     * @return une nouvelle instance {@link UtilisateurRole} non persistée
     */
    private UtilisateurRole createUtilisateurRole(Utilisateur utilisateur, Role role) {
        UtilisateurRole ur = new UtilisateurRole();
        ur.setUtilisateur(utilisateur);
        ur.setRole(role);
        return ur;
    }

    // --------------- Tests pour la méthode findByUtilisateur_IdUtilisateur ---------------

    /**
     * Teste que {@link UtilisateurRoleDao#findByUtilisateurIdUtilisateur(Integer)} retourne
     * toutes les associations d'un utilisateur lorsqu'il possède plusieurs rôles.
     *
     * <p><strong>Arrange :</strong> Deux utilisateurs et deux rôles ({@link RoleName#ADMIN},
     * {@link RoleName#USER}) sont persistés. Trois associations sont créées :
     * {@code utilisateur1 → ADMIN}, {@code utilisateur1 → USER}, {@code utilisateur2 → USER}.</p>
     *
     * <p><strong>Validations sur le résultat pour {@code utilisateur1} :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Taille :</strong> Exactement 2 associations</li>
     *   <li><strong>Rôles :</strong> {@code ADMIN} et {@code USER} présents,
     *       sans contrainte d'ordre ({@code containsExactlyInAnyOrder})</li>
     * </ul>
     */
    @Test
    @DisplayName("DOIT retourner tous les rôles d'un utilisateur lorsqu'il en a plusieurs")
    void findByUtilisateurIdUtilisateur_WhenUserHasMultipleRoles_ShouldReturnAllRoles() {
        // --- Préparation des données ---

        // 1. Créez les entités sans les persister immédiatement.
        Utilisateur utilisateur1 = createUtilisateur("jean.dupont", "password123");
        Utilisateur utilisateur2 = createUtilisateur("sophie.martin", "password456");
        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");
        Role roleUser = createRole(RoleName.USER, "Utilisateur");

        // 2. Persistez toutes les entités de base (Utilisateur et Role).
        // Utilisez persistAndFlush() pour s'assurer qu'ils sont sauvegardés et que les IDs sont générés.
        Utilisateur persistedUtilisateur1 = entityManager.persistAndFlush(utilisateur1);
        Utilisateur persistedUtilisateur2 = entityManager.persistAndFlush(utilisateur2);
        Role persistedRoleAdmin = entityManager.persistAndFlush(roleAdmin);
        Role persistedRoleUser = entityManager.persistAndFlush(roleUser);

        // 3. Créez les associations UtilisateurRole en utilisant les entités persistées.
        UtilisateurRole ur1 = createUtilisateurRole(persistedUtilisateur1, persistedRoleAdmin);
        UtilisateurRole ur2 = createUtilisateurRole(persistedUtilisateur1, persistedRoleUser);
        UtilisateurRole ur3 = createUtilisateurRole(persistedUtilisateur2, persistedRoleUser);

        // 4. Persistez les associations.
        entityManager.persist(ur1);
        entityManager.persist(ur2);
        entityManager.persist(ur3);

        // 5. Flush pour s'assurer que tout est synchronisé avant la lecture.
        // C'est souvent suffisant, mais un flush() supplémentaire ici peut aider à cerner les problèmes d'ID.
        entityManager.flush();

        // --- Exécution ---
        // Utilisez l'ID de l'utilisateur persisté.
        List<UtilisateurRole> rolesUtilisateur1 = utilisateurRoleDao.findByUtilisateurIdUtilisateur(persistedUtilisateur1.getIdUtilisateur());

        // --- Vérification ---
        assertThat(rolesUtilisateur1).isNotNull().hasSize(2);
        assertThat(rolesUtilisateur1)
                .extracting(UtilisateurRole::getRole)
                .extracting(Role::getRoleName)
                .containsExactlyInAnyOrder(RoleName.ADMIN, RoleName.USER);
    }

    /**
     * Teste que {@link UtilisateurRoleDao#findByUtilisateurIdUtilisateur(Integer)} retourne
     * une liste vide lorsque l'utilisateur ciblé n'a aucune association de rôle.
     *
     * <p><strong>Arrange :</strong> Deux utilisateurs sont persistés ; seul
     * {@code utilisateurAvecRole} reçoit une association {@link RoleName#USER}.
     * {@code utilisateurSansRole} n'a aucune association.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Liste vide :</strong> Aucune association pour {@code utilisateurSansRole}</li>
     * </ul>
     *
     * <p><strong>Isolation :</strong> Valide que les associations d'un autre utilisateur
     * ne contaminent pas le résultat.</p>
     */
    @Test
    @DisplayName("DOIT retourner une liste vide lorsqu'un utilisateur n'a aucun rôle")
    void findByUtilisateurIdUtilisateur_WhenUserHasNoRolesShouldReturnEmptyList() {
        // Préparation des données
        Utilisateur utilisateurSansRole = createUtilisateur("pierre.dubois", "password789");
        Utilisateur utilisateurAvecRole = createUtilisateur("anne.petit", "password101");
        Role roleUser = createRole(RoleName.USER, "Utilisateur");

        utilisateurSansRole = entityManager.persistAndFlush(utilisateurSansRole);
        utilisateurAvecRole = entityManager.persistAndFlush(utilisateurAvecRole);
        roleUser = entityManager.persistAndFlush(roleUser);

        UtilisateurRole ur = createUtilisateurRole(utilisateurAvecRole, roleUser);
        entityManager.persistAndFlush(ur);

        // Exécution de la méthode à tester sur un utilisateur qui n'a pas d'association
        List<UtilisateurRole> rolesUtilisateurSansRole = utilisateurRoleDao.findByUtilisateurIdUtilisateur(utilisateurSansRole.getIdUtilisateur());

        // Vérification des résultats
        assertThat(rolesUtilisateurSansRole).isNotNull().isEmpty();
    }

    /**
     * Teste que {@link UtilisateurRoleDao#findByUtilisateurIdUtilisateur(Integer)} retourne
     * une liste vide lorsque l'identifiant fourni ne correspond à aucun utilisateur.
     *
     * <p><strong>Arrange :</strong> Aucune donnée n'est persistée ; l'identifiant
     * {@code 999} est utilisé comme valeur sentinelle garantissant l'absence de correspondance.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Liste vide :</strong> Aucune association pour un identifiant inexistant</li>
     * </ul>
     *
     * <p><strong>Cas limite :</strong> Valide que la méthode ne lève pas d'exception
     * pour un identifiant sans correspondance en base.</p>
     */
    @Test
    @DisplayName("DOIT retourner une liste vide lorsqu'on cherche les rôles d'un utilisateur inexistant")
    void findByUtilisateurIdUtilisateur_WhenUserDoesNotExistShouldReturnEmptyList() {
        // Exécution de la méthode à tester avec un ID qui n'existera jamais
        List<UtilisateurRole> rolesUtilisateurInexistant = utilisateurRoleDao.findByUtilisateurIdUtilisateur(999);

        // Vérification des résultats
        assertThat(rolesUtilisateurInexistant).isNotNull().isEmpty();
    }

    // --------------- Tests pour la méthode findByRoleRoleName ---------------

    /**
     * Teste que {@link UtilisateurRoleDao#findByRoleRoleName(RoleName)} retourne
     * toutes les associations d'un rôle lorsque plusieurs utilisateurs le possèdent.
     *
     * <p><strong>Arrange :</strong> Trois utilisateurs et deux rôles ({@link RoleName#ADMIN},
     * {@link RoleName#USER}) sont persistés. Trois associations sont créées :
     * {@code utilisateur1 → ADMIN}, {@code utilisateur2 → ADMIN}, {@code utilisateur3 → USER}.</p>
     *
     * <p><strong>Validations sur le résultat pour {@link RoleName#ADMIN} :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Taille :</strong> Exactement 2 associations</li>
     *   <li><strong>Utilisateurs :</strong> Les identifiants de {@code utilisateur1} et
     *       {@code utilisateur2} sont présents, sans contrainte d'ordre
     *       ({@code containsExactlyInAnyOrder})</li>
     * </ul>
     */
    @Test
    @DisplayName("DOIT retourner tous les utilisateurs d'un rôle lorsqu'il y en a plusieurs")
    void findByRoleRoleName_WhenRoleHasMultipleUsers_ShouldReturnAllUsers() {
        // Préparation et persistance des utilisateurs
        Utilisateur utilisateur1 = createUtilisateur("jean.test", "password1");
        Utilisateur utilisateur2 = createUtilisateur("sophie.test", "password2");
        Utilisateur utilisateur3 = createUtilisateur("luc.test", "password3");

        utilisateur1 = entityManager.persistAndFlush(utilisateur1);
        utilisateur2 = entityManager.persistAndFlush(utilisateur2);
        utilisateur3 = entityManager.persistAndFlush(utilisateur3);

        // Préparation et persistance des rôles
        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");
        Role roleUser = createRole(RoleName.USER, "Utilisateur");

        roleAdmin = entityManager.persistAndFlush(roleAdmin);
        roleUser = entityManager.persistAndFlush(roleUser);

        // Création et persistance des associations
        UtilisateurRole ur1 = createUtilisateurRole(utilisateur1, roleAdmin);
        UtilisateurRole ur2 = createUtilisateurRole(utilisateur2, roleAdmin);
        UtilisateurRole ur3 = createUtilisateurRole(utilisateur3, roleUser);

        entityManager.persistAndFlush(ur1);
        entityManager.persistAndFlush(ur2);
        entityManager.persistAndFlush(ur3);

        // Exécution de la méthode à tester
        List<UtilisateurRole> utilisateursAdmin = utilisateurRoleDao.findByRole_RoleName(RoleName.ADMIN);

        // Vérification des résultats
        assertThat(utilisateursAdmin).isNotNull().hasSize(2);
        assertThat(utilisateursAdmin)
                .extracting(UtilisateurRole::getUtilisateur)
                .extracting(Utilisateur::getIdUtilisateur)
                .containsExactlyInAnyOrder(utilisateur1.getIdUtilisateur(), utilisateur2.getIdUtilisateur());
    }

    /**
     * Teste que {@link UtilisateurRoleDao#findByRole_RoleName(RoleName)} retourne
     * une liste vide lorsque le rôle ciblé n'est attribué à aucun utilisateur.
     *
     * <p><strong>Arrange :</strong> Un rôle {@link RoleName#ADMIN} est persisté
     * mais aucune association {@link UtilisateurRole} n'est créée.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Liste vide :</strong> Aucune association pour un rôle sans utilisateur</li>
     * </ul>
     */
    @Test
    @DisplayName("DOIT retourner une liste vide lorsqu'un rôle n'est attribué à aucun utilisateur")
    void findByRoleRoleName_WhenRoleHasNoUsers_ShouldReturnEmptyList() {
        // Préparation des données - créer un rôle ADMIN, mais l'attribuer à personne
        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");
        entityManager.persistAndFlush(roleAdmin);

        // Exécution de la méthode à tester sur un rôle qui n'a pas d'association
        List<UtilisateurRole> utilisateursAdmin = utilisateurRoleDao.findByRole_RoleName(RoleName.ADMIN);

        // Vérification des résultats
        assertThat(utilisateursAdmin).isNotNull().isEmpty();
    }

    /**
     * Teste que {@link UtilisateurRoleDao#findByRole_RoleName(RoleName)} retourne
     * une liste vide lorsque le {@link RoleName} fourni n'existe pas en base.
     *
     * <p><strong>Arrange :</strong> Aucune donnée n'est persistée ; {@link RoleName#USER}
     * est utilisé comme valeur sentinelle garantissant l'absence de correspondance.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Non-nullité :</strong> La liste retournée n'est jamais {@code null}</li>
     *   <li><strong>Liste vide :</strong> Aucune association pour un rôle inexistant</li>
     * </ul>
     *
     * <p><strong>Cas limite :</strong> Valide que la méthode ne lève pas d'exception
     * pour un {@link RoleName} sans correspondance en base.</p>
     */
    @Test
    @DisplayName("DOIT retourner une liste vide lorsqu'on cherche les utilisateurs d'un rôle inexistant")
    void findByRoleRoleName_WhenRoleDoesNotExist_ShouldReturnEmptyList() {
        // Test avec un rôle qui n'existe pas du tout en base
        // Aucune donnée n'est créée

        // Exécution de la méthode à tester avec un nom de rôle qui n'existe pas
        List<UtilisateurRole> utilisateursPourRoleInexistant = utilisateurRoleDao.findByRole_RoleName(RoleName.USER);

        // Vérification des résultats
        assertThat(utilisateursPourRoleInexistant).isNotNull().isEmpty();
    }

    // --------------- Tests pour la méthode deleteByUtilisateurIdAndRoleName ---------------

    /**
     * Teste que {@link UtilisateurRoleDao#deleteByUtilisateurIdUtilisateurAndRoleRoleName}
     * supprime exactement l'association ciblée sans affecter les autres.
     *
     * <p><strong>Arrange :</strong> Deux utilisateurs, deux rôles et trois associations
     * sont persistés : {@code utilisateur1 → ADMIN}, {@code utilisateur1 → USER},
     * {@code utilisateur2 → USER}. L'état initial est vérifié ({@code count() == 3},
     * existence de {@code utilisateur1 → ADMIN}).</p>
     *
     * <p><strong>Act :</strong> Suppression de l'association {@code utilisateur1 → ADMIN}.</p>
     *
     * <p><strong>Validations après suppression :</strong></p>
     * <ul>
     *   <li><strong>Retour :</strong> {@code 1} ligne supprimée</li>
     *   <li><strong>Comptage :</strong> {@code count() == 2} (une association retirée)</li>
     *   <li><strong>Absence :</strong> {@code utilisateur1 → ADMIN} n'existe plus</li>
     *   <li><strong>Intégrité :</strong> {@code utilisateur1 → USER} est toujours présente</li>
     * </ul>
     */
    @Test
    @DisplayName("DOIT supprimer une association utilisateur-rôle existante")
    void deleteByUtilisateurIdAndRoleName_WhenAssociationExists_ShouldDeleteIt() {
        // Préparation des données
        Utilisateur utilisateur1 = createUtilisateur("jean.delete", "password");
        Utilisateur utilisateur2 = createUtilisateur("sophie.delete", "password");

        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");
        Role roleUser = createRole(RoleName.USER, "Utilisateur");

        utilisateur1 = entityManager.persistAndFlush(utilisateur1);
        utilisateur2 = entityManager.persistAndFlush(utilisateur2);
        roleAdmin = entityManager.persistAndFlush(roleAdmin);
        roleUser = entityManager.persistAndFlush(roleUser);

        UtilisateurRole ur1 = createUtilisateurRole(utilisateur1, roleAdmin);
        UtilisateurRole ur2 = createUtilisateurRole(utilisateur1, roleUser);
        UtilisateurRole ur3 = createUtilisateurRole(utilisateur2, roleUser);

        // Persistance des entités
        entityManager.persistAndFlush(ur1);
        entityManager.persistAndFlush(ur2);
        entityManager.persistAndFlush(ur3);

        // Vérification avant suppression
        assertThat(utilisateurRoleDao.count()).isEqualTo(3);
        assertThat(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.ADMIN)).isTrue();

        // Exécution de la méthode à tester
        int deletedCount = utilisateurRoleDao.deleteByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.ADMIN);

        // Flush pour s'assurer que la suppression est effectuée
        entityManager.flush();

        // Vérification des résultats
        assertThat(deletedCount).isEqualTo(1);
        assertThat(utilisateurRoleDao.count()).isEqualTo(2);
        assertThat(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.ADMIN)).isFalse();
        assertThat(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.USER)).isTrue();
    }

    /**
     * Teste que {@link UtilisateurRoleDao#deleteByUtilisateurIdUtilisateurAndRoleRoleName}
     * ne supprime rien lorsque la combinaison utilisateur/rôle ciblée n'existe pas.
     *
     * <p><strong>Arrange :</strong> Un utilisateur avec le rôle {@link RoleName#ADMIN}
     * est persisté. L'état initial est vérifié ({@code count() == 1},
     * absence de {@code utilisateur1 → USER}).</p>
     *
     * <p><strong>Act :</strong> Tentative de suppression de l'association
     * {@code utilisateur1 → USER} (non existante).</p>
     *
     * <p><strong>Validations après la tentative :</strong></p>
     * <ul>
     *   <li><strong>Retour :</strong> {@code 0} ligne supprimée</li>
     *   <li><strong>Comptage :</strong> {@code count() == 1} (aucun changement)</li>
     *   <li><strong>Intégrité :</strong> {@code utilisateur1 → ADMIN} est toujours présente</li>
     * </ul>
     */
    @Test
    @DisplayName("DOIT ne rien supprimer si l'association utilisateur-rôle n'existe pas")
    void deleteByUtilisateurIdAndRoleName_WhenAssociationDoesNotExist_ShouldDeleteNothing() {
        // Préparation des données
        Utilisateur utilisateur1 = createUtilisateur("jean.noassoc", "password");
        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");

        utilisateur1 = entityManager.persistAndFlush(utilisateur1);
        roleAdmin = entityManager.persistAndFlush(roleAdmin);

        UtilisateurRole ur1 = createUtilisateurRole(utilisateur1, roleAdmin);
        entityManager.persistAndFlush(ur1);

        // Vérification avant suppression
        assertThat(utilisateurRoleDao.count()).isEqualTo(1);
        assertThat(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.USER)).isFalse();

        // Exécution de la méthode à tester pour une association qui n'existe pas
        int deletedCount = utilisateurRoleDao.deleteByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.USER);

        entityManager.flush();

        // Vérification des résultats
        assertThat(deletedCount).isZero();
        assertThat(utilisateurRoleDao.count()).isEqualTo(1);
        assertThat(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.ADMIN)).isTrue();
    }

    /**
     * Teste que {@link UtilisateurRoleDao#deleteByUtilisateurIdUtilisateurAndRoleRoleName}
     * ne supprime rien lorsque l'identifiant d'utilisateur fourni ne correspond à aucun enregistrement.
     *
     * <p><strong>Arrange :</strong> Un utilisateur avec le rôle {@link RoleName#ADMIN}
     * est persisté. L'état initial est vérifié ({@code count() == 1}).</p>
     *
     * <p><strong>Act :</strong> Tentative de suppression avec l'identifiant sentinelle
     * {@code 999} (inexistant en base).</p>
     *
     * <p><strong>Validations après la tentative :</strong></p>
     * <ul>
     *   <li><strong>Retour :</strong> {@code 0} ligne supprimée</li>
     *   <li><strong>Comptage :</strong> {@code count() == 1} (aucun changement)</li>
     *   <li><strong>Intégrité :</strong> {@code utilisateur1 → ADMIN} est toujours présente</li>
     * </ul>
     */
    @Test
    @DisplayName("DOIT ne rien supprimer si l'utilisateur n'existe pas")
    void deleteByUtilisateurIdAndRoleName_WhenUserDoesNotExist_ShouldDeleteNothing() {
        // Préparation des données
        Utilisateur utilisateur1 = createUtilisateur("jean.exist", "password");
        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");

        utilisateur1 = entityManager.persistAndFlush(utilisateur1);
        roleAdmin = entityManager.persistAndFlush(roleAdmin);

        UtilisateurRole ur1 = createUtilisateurRole(utilisateur1, roleAdmin);
        entityManager.persistAndFlush(ur1);

        // Vérification avant suppression
        assertThat(utilisateurRoleDao.count()).isEqualTo(1);

        // Exécution de la méthode à tester avec un ID utilisateur inexistant
        int deletedCount = utilisateurRoleDao.deleteByUtilisateurIdUtilisateurAndRoleRoleName(999, RoleName.ADMIN);

        entityManager.flush();

        // Vérification des résultats
        assertThat(deletedCount).isZero();
        assertThat(utilisateurRoleDao.count()).isEqualTo(1);
        assertThat(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.ADMIN)).isTrue();
    }

    /**
     * Teste que {@link UtilisateurRoleDao#deleteByUtilisateurIdUtilisateurAndRoleRoleName}
     * ne supprime rien lorsque le {@link RoleName} ciblé n'est pas attribué à l'utilisateur.
     *
     * <p><strong>Arrange :</strong> Un utilisateur avec le rôle {@link RoleName#ADMIN}
     * est persisté ; aucune association {@link RoleName#USER} n'existe.
     * L'état initial est vérifié ({@code count() == 1}).</p>
     *
     * <p><strong>Act :</strong> Tentative de suppression de l'association
     * {@code utilisateur1 → USER} (rôle non attribué).</p>
     *
     * <p><strong>Validations après la tentative :</strong></p>
     * <ul>
     *   <li><strong>Retour :</strong> {@code 0} ligne supprimée</li>
     *   <li><strong>Comptage :</strong> {@code count() == 1} (aucun changement)</li>
     *   <li><strong>Intégrité :</strong> {@code utilisateur1 → ADMIN} est toujours présente</li>
     * </ul>
     */
    @Test
    @DisplayName("DOIT ne rien supprimer si le rôle n'existe pas")
    void deleteByUtilisateurIdAndRoleName_WhenRoleDoesNotExist_ShouldDeleteNothing() {
        // Préparation des données
        Utilisateur utilisateur1 = createUtilisateur("jean.role", "password");
        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");

        utilisateur1 = entityManager.persistAndFlush(utilisateur1);
        roleAdmin = entityManager.persistAndFlush(roleAdmin);

        UtilisateurRole ur1 = createUtilisateurRole(utilisateur1, roleAdmin);
        entityManager.persistAndFlush(ur1);

        // Vérification avant suppression
        assertThat(utilisateurRoleDao.count()).isEqualTo(1);

        // Exécution de la méthode à tester avec un nom de rôle inexistant (USER n'est pas créé)
        int deletedCount = utilisateurRoleDao.deleteByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.USER);

        entityManager.flush();

        // Vérification des résultats
        assertThat(deletedCount).isZero();
        assertThat(utilisateurRoleDao.count()).isEqualTo(1);
        assertThat(utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.ADMIN)).isTrue();
    }

    // --------------- Tests pour la méthode existsByUtilisateurIdUtilisateurAndRoleRoleName ---------------

    /**
     * Teste que {@link UtilisateurRoleDao#existsByUtilisateurIdUtilisateurAndRoleRoleName}
     * retourne {@code true} lorsque l'association utilisateur/rôle ciblée existe en base.
     *
     * <p><strong>Arrange :</strong> Un utilisateur et le rôle {@link RoleName#ADMIN}
     * sont persistés, puis associés via une instance {@link UtilisateurRole}.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Existence confirmée :</strong> Le résultat booléen est {@code true}</li>
     * </ul>
     *
     * <p><strong>Remarque :</strong> La méthode ne charge pas l'entité complète ;
     * seule une vérification d'existence est réalisée en base.</p>
     */
    @Test
    @DisplayName("DOIT retourner true lorsqu'une association utilisateur-rôle existe")
    void existsByUtilisateurIdUtilisateurAndRoleRoleName_WhenAssociationExists_ShouldReturnTrue() {
        // Préparation des données
        Utilisateur utilisateur1 = createUtilisateur("jean.exists", "password");
        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");

        utilisateur1 = entityManager.persistAndFlush(utilisateur1);
        roleAdmin = entityManager.persistAndFlush(roleAdmin);

        UtilisateurRole ur1 = createUtilisateurRole(utilisateur1, roleAdmin);
        entityManager.persistAndFlush(ur1);

        // Exécution de la méthode à tester
        boolean exists = utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.ADMIN);

        // Vérification des résultats
        assertThat(exists).isTrue();
    }

    /**
     * Teste que {@link UtilisateurRoleDao#existsByUtilisateurIdUtilisateurAndRoleRoleName}
     * retourne {@code false} lorsque la combinaison utilisateur/rôle ciblée n'existe pas.
     *
     * <p><strong>Arrange :</strong> Un utilisateur avec le rôle {@link RoleName#ADMIN}
     * est persisté ; aucune association {@link RoleName#USER} n'est créée.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Absence confirmée :</strong> Le résultat booléen est {@code false}
     *       pour la combinaison {@code utilisateur1 → USER}</li>
     * </ul>
     */
    @Test
    @DisplayName("DOIT retourner false lorsqu'une association utilisateur-rôle n'existe pas")
    void existsByUtilisateurIdUtilisateurAndRoleRoleName_WhenAssociationDoesNotExist_ShouldReturnFalse() {
        // Préparation des données
        Utilisateur utilisateur1 = createUtilisateur("jean.notexists", "password");
        Role roleAdmin = createRole(RoleName.ADMIN, "Administrateur");

        utilisateur1 = entityManager.persistAndFlush(utilisateur1);
        roleAdmin = entityManager.persistAndFlush(roleAdmin);

        UtilisateurRole ur1 = createUtilisateurRole(utilisateur1, roleAdmin);
        entityManager.persistAndFlush(ur1);

        // Exécution de la méthode à tester pour une association qui n'existe pas
        boolean exists = utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.USER);

        // Vérification des résultats
        assertThat(exists).isFalse();
    }

    /**
     * Teste que {@link UtilisateurRoleDao#existsByUtilisateurIdUtilisateurAndRoleRoleName}
     * retourne {@code false} lorsque l'identifiant d'utilisateur fourni ne correspond
     * à aucun enregistrement.
     *
     * <p><strong>Arrange :</strong> Aucune donnée n'est persistée ; l'identifiant
     * sentinelle {@code 999} garantit l'absence de correspondance.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Absence confirmée :</strong> Le résultat booléen est {@code false}</li>
     * </ul>
     *
     * <p><strong>Cas limite :</strong> Valide que la méthode ne lève pas d'exception
     * pour un identifiant sans correspondance en base.</p>
     */
    @Test
    @DisplayName("DOIT retourner false si l'utilisateur n'existe pas")
    void existsByUtilisateurIdUtilisateurAndRoleRoleName_WhenUserDoesNotExist_ShouldReturnFalse() {
        // Exécution de la méthode à tester avec un ID utilisateur inexistant
        boolean exists = utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(999, RoleName.ADMIN);

        // Vérification des résultats
        assertThat(exists).isFalse();
    }

    /**
     * Teste que {@link UtilisateurRoleDao#existsByUtilisateurIdUtilisateurAndRoleRoleName}
     * retourne {@code false} lorsque l'utilisateur existe mais n'a aucune association
     * avec le {@link RoleName} ciblé.
     *
     * <p><strong>Arrange :</strong> Un utilisateur est persisté sans aucune association
     * de rôle ; {@link RoleName#ADMIN} est utilisé comme valeur cible.</p>
     *
     * <p><strong>Validations :</strong></p>
     * <ul>
     *   <li><strong>Absence confirmée :</strong> Le résultat booléen est {@code false}</li>
     * </ul>
     *
     * <p><strong>Cas limite :</strong> Distingue l'absence d'association de l'absence
     * de l'utilisateur lui-même (complémentaire de
     * {@link #existsByUtilisateurIdUtilisateurAndRoleRoleName_WhenUserDoesNotExist_ShouldReturnFalse()}).</p>
     */
    @Test
    @DisplayName("DOIT retourner false si le rôle n'existe pas")
    void existsByUtilisateurIdUtilisateurAndRoleRoleName_WhenRoleDoesNotExist_ShouldReturnFalse() {
        // Préparation des données
        Utilisateur utilisateur1 = createUtilisateur("jean.rolenotexists", "password");
        utilisateur1 = entityManager.persistAndFlush(utilisateur1);

        // Exécution de la méthode à tester avec un nom de rôle inexistant
        boolean exists = utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(utilisateur1.getIdUtilisateur(), RoleName.ADMIN);

        // Vérification des résultats
        assertThat(exists).isFalse();
    }
}
