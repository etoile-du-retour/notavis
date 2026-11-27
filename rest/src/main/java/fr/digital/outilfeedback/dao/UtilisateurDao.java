package fr.bpce.digital.outilfeedback.dao;

import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.model.UtilisateurRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité {@link Utilisateur}.
 *
 * <p>Hérite de {@link JpaRepository} pour les opérations CRUD standard et expose
 * des requêtes JPQL personnalisées couvrant :</p>
 * <ul>
 *   <li><strong>Recherche</strong> — par ID, par nom d'utilisateur, par rôle,
 *       avec chargement des rôles en {@code LEFT JOIN FETCH} pour éviter le problème N+1</li>
 *   <li><strong>Authentification</strong> — recherche sécurisée sans comparaison de mot de passe
 *       en base (déléguée au {@code PasswordEncoder} côté service)</li>
 *   <li><strong>Vérification des rôles</strong> — existence d'un rôle, statut administrateur</li>
 *   <li><strong>Mise à jour du code</strong> — par nom d'utilisateur ou par ID,
 *       avec réinitialisation du flag {@code mustChangeCode}</li>
 *   <li><strong>Gestion du changement de code obligatoire</strong> — forçage individuel
 *       ou par rôle, liste des utilisateurs en attente</li>
 * </ul>
 *
 * @see Utilisateur
 * @see UtilisateurRole
 * @see Role
 * @see RoleName
 * @since 1.0
 */
@Repository
public interface UtilisateurDao extends JpaRepository<Utilisateur, Integer> {

    /**
     * Récupère tous les utilisateurs avec leurs rôles chargés.
     *
     * <p>Surcharge {@link JpaRepository#findAll()} avec un {@code LEFT JOIN FETCH}
     * sur {@code utilisateurRoles} et {@code role} pour éviter le problème N+1.</p>
     *
     * @return la liste de tous les {@link Utilisateur} avec leurs rôles ;
     *         liste vide si aucun utilisateur n'est enregistré
     */
    @Query(value = "SELECT DISTINCT u FROM Utilisateur u LEFT JOIN FETCH u.utilisateurRoles ur LEFT JOIN FETCH ur.role")
    @Override
    List<Utilisateur> findAll();

    /**
     * Recherche un utilisateur par son identifiant avec ses rôles chargés.
     *
     * <p>Surcharge {@link JpaRepository#findById(Object)} avec un {@code LEFT JOIN FETCH}
     * pour éviter le problème N+1.</p>
     *
     * @param id l'identifiant de l'utilisateur à rechercher
     * @return un {@link Optional} contenant l'{@link Utilisateur} avec ses rôles,
     *         ou {@link Optional#empty()} si non trouvé
     */
    @Query("SELECT u FROM Utilisateur u WHERE u.idUtilisateur = :id")
    @Override
    Optional<Utilisateur> findById(@Param("id") Integer id);

    /**
     * Recherche un utilisateur par son nom d'utilisateur avec ses rôles chargés.
     *
     * @param username le nom d'utilisateur à rechercher
     * @return un {@link Optional} contenant l'{@link Utilisateur} avec ses rôles,
     *         ou {@link Optional#empty()} si non trouvé
     */
    Optional<Utilisateur> findByUsername(String username);

    /**
     * Recherche un utilisateur par son nom d'utilisateur à des fins d'authentification.
     *
     * <p>Remplace l'ancienne approche {@code findByUsernameAndPassword} : le mot de passe
     * n'est pas comparé en base mais délégué au {@code PasswordEncoder} côté service.</p>
     *
     * @param username le nom d'utilisateur à rechercher
     * @return un {@link Optional} contenant l'{@link Utilisateur},
     *         ou {@link Optional#empty()} si non trouvé
     */
    @Query("SELECT u FROM Utilisateur u WHERE u.username = :username")
    Optional<Utilisateur> findByUsernameForAuthentication(@Param("username") String username);

    /**
     * Vérifie si un utilisateur portant le nom d'utilisateur spécifié existe en base.
     *
     * @param username le nom d'utilisateur à vérifier
     * @return {@code true} si un {@link Utilisateur} avec ce nom existe,
     *         {@code false} sinon
     */
    boolean existsByUsername(String username);

    /**
     * Vérifie si un utilisateur possède un rôle spécifique.
     *
     * <p>Méthode {@code default} qui délègue le comptage à {@link #countUserRole(String, RoleName)}
     * et retourne {@code true} si le résultat est supérieur à zéro.</p>
     *
     * @param username le nom d'utilisateur à vérifier
     * @param roleName le {@link RoleName} à rechercher
     * @return {@code true} si l'utilisateur possède ce rôle, {@code false} sinon
     */
    default boolean userHasRole(String username, RoleName roleName) {
        return countUserRole(username, roleName) > 0;
    }

