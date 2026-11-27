package fr.bpce.digital.outilfeedback.model;

/**
 * Énumération des rôles disponibles dans le système RBAC.
 *
 * <p>Chaque valeur possède une {@link #getDescription() description} lisible
 * et expose son autorité Spring Security au format {@code ROLE_XXX}
 * via {@link #getAuthority()}.</p>
 *
 * <p>Rôles définis :</p>
 * <ul>
 *   <li>{@link #ADMIN} — accès complet au système</li>
 *   <li>{@link #USER} — accès aux fonctionnalités de base</li>
 * </ul>
 *
 * @see Role
 * @see UtilisateurRole
 * @since 1.0
 */
public enum RoleName {

    /**
     * Administrateur système.
     * Accès complet : gestion des utilisateurs, configuration, logs, gestion des rôles.
     */
    ADMIN("Administrateur - Accès complet au système"),

    /**
     * Utilisateur standard sans privilèges administratifs.
     * Accès aux fonctionnalités de base : consultation des données publiques,
     * modification de son propre profil.
     */
    USER("Utilisateur standard - Accès aux fonctionnalités de base");

    /** Description lisible des permissions associées au rôle, utile dans les interfaces d'administration. */
    private final String description;

    /**
     * Associe une description à chaque valeur de l'énumération.
     *
     * @param description la description lisible du rôle
     */
    RoleName(String description) {
        this.description = description;
    }

    /**
     * Retourne la description lisible du rôle.
     *
     * @return la description du rôle
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retourne l'autorité Spring Security correspondante au format {@code ROLE_XXX}.
     *
     * <p>Exemples : {@code ROLE_ADMIN}, {@code ROLE_USER}.
     * Utilisé avec {@code @PreAuthorize}, {@code @Secured} ou la configuration
     * de sécurité programmatique.</p>
     *
     * @return l'autorité au format {@code "ROLE_" + name()}
     */
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
