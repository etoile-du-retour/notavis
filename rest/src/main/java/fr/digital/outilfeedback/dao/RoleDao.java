package fr.bpce.digital.outilfeedback.dao;

import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité {@link Role}.
 *
 * <p>Hérite de {@link JpaRepository} pour les opérations CRUD standard et expose
 * des méthodes de recherche basées sur le nom du rôle ({@link RoleName}) :
 * recherche unitaire, recherche par liste et vérification d'existence.</p>
 *
 * @see Role
 * @see RoleName
 * @since 1.0
 */
@Repository
public interface RoleDao extends JpaRepository<Role, Integer> {

    /**
     * Recherche un rôle par son nom.
     *
     * @param roleName le nom du rôle à rechercher
     * @return un {@link Optional} contenant le {@link Role} trouvé,
     *         ou {@link Optional#empty()} si aucun rôle ne correspond
     */
    Optional<Role> findByRoleName(RoleName roleName);

    /**
     * Recherche tous les rôles dont le nom figure dans la liste fournie.
     *
     * <p>Utilise une requête JPQL avec clause {@code IN} pour récupérer
     * en une seule requête l'ensemble des {@link Role} correspondants.</p>
     *
     * @param roleNames la liste des {@link RoleName} à rechercher
     * @return la liste des {@link Role} correspondants ;
     *         liste vide si aucun rôle ne correspond
     */
    @Query("SELECT r FROM Role r WHERE r.roleName IN :roleNames")
    List<Role> findByRoleNameIn(List<RoleName> roleNames);

    /**
     * Vérifie si un rôle portant le nom spécifié existe en base de données.
     *
     * <p>N'effectue pas de chargement de l'entité, uniquement une vérification
     * d'existence via une requête {@code EXISTS}.</p>
     *
     * @param roleName le {@link RoleName} dont l'existence est à vérifier
     * @return {@code true} si un {@link Role} avec ce nom existe,
     *         {@code false} sinon
     */
    boolean existsByRoleName(RoleName roleName);
}
