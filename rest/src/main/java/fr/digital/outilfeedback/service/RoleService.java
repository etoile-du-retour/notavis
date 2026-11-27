package fr.bpce.digital.outilfeedback.service;

import fr.bpce.digital.outilfeedback.dao.UtilisateurDao;
import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.model.UtilisateurRole;
import fr.bpce.digital.outilfeedback.dao.RoleDao;
import  fr.bpce.digital.outilfeedback.dao.UtilisateurRoleDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des rôles RBAC et des associations {@link UtilisateurRole}.
 *
 * <p>Toutes les méthodes sont transactionnelles ({@code @Transactional} au niveau de la classe).
 * Expose les opérations suivantes :</p>
 * <ul>
 *   <li>Attribution et révocation de {@link RoleName} aux {@link Utilisateur}</li>
 *   <li>Consultation des rôles d'un utilisateur et des utilisateurs d'un rôle</li>
 *   <li>Initialisation des rôles système et migration des données legacy
 *       au démarrage ({@link #initializeRolesAndMigrateData()})</li>
 * </ul>
 *
 * @see Role
 * @see RoleName
 * @see UtilisateurRole
 * @see RoleDao
 * @see UtilisateurRoleDao
 * @see UtilisateurDao
 * @since 1.0
 */
@Service
@Transactional
public class RoleService {

    /** DAO utilisé pour les opérations CRUD sur les {@link Role} et la recherche par {@link RoleName}. */
    private final RoleDao roleDao;

    /** DAO utilisé pour gérer les associations {@link UtilisateurRole} entre utilisateurs et rôles. */
    private final UtilisateurRoleDao utilisateurRoleDao;

    /** DAO utilisé pour charger et persister les {@link Utilisateur} lors des attributions et migrations. */
    private final UtilisateurDao utilisateurDao;

    /**
     * Construit le service avec les dépendances nécessaires.
     *
     * @param roleDao            le DAO des {@link Role}
     * @param utilisateurRoleDao le DAO des associations {@link UtilisateurRole}
     * @param utilisateurDao     le DAO des {@link Utilisateur}
     */
    public RoleService(RoleDao roleDao,
                       UtilisateurRoleDao utilisateurRoleDao,
                       UtilisateurDao utilisateurDao) {
        this.roleDao = roleDao;
        this.utilisateurRoleDao = utilisateurRoleDao;
        this.utilisateurDao = utilisateurDao;
    }

    /**
     * Attribue un {@link RoleName} à un {@link Utilisateur} si l'association n'existe pas déjà.
     *
     * <p>Vérifie l'existence de l'utilisateur et du rôle avant toute opération.
     * Sans effet si l'association est déjà présente.</p>
     *
     * @param idUtilisateur l'identifiant de l'utilisateur cible
     * @param roleName      le {@link RoleName} à attribuer
     * @throws EntityNotFoundException si l'utilisateur ou le rôle n'existe pas en base
     */
    public void assignRoleToUtilisateur(Integer idUtilisateur, RoleName roleName) {
        Utilisateur utilisateur = utilisateurDao.findById(idUtilisateur)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur non trouvé"));

        Role role = roleDao.findByRoleName(roleName)
                .orElseThrow(() -> new EntityNotFoundException("Rôle non trouvé"));

        if (!utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(idUtilisateur, roleName)) {
            utilisateur.addRole(role);
            utilisateurDao.save(utilisateur);
        }
    }

    /**
     * Supprime l'association entre un {@link Utilisateur} et un {@link RoleName}.
     * Sans effet si l'association n'existe pas.
     *
     * @param idUtilisateur l'identifiant de l'utilisateur cible
     * @param roleName      le {@link RoleName} à retirer
     * @see UtilisateurRoleDao#deleteByUtilisateurIdUtilisateurAndRoleRoleName(Integer, RoleName)
     */
    public void removeRoleFromUtilisateur(Integer idUtilisateur, RoleName roleName) {
        utilisateurRoleDao.deleteByUtilisateurIdUtilisateurAndRoleRoleName(idUtilisateur, roleName);
    }

    /**
     * Retourne l'ensemble des {@link RoleName} attribués à un utilisateur.
     *
     * @param idUtilisateur l'identifiant de l'utilisateur
     * @return l'ensemble des {@link RoleName} ; ensemble vide si aucun rôle n'est attribué
     */
    public Set<RoleName> getUtilisateurRoles(Integer idUtilisateur) {
        return utilisateurRoleDao.findByUtilisateurIdUtilisateur(idUtilisateur).stream()
                .map(ur -> ur.getRole().getRoleName())
                .collect(Collectors.toSet());
    }

    /**
     * Retourne la liste des {@link Utilisateur} possédant le {@link RoleName} spécifié.
     *
     * @param roleName le {@link RoleName} à filtrer
     * @return la liste des {@link Utilisateur} concernés ; liste vide si aucun résultat
     */
    public List<Utilisateur> getUtilisateursByRole(RoleName roleName) {
        return utilisateurRoleDao.findByRole_RoleName(roleName).stream()
                .map(ur -> ur.getUtilisateur())
                .collect(Collectors.toList());
    }

    /**
     * Appelé automatiquement après la construction du bean ({@link PostConstruct}).
     *
     * <p>Effectue deux opérations idempotentes :</p>
     * <ol>
     *   <li>Crée en base les {@link Role} correspondant à chaque valeur de {@link RoleName}
     *       si ils n'existent pas encore</li>
     *   <li>Délègue la migration des {@link Utilisateur} legacy à
     *       {@link #migrateExistingUsers()}</li>
     * </ol>
     *
     * @see #migrateExistingUsers()
     */
    @PostConstruct
    public void initializeRolesAndMigrateData() {
        // Créer les rôles par défaut
        for (RoleName roleName : RoleName.values()) {
            if (!roleDao.existsByRoleName(roleName)) {
                Role role = new Role(roleName, roleName.getDescription());
                roleDao.save(role);
            }
        }

        // Migrer les utilisateurs existants
        migrateExistingUsers();
    }

    /**
     * Attribue le rôle {@link RoleName#USER} aux {@link Utilisateur} n'ayant encore
     * aucune association {@link UtilisateurRole} dans le nouveau système.
     *
     * <p>Sans effet si les rôles {@link RoleName#ADMIN} ou {@link RoleName#USER}
     * sont absents de la base (migration interrompue proprement).</p>
     *
     * @see RoleName#USER
     */
    private void migrateExistingUsers() {
        List<Utilisateur> utilisateurs = utilisateurDao.findAll();
        Role adminRole = roleDao.findByRoleName(RoleName.ADMIN).orElse(null);
        Role userRole = roleDao.findByRoleName(RoleName.USER).orElse(null);

        if (adminRole == null || userRole == null) {
            return;
        }

        for (Utilisateur utilisateur : utilisateurs) {
            // Si l'utilisateur n'a pas encore de rôles assignés via le nouveau système
            if (utilisateur.getUtilisateurRoles().isEmpty()) {
                // Utiliser UtilisateurRoleDao directement pour éviter le merge de l'entité
                // Utilisateur détachée (CascadeType.ALL via utilisateurDao.save() crée des doublons)
                boolean alreadyHasRole = utilisateurRoleDao.existsByUtilisateurIdUtilisateurAndRoleRoleName(
                        utilisateur.getIdUtilisateur(), RoleName.USER);
                if (!alreadyHasRole) {
                    UtilisateurRole newRole = new UtilisateurRole(utilisateur, userRole);
                    utilisateurRoleDao.save(newRole);
                }
            }
        }
    }
}
