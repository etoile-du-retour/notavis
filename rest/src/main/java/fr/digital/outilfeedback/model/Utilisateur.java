package fr.bpce.digital.outilfeedback.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Entité JPA représentant un utilisateur du système, mappée à la table {@code Utilisateur}.
 *
 * <p>Gère les informations d'authentification, les rôles RBAC et le flag
 * {@code mustChangeCode} (valeur par défaut : {@code true}).
 * Les rôles sont portés par la relation {@link OneToMany} vers {@link UtilisateurRole}
 * ({@link FetchType#LAZY}, {@link CascadeType#ALL}).
 * Si aucun rôle n'est défini, {@link #getRoles()} retourne {@link RoleName#USER} par défaut.
 * Les autorités Spring Security sont exposées via {@link #getAuthorities()}.</p>
 *
 * @see UtilisateurRole
 * @see Role
 * @see RoleName
 * @since 1.0
 */
@Entity
@Table(name = "Utilisateur")
public class Utilisateur {

    /** Clé primaire auto-générée ({@link GenerationType#IDENTITY}). Immuable après persistance. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUtilisateur")
    @Getter
    @Setter
    private Integer idUtilisateur;

    /** Identifiant unique de connexion de l'utilisateur. Doit être unique en base. */
    @Getter
    @Setter
    private String username;

    /** Code de l'utilisateur, stocké haché en base. Ne doit jamais contenir de valeur en clair en production. */
    @Getter
    @Setter
    private String code;

    /**
     * Indique si l'utilisateur doit changer son code à la prochaine connexion.
     * Mappé sur la colonne {@code must_change_password}. Valeur par défaut : {@code true}.
     */
    @Getter
    @Setter
    @Column(name = "must_change_password")
    private Boolean mustChangeCode = true;

    /**
     * Ensemble des associations {@link UtilisateurRole} liées à cet utilisateur.
     * Relation {@link OneToMany} avec {@code mappedBy = "utilisateur"},
     * {@link CascadeType#ALL} et chargement {@link FetchType#LAZY}.
     */
    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UtilisateurRole> utilisateurRoles = new HashSet<>();

    /**
     * Constructeur par défaut requis par JPA.
     * Initialise {@code mustChangeCode} à {@code true} pour garantir la sécurité à la création.
     */
    public Utilisateur() {
        this.mustChangeCode = true;
    }

    /**
     * Retourne la valeur du flag {@code mustChangeCode}, ou {@code true} si le champ est {@code null}.
     *
     * @return {@code true} si l'utilisateur doit changer son code, {@code false} sinon
     */
    public Boolean isMustChangeCode() {
        return this.mustChangeCode != null ? this.mustChangeCode : Boolean.TRUE;
    }

    /**
     * Retourne l'ensemble des {@link RoleName} attribués à l'utilisateur.
     *
     * <p>Si {@code utilisateurRoles} est vide ou {@code null}, retourne
     * {@code {}{@link RoleName#USER}} par défaut.</p>
     *
     * @return l'ensemble des rôles de l'utilisateur ; jamais {@code null}
     */
    public Set<RoleName> getRoles() {
        if (utilisateurRoles == null || utilisateurRoles.isEmpty()) {
            // Retourne un rôle par défaut si aucun rôle n'est défini
            return Set.of(RoleName.USER);
        }
        return utilisateurRoles.stream()
                .map(ur -> ur.getRole().getRoleName())
                .collect(Collectors.toSet());
    }

    /**
     * Vérifie si l'utilisateur possède le {@link RoleName} spécifié.
     *
     * @param roleName le rôle à vérifier
     * @return {@code true} si l'utilisateur possède ce rôle, {@code false} sinon
     */
    public boolean hasRole(RoleName roleName) {
        return getRoles().contains(roleName);
    }

    /**
     * Crée une association {@link UtilisateurRole} entre cet utilisateur et le rôle spécifié,
     * et l'ajoute à la collection {@code utilisateurRoles}.
     *
     * @param role le {@link Role} à attribuer
     */
    public void addRole(Role role) {
        if (utilisateurRoles == null) {
            utilisateurRoles = new HashSet<>();
        }
        UtilisateurRole utilisateurRole = new UtilisateurRole(this, role);
        this.utilisateurRoles.add(utilisateurRole);
    }

    /**
     * Supprime l'association {@link UtilisateurRole} correspondant au {@link RoleName} spécifié.
     * Sans effet si l'utilisateur ne possède pas ce rôle.
     *
     * @param roleName le {@link RoleName} du rôle à retirer
     */
    public void removeRole(RoleName roleName) {
        if (utilisateurRoles != null) {
            utilisateurRoles.removeIf(ur ->
                                              ur.getRole().getRoleName().equals(roleName));
        }
    }

    /**
     * Retourne l'ensemble des associations {@link UtilisateurRole} de cet utilisateur.
     *
     * @return l'ensemble des associations ; un {@link HashSet} vide si {@code null}, jamais {@code null}
     */
    public Set<UtilisateurRole> getUtilisateurRoles() {
        return utilisateurRoles != null ? utilisateurRoles : new HashSet<>();
    }

    /**
     * Remplace l'ensemble des associations {@link UtilisateurRole}.
     * Utilisé principalement par JPA lors de la désérialisation.
     *
     * @param utilisateurRoles le nouvel ensemble d'associations
     */
    public void setUtilisateurRoles(Set<UtilisateurRole> utilisateurRoles) {
        this.utilisateurRoles = utilisateurRoles;
    }

    /**
     * Convertit les rôles de l'utilisateur en autorités Spring Security.
     *
     * <p>Chaque {@link RoleName} est transformé en {@link SimpleGrantedAuthority}
     * via {@link RoleName#getAuthority()} (format {@code ROLE_XXX}).</p>
     *
     * @return la collection des {@link GrantedAuthority} correspondant aux rôles de l'utilisateur
     * @see RoleName#getAuthority()
     */
    public Collection<GrantedAuthority> getAuthorities() {
        return getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getAuthority()))
                .collect(Collectors.toList());
    }
}
