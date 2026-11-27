package fr.bpce.digital.outilfeedback.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Entité JPA représentant un rôle du système RBAC, mappée à la table {@code Role}.
 *
 * <p>Chaque rôle est identifié par un {@link RoleName} énuméré, stocké en base
 * sous forme de chaîne ({@link EnumType#STRING}), non nullable et unique.
 * La relation {@link OneToMany} vers {@link UtilisateurRole} permet de naviguer
 * vers l'ensemble des utilisateurs détenteurs de ce rôle.
 * Les accesseurs sont générés par Lombok ({@code @Getter}, {@code @Setter}).</p>
 *
 * @see RoleName
 * @see UtilisateurRole
 * @see Utilisateur
 * @since 1.0
 */
@Entity
@Table(name = "Role")
@Getter
@Setter
public class Role {

    /** Clé primaire auto-générée ({@link GenerationType#IDENTITY}). Immuable après persistance. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRole;

    /**
     * Nom du rôle, stocké en base sous forme de chaîne ({@link EnumType#STRING}).
     * Non nullable et unique ; seules les valeurs de {@link RoleName} sont acceptées.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false, unique = true)
    private RoleName roleName;

    /** Description optionnelle des permissions et responsabilités associées au rôle. */
    @Column(name = "description")
    private String description;

    /**
     * Ensemble des associations {@link UtilisateurRole} liées à ce rôle.
     *
     * <p>Relation {@link OneToMany} avec {@code mappedBy = "role"},
     * {@link CascadeType#ALL} et chargement {@link FetchType#LAZY}.
     * Initialisé avec un {@link HashSet} vide pour éviter les {@link NullPointerException}.</p>
     */
    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UtilisateurRole> utilisateurRoles = new HashSet<>();

    /** Constructeur par défaut requis par JPA pour l'instanciation des entités. */
    public Role() {}

    /**
     * Construit un {@link Role} avec son nom et sa description.
     * Utilisé lors du bootstrap de l'application ou de l'initialisation des données de test.
     *
     * @param roleName    le {@link RoleName} du rôle ; obligatoire
     * @param description la description des permissions associées ; optionnelle
     */
    public Role(RoleName roleName, String description) {
        this.roleName = roleName;
        this.description = description;
    }
}
