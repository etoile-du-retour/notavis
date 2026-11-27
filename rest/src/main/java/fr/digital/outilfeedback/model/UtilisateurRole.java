package fr.bpce.digital.outilfeedback.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entité JPA représentant la table de jointure {@code Utilisateur_role}
 * entre {@link Utilisateur} et {@link Role}.
 *
 * <p>Implémente la relation Many-to-Many via deux associations
 * {@link ManyToOne} avec chargement {@link FetchType#LAZY}.
 * Les accesseurs sont générés par Lombok ({@code @Getter}, {@code @Setter}).</p>
 *
 * @see Utilisateur
 * @see Role
 * @see RoleName
 * @since 1.0
 */
@Entity
@Table(name = "Utilisateur_role")
@Getter
@Setter
public class UtilisateurRole {

    /** Clé primaire auto-générée ({@link GenerationType#IDENTITY}). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUtilisateurRole;

    /**
     * Utilisateur détenteur du rôle. Relation {@link ManyToOne} non nullable,
     * chargement {@link FetchType#LAZY}, clé étrangère {@code id_utilisateur}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    /**
     * Rôle attribué à l'utilisateur. Relation {@link ManyToOne} non nullable,
     * chargement {@link FetchType#LAZY}, clé étrangère {@code id_role}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_role", nullable = false)
    private Role role;

    /** Constructeur par défaut requis par JPA pour l'instanciation des entités. */
    public UtilisateurRole() {}

    /**
     * Retourne l'utilisateur associé à ce rôle.
     *
     * @return l'{@link Utilisateur} associé
     */
    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    /**
     * Retourne le rôle associé à cet utilisateur.
     *
     * @return le {@link Role} associé
     */
    public Role getRole() {
        return role;
    }

    /**
     * Construit une association {@link UtilisateurRole} entre un utilisateur et un rôle.
     * Utilisé lors de l'attribution programmatique de rôles via les services métier.
     *
     * @param utilisateur l'{@link Utilisateur} qui reçoit le rôle ; ne doit pas être {@code null}
     * @param role        le {@link Role} à attribuer ; ne doit pas être {@code null}
     */
    public UtilisateurRole(Utilisateur utilisateur, Role role) {
        this.utilisateur = utilisateur;
        this.role = role;
    }
}
