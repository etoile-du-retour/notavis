package fr.bpce.digital.outilfeedback.service;

import fr.bpce.digital.outilfeedback.dao.UtilisateurDao;
import fr.bpce.digital.outilfeedback.model.UtilisateurRole;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Implémentation de {@link UserDetailsService} pour l'authentification Spring Security.
 *
 * <p>Charge les détails d'un {@link Utilisateur} depuis la base de données via
 * {@link UtilisateurDao} et construit un {@link UserDetails} avec les autorités
 * correspondant aux {@link RoleName} de l'utilisateur (format {@code ROLE_XXX}).
 * Si {@code mustChangeCode} est à {@code true}, l'autorité {@code ROLE_MUST_CHANGE_PASSWORD}
 * est ajoutée. Expose également des méthodes utilitaires pour la vérification
 * des rôles et du statut de changement de code.</p>
 *
 * @see UserDetailsService
 * @see Utilisateur
 * @see RoleName
 * @see UtilisateurDao
 * @since 1.0
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    /** DAO utilisé pour charger les {@link Utilisateur} et leurs rôles depuis la base de données. */
    private final UtilisateurDao utilisateurDao;

    /**
     * Construit le service avec le DAO des utilisateurs.
     *
     * @param utilisateurDao le {@link UtilisateurDao} injecté par Spring
     */
    @Autowired
    public CustomUserDetailsService(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    /**
     * Appelé par Spring Security lors de l'authentification pour charger
     * les détails d'un utilisateur depuis la base de données.
     *
     * <p>Délègue la construction des autorités à {@link #buildAuthorities(Utilisateur)}.
     * Le code stocké en base est utilisé directement (déjà haché).</p>
     *
     * @param username le nom d'utilisateur à charger
     * @return un {@link UserDetails} construit à partir de l'{@link Utilisateur} trouvé
     * @throws UsernameNotFoundException si aucun utilisateur ne correspond au nom fourni
     * @see #buildAuthorities(Utilisateur)
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<Utilisateur> utilisateurs = utilisateurDao.findByUsernameWithRoles(username);

        if (utilisateurs.isEmpty()) {
            throw new UsernameNotFoundException("Utilisateur non trouvé : " + username);
        }

        Utilisateur utilisateur = utilisateurs.get(0);

        // Construire l'objet UserDetails avec mot de passe déjà encodé en base
        User.UserBuilder userBuilder = User.withUsername(utilisateur.getUsername())
                .password(utilisateur.getCode()) // Le mot de passe est déjà encodé en base
                .disabled(false);

        // Gestion des rôles avec le nouveau système
        Set<String> authorities = buildAuthorities(utilisateur);
        userBuilder.authorities(authorities.toArray(new String[0]));

        return userBuilder.build();
    }

    /**
     * Construit l'ensemble des autorités Spring Security pour un utilisateur.
     *
     * <p>Logique appliquée :</p>
     * <ol>
     *   <li>Conversion des {@link RoleName} en autorités {@code ROLE_XXX}
     *       via {@link RoleName#getAuthority()}</li>
     *   <li>Ajout de {@code ROLE_USER} si aucune autorité n'est définie</li>
     *   <li>Ajout de {@code ROLE_MUST_CHANGE_PASSWORD} si {@code mustChangeCode} est {@code true}</li>
     * </ol>
     *
     * @param utilisateur l'utilisateur pour lequel construire les autorités
     * @return l'ensemble des autorités {@link String} pour Spring Security
     * @see RoleName#getAuthority()
     */
    private Set<String> buildAuthorities(Utilisateur utilisateur) {
        Set<String> authorities = new HashSet<>();

        // Récupérer les rôles via le nouveau système (avec fallback sur l'ancien)
        Set<RoleName> roles = utilisateur.getRoles();

        // Ajouter les autorités basées sur les rôles
        for (RoleName role : roles) {
            authorities.add(role.getAuthority()); // ROLE_ADMIN ou ROLE_USER
        }

        // S'assurer qu'il y a au moins ROLE_USER
        if (authorities.isEmpty()) {
            authorities.add("ROLE_USER");
        }

        // Gestion du changement de mot de passe obligatoire
        Boolean mustChangeCode = utilisateur.isMustChangeCode();
        if (mustChangeCode != null && mustChangeCode.booleanValue()) {
            authorities.add("ROLE_MUST_CHANGE_PASSWORD");
        }

        return authorities;
    }

    /**
     * Vérifie si un utilisateur doit changer son code.
     *
     * @param username le nom d'utilisateur à vérifier
     * @return {@code true} si {@code mustChangeCode} est {@code null} ou {@code true} ;
     *         {@code false} si l'utilisateur n'existe pas ou si le flag est {@code false}
     */
    public boolean userMustChangePassword(String username) {
        Optional<Utilisateur> utilisateurOpt = utilisateurDao.findByUsername(username);

        if (utilisateurOpt.isPresent()) {
            Boolean mustChange = utilisateurOpt.get().isMustChangeCode();
            return mustChange == null || mustChange;
        }

        return false;
    }

    /**
     * Retourne l'{@link Utilisateur} correspondant au nom d'utilisateur spécifié.
     *
     * @param username le nom d'utilisateur à rechercher
     * @return l'{@link Utilisateur} trouvé, ou {@code null} si inexistant
     */
    public Utilisateur getUtilisateurByUsername(String username) {
        Optional<Utilisateur> utilisateurOpt = utilisateurDao.findByUsername(username);
        return utilisateurOpt.orElse(null);
    }

    /**
     * Vérifie si un utilisateur possède le {@link RoleName} spécifié.
     *
     * @param username le nom d'utilisateur à vérifier
     * @param role     le {@link RoleName} à vérifier
     * @return {@code true} si l'utilisateur possède ce rôle,
     *         {@code false} s'il n'existe pas ou ne possède pas ce rôle
     */
    public boolean userHasRole(String username, RoleName role) {
        List<Utilisateur> utilisateurs = utilisateurDao.findByUsernameWithRoles(username);
        if (!utilisateurs.isEmpty()) {
            return utilisateurs.get(0).hasRole(role);
        }
        return false;
    }

    /**
     * Retourne l'ensemble des {@link RoleName} attribués à un utilisateur.
     *
     * @param username le nom d'utilisateur dont récupérer les rôles
     * @return l'ensemble des rôles ; ensemble vide si l'utilisateur n'existe pas
     */
    public Set<RoleName> getUserRoles(String username) {
        List<Utilisateur> utilisateurs = utilisateurDao.findByUsernameWithRoles(username);
        if (!utilisateurs.isEmpty()) {
            return utilisateurs.get(0).getRoles();
        }
        return Set.of();
    }

    /**
     * Vérifie si un utilisateur possède le rôle {@link RoleName#ADMIN}.
     *
     * @param username le nom d'utilisateur à vérifier
     * @return {@code true} si l'utilisateur possède {@link RoleName#ADMIN},
     *         {@code false} s'il n'existe pas ou ne possède pas ce rôle
     * @see Utilisateur#hasRole(RoleName)
     * @since 2.0
     */
    public boolean isUserAdmin(String username) {
        List<Utilisateur> utilisateurs = utilisateurDao.findByUsernameWithRoles(username);
        if (!utilisateurs.isEmpty()) {
            return utilisateurs.get(0).hasRole(RoleName.ADMIN);
        }
        return false;
    }

    /**
     * Retourne les autorités Spring Security qui seraient attribuées à un utilisateur.
     * Utile pour le debugging et les tests unitaires.
     *
     * @param username le nom d'utilisateur dont récupérer les autorités
     * @return l'ensemble des autorités {@link String} ; ensemble vide si l'utilisateur n'existe pas
     * @see #buildAuthorities(Utilisateur)
     */
    public Set<String> getUserAuthorities(String username) {
        List<Utilisateur> utilisateurs = utilisateurDao.findByUsernameWithRoles(username);
        if (!utilisateurs.isEmpty()) {
            return buildAuthorities(utilisateurs.get(0));
        }
        return Set.of();
    }
}