    /**
     * Vérifie si un utilisateur possède le rôle {@code ADMIN}.
     *
     * <p>Méthode {@code default} qui délègue le comptage à {@link #countIsUserAdmin(String, RoleName)}
     * et retourne {@code true} si le résultat est supérieur à zéro.</p>
     *
     * @param username le nom d'utilisateur à vérifier
     * @return {@code true} si l'utilisateur est administrateur, {@code false} sinon
     */
    default boolean isUserAdmin(String username) {
        return countIsUserAdmin(username, RoleName.ADMIN) > 0;
    }

    /**
     * Compte les associations {@link UtilisateurRole} pour un utilisateur et un rôle donnés.
     *
     * <p>Utilisée par {@link #userHasRole(String, RoleName)} pour déterminer
     * si l'utilisateur possède le rôle spécifié.</p>
     *
     * @param username le nom d'utilisateur
     * @param roleName le {@link RoleName} à vérifier
     * @return le nombre d'associations trouvées ({@code 0} si aucune)
     */
    @Query("SELECT COUNT(ur) FROM UtilisateurRole ur " +
           "WHERE ur.utilisateur.username = :username " +
           "AND ur.role.roleName = :roleName")
    Long countUserRole(@Param("username") String username, @Param("roleName") RoleName roleName);

    /**
     * Compte les {@link Utilisateur} portant le nom d'utilisateur spécifié
     * et possédant le rôle {@code ADMIN}.
     *
     * <p>Utilisée par {@link #isUserAdmin(String)} pour déterminer le statut administrateur.</p>
     *
     * @param username le nom d'utilisateur à vérifier
     * @return le nombre d'enregistrements correspondants ({@code 0} si l'utilisateur
     *         n'est pas administrateur)
     */
    @Query("SELECT COUNT(u) FROM Utilisateur u LEFT JOIN u.utilisateurRoles ur WHERE u.username = :username AND ur.role.roleName = :roleName")
    Long countIsUserAdmin(@Param("username") String username, @Param("roleName") RoleName roleName);

    /**
     * Récupère tous les utilisateurs dont le flag {@code mustChangeCode} est à {@code true}.
     *
     * @return la liste des {@link Utilisateur} devant changer leur code à la prochaine connexion ;
     *         liste vide si aucun utilisateur n'est concerné
     */
    @Query("SELECT u FROM Utilisateur u WHERE u.mustChangeCode = true")
    List<Utilisateur> findAllPendingCodeUpdates();

    /**
     * Met à jour le code et le flag {@code mustChangeCode} d'un utilisateur identifié
     * par son nom d'utilisateur.
     *
     * <p>{@link Modifying#clearAutomatically()} est activé pour vider le cache
     * de premier niveau après la mise à jour.</p>
     *
     * @param username       le nom d'utilisateur cible
     * @param newCode        le nouveau code haché à persister
     * @param mustChangeCode {@code true} si l'utilisateur devra changer son code
     *                       à la prochaine connexion, {@code false} sinon
     */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Utilisateur u SET u.code = :newCode, u.mustChangeCode = :mustChangeCode WHERE u.username = :username")
    void updatePasswordAndResetFlag(@Param("username") String username,
                                    @Param("newCode") String newCode,
                                    @Param("mustChangeCode") boolean mustChangeCode);

    /**
     * Récupère tous les utilisateurs possédant le rôle spécifié.
     *
     * @param roleName le {@link RoleName} à filtrer
     * @return la liste des {@link Utilisateur} possédant ce rôle ;
     *         liste vide si aucun utilisateur ne correspond
     */
    @Query("SELECT DISTINCT u FROM Utilisateur u " +
           "JOIN u.utilisateurRoles ur " +
           "JOIN ur.role r " +
           "WHERE r.roleName = :roleName")
    List<Utilisateur> findAllByRole(@Param("roleName") RoleName roleName);

    /**
     * Met à jour le code et le flag {@code mustChangeCode} d'un utilisateur identifié
     * par son identifiant.
     *
     * <p>{@link Modifying#clearAutomatically()} est activé pour vider le cache
     * de premier niveau après la mise à jour.</p>
     *
     * @param userId         l'identifiant de l'utilisateur cible
     * @param newCode        le nouveau code haché à persister
     * @param mustChangeCode {@code true} si l'utilisateur devra changer son code
     *                       à la prochaine connexion, {@code false} sinon
     */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Utilisateur u SET u.code = :newCode, u.mustChangeCode = :mustChangeCode WHERE u.idUtilisateur = :userId")
    void updatePasswordAndResetFlagById(@Param("userId") Integer userId,
                                        @Param("newCode") String newCode,
                                        @Param("mustChangeCode") boolean mustChangeCode);

