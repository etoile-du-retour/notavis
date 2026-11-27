package fr.bpce.digital.outilfeedback.dao;

import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.model.UtilisateurRole;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository Spring Data JPA pour l'entité {@link UtilisateurRole}.
 *
 * <p>Gère la table de jointure entre {@link Utilisateur} et {@link Role}.
 * Hérite de {@link JpaRepository} pour les opérations CRUD standard et expose
 * des méthodes personnalisées pour :</p>
 * <ul>
 *   <li>Rechercher les associations par identifiant d'utilisateur ou par {@link RoleName}</li>
 *   <li>Supprimer une association ciblée via une requête JPQL directe</li>
 *   <li>Vérifier l'existence d'une association sans charger l'entité</li>
 * </ul>
 *
 * @see UtilisateurRole
 * @see Utilisateur
 * @see Role
 * @see RoleName
 * @since 1.0
 */
@Repository
public interface UtilisateurRoleDao extends JpaRepository<UtilisateurRole, Integer> {

    /**
     * Récupère toutes les associations {@link UtilisateurRole} d'un utilisateur
     * identifié par son identifiant.
     *
     * @param idUtilisateur l'identifiant de l'{@link Utilisateur}
     * @return la liste des {@link UtilisateurRole} associées à cet utilisateur ;
     *         liste vide si aucun rôle n'est attribué
     */
    List<UtilisateurRole> findByUtilisateurIdUtilisateur(Integer idUtilisateur);

    /**
     * Récupère toutes les associations {@link UtilisateurRole} correspondant
     * au {@link RoleName} spécifié.
     *
     * @param roleName le {@link RoleName} à filtrer
     * @return la liste des {@link UtilisateurRole} pour ce rôle ;
     *         liste vide si aucun utilisateur ne possède ce rôle
     */
    List<UtilisateurRole> findByRole_RoleName(RoleName roleName);

    /**
     * Supprime l'association entre un utilisateur et un rôle via une requête JPQL directe,
     * sans chargement préalable de l'entité en mémoire.
     *
     * <p><strong>Attention :</strong> cette opération {@link Modifying} doit être
     * exécutée dans un contexte transactionnel.</p>
     *
     * @param idUtilisateur l'identifiant de l'{@link Utilisateur} cible
     * @param roleName      le {@link RoleName} de l'association à supprimer
     * @return le nombre de lignes supprimées ({@code 1} si l'association existait,
     *         {@code 0} sinon)
     */
    @Modifying
    @Query("DELETE FROM UtilisateurRole ur WHERE ur.utilisateur.idUtilisateur = :idUtilisateur AND ur.role.roleName = :roleName")
    int deleteByUtilisateurIdUtilisateurAndRoleRoleName(@Param("idUtilisateur") Integer idUtilisateur, @Param("roleName") RoleName roleName);

    /**
     * Vérifie si une association entre un utilisateur et un rôle existe en base,
     * sans charger l'entité complète.
     *
     * @param idUtilisateur l'identifiant de l'{@link Utilisateur} à vérifier
     * @param roleName      le {@link RoleName} à vérifier
     * @return {@code true} si l'association existe, {@code false} sinon
     */
    boolean existsByUtilisateurIdUtilisateurAndRoleRoleName(Integer idUtilisateur, RoleName roleName);
}