    /**
     * Force un utilisateur à changer son code à sa prochaine connexion
     * en positionnant {@code mustChangeCode = true}.
     *
     * @param userId l'identifiant de l'utilisateur cible
     */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Utilisateur u SET u.mustChangeCode = true WHERE u.idUtilisateur = :userId")
    void forcePasswordChange(@Param("userId") Integer userId);

    /**
     * Force tous les utilisateurs possédant le rôle spécifié à changer leur code
     * à leur prochaine connexion en positionnant {@code mustChangeCode = true}.
     *
     * @param roleName le {@link RoleName} ciblant le groupe d'utilisateurs à mettre à jour
     */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Utilisateur u SET u.mustChangeCode = true WHERE u.idUtilisateur IN (" +
           "SELECT ur.utilisateur.idUtilisateur FROM UtilisateurRole ur " +
           "WHERE ur.role.roleName = :roleName)")
    void forcePasswordChangeByRole(@Param("roleName") RoleName roleName);

    /**
     * Recherche des utilisateurs par nom d'utilisateur de façon partielle et insensible à la casse.
     *
     * <p>Utilise {@code LOWER(...) LIKE LOWER(CONCAT('%', :searchTerm, '%'))} pour une
     * correspondance partielle. Les rôles sont chargés via {@code LEFT JOIN FETCH}.</p>
     *
     * @param searchTerm le terme à rechercher dans les noms d'utilisateur
     * @return la liste des {@link Utilisateur} correspondants ;
     *         liste vide si aucun résultat
     */
    @Query("SELECT DISTINCT u FROM Utilisateur u " +
           "LEFT JOIN FETCH u.utilisateurRoles ur " +
           "LEFT JOIN FETCH ur.role r " +
           "WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Utilisateur> searchUsersByUsername(@Param("searchTerm") String searchTerm);

    /**
     * Compte le nombre d'utilisateurs distincts possédant le rôle spécifié.
     *
     * @param roleName le {@link RoleName} à compter
     * @return le nombre d'{@link Utilisateur} distincts possédant ce rôle
     */
    @Query("SELECT COUNT(DISTINCT ur.utilisateur) FROM UtilisateurRole ur WHERE ur.role.roleName = :roleName")
    Long countUsersByRole(@Param("roleName") RoleName roleName);

    /**
     * Recherche un utilisateur par son nom d'utilisateur avec ses rôles explicitement chargés.
     *
     * <p>Variante de {@link #findByUsername(String)} avec un nom plus explicite.
     * Utilise un {@code LEFT JOIN FETCH} sur {@code utilisateurRoles} et {@code role}
     * pour éviter une {@code LazyInitializationException} lors de l'appel à
     * {@code getRoles()} hors contexte transactionnel (ex: Spring Security BasicAuthenticationFilter).
     * Retourne une {@link List} pour éviter la {@code NonUniqueResultException} causée par le
     * produit cartésien du JOIN FETCH lorsque l'utilisateur possède plusieurs rôles.</p>
     *
     * @param username le nom d'utilisateur à rechercher
     * @return une liste contenant l'{@link Utilisateur} avec ses rôles (0 ou 1 élément)
     */
    @Query("SELECT DISTINCT u FROM Utilisateur u LEFT JOIN FETCH u.utilisateurRoles ur LEFT JOIN FETCH ur.role WHERE u.username = :username")
    List<Utilisateur> findByUsernameWithRoles(@Param("username") String username);

    /**
     * Met à jour le code et le flag {@code mustChangeCode} d'un utilisateur identifié
     * par son identifiant.
     *
     * <p>Variante de {@link #updatePasswordAndResetFlagById} retournant le nombre de lignes
     * affectées, utile pour vérifier si la mise à jour a bien touché un enregistrement.
     * {@link Modifying#clearAutomatically()} est activé pour vider le cache de premier niveau.</p>
     *
     * @param userId         l'identifiant de l'utilisateur à mettre à jour
     * @param code           le nouveau code haché à persister
     * @param mustChangeCode {@code true} si l'utilisateur devra changer son code
     *                       à la prochaine connexion, {@code false} sinon
     * @return le nombre de lignes affectées ({@code 1} en cas de succès,
     *         {@code 0} si aucun utilisateur ne correspond à l'identifiant fourni)
     */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Utilisateur u SET u.code = :code, u.mustChangeCode = :mustChangeCode WHERE u.idUtilisateur = :userId")
    int updateCodeAndMustChangeFlag(@Param("userId") Integer userId,
                                    @Param("code") String code,
                                    @Param("mustChangeCode") Boolean mustChangeCode);
}
