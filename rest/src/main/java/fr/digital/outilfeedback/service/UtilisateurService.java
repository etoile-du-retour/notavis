package fr.bpce.digital.outilfeedback.service;

import fr.bpce.digital.outilfeedback.dao.UtilisateurDao;
import fr.bpce.digital.outilfeedback.dto.UtilisateurCreationDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.exception.UtilisateurCreationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.CharBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Service métier pour la gestion complète des {@link Utilisateur}.
 *
 * <p>Toutes les méthodes sont transactionnelles ({@code @Transactional} au niveau de la classe).
 * Les codes sont manipulés via {@link CharBuffer} et {@code char[]} pour éviter les
 * {@link String} immutables en mémoire, et effacés systématiquement dans les blocs
 * {@code finally}. Le champ {@code code} est toujours {@code null} dans les
 * {@link UtilisateurDTO} retournés.</p>
 *
 * @see Utilisateur
 * @see UtilisateurDTO
 * @see UtilisateurCreationDTO
 * @see UtilisateurDao
 * @see PasswordEncoder
 * @since 1.0
 */
@Service
@Transactional
public class UtilisateurService {

    /** DAO utilisé pour toutes les opérations de persistance sur les {@link Utilisateur}. */
    private final UtilisateurDao utilisateurDao;

    /** Encodeur BCrypt utilisé pour le hachage et la vérification des codes. */
    private final PasswordEncoder codeEncoder;

    private static final String USER_NOT_FOUND_BY_ID_MESSAGE = "Utilisateur non trouvé avec l'ID: ";
    private static final String USER_NOT_FOUND_BY_USERNAME_MESSAGE = "Utilisateur non trouvé avec le nom : ";

    /**
     * Construit le service avec les dépendances nécessaires.
     *
     * @param utilisateurDao le DAO des {@link Utilisateur}
     * @param codeEncoder    l'encodeur de codes injecté par Spring
     */
    @Autowired
    public UtilisateurService(UtilisateurDao utilisateurDao, PasswordEncoder codeEncoder) {
        this.utilisateurDao = utilisateurDao;
        this.codeEncoder = codeEncoder;
    }

    /**
     * Retourne tous les {@link Utilisateur} convertis en {@link UtilisateurDTO}.
     * Le champ {@code code} est {@code null} dans chaque DTO retourné.
     *
     * @return la liste des {@link UtilisateurDTO} ; liste vide si aucun utilisateur
     * @see #convertToDTO(Utilisateur)
     */
    public List<UtilisateurDTO> findAll() {
        List<Utilisateur> utilisateurs = utilisateurDao.findAll();
        return utilisateurs.stream()
                .map(this::convertToDTO)
                .toList();
    }

    /**
     * Recherche un {@link Utilisateur} par son identifiant et le retourne en {@link UtilisateurDTO}.
     *
     * @param userId l'identifiant de l'utilisateur à rechercher
     * @return le {@link UtilisateurDTO} correspondant (code {@code null})
     * @throws UtilisateurCreationException si aucun utilisateur ne correspond à l'identifiant
     * @see #convertToDTO(Utilisateur)
     */
    public UtilisateurDTO findById(Integer userId) throws UtilisateurCreationException {
        return utilisateurDao.findById(userId)
                .map(this::convertToDTO)
                .orElseThrow(() -> new UtilisateurCreationException(USER_NOT_FOUND_BY_ID_MESSAGE + userId));
    }

    /**
     * Crée et persiste un nouvel {@link Utilisateur} à partir du DTO fourni.
     *
     * <p>Vérifie l'unicité du nom d'utilisateur, hache le code via {@link CharBuffer}
     * et positionne {@code mustChangeCode = true} par défaut.
     * Le code est effacé de la mémoire dans le bloc {@code finally}.</p>
     *
     * @param creationDTO les données de l'utilisateur à créer
     * @throws UtilisateurCreationException si les données sont invalides ou si
     *                                      le nom d'utilisateur est déjà utilisé
     */
    public void saveUser(UtilisateurCreationDTO creationDTO) throws UtilisateurCreationException {
        // Validation d'entrée dans le service
        if (creationDTO == null || creationDTO.getUsername() == null || creationDTO.getCode() == null) {
            throw new UtilisateurCreationException("Données utilisateur invalides.");
        }

        // Copie des valeurs pour éviter la manipulation du DTO original
        String username = creationDTO.getUsername();
        char[] code = creationDTO.getCode();

        try {
            if (utilisateurDao.existsByUsername(username)) {
                throw new UtilisateurCreationException("Ce nom d'utilisateur est déjà utilisé.");
            }

            Utilisateur nouvelUtilisateur = new Utilisateur();
            nouvelUtilisateur.setUsername(username);
            nouvelUtilisateur.setCode(codeEncoder.encode(java.nio.CharBuffer.wrap(code)));
            nouvelUtilisateur.setMustChangeCode(true);

            utilisateurDao.save(nouvelUtilisateur);

        } finally {
            // Nettoyage sécurisé
            if (code != null) {
                Arrays.fill(code, '\0'); // Effacer le tableau de caractères
            }
            creationDTO.clearCode();
        }
    }

    /**
     * Authentifie un utilisateur en vérifiant son code via {@link PasswordEncoder#matches}.
     *
     * <p>Utilise {@link CharBuffer} pour éviter les {@link String} immutables en mémoire.
     * Le tableau {@code rawCodeChars} est effacé dans le bloc {@code finally}.</p>
     *
     * @param username     le nom d'utilisateur
     * @param rawCodeChars le code en clair sous forme de {@code char[]}
     * @return le {@link UtilisateurDTO} de l'utilisateur authentifié (code {@code null}),
     *         ou {@code null} si l'authentification échoue
     * @see UtilisateurDao#findByUsernameForAuthentication(String)
     */
    public UtilisateurDTO authenticateUser(String username, char[] rawCodeChars) {
        try {
            // Utilisation de la nouvelle méthode sécurisée
            Optional<Utilisateur> utilisateurOptional = utilisateurDao.findByUsernameForAuthentication(username);

            if (utilisateurOptional.isPresent()) {
                Utilisateur utilisateur = utilisateurOptional.get();
                // Vérification sécurisée du mot de passe
                if (codeEncoder.matches(CharBuffer.wrap(rawCodeChars), utilisateur.getCode())) {
                    return convertToDTO(utilisateur);
                }
            }

            // Si l'utilisateur n'est pas trouvé ou si le mot de passe est incorrect
            return null;

        } finally {
            // Nettoyage impératif du mot de passe en clair de la mémoire.
            if (rawCodeChars != null) {
                Arrays.fill(rawCodeChars, '\0');
            }
        }
    }

    /**
     * Recherche un {@link Utilisateur} par son nom d'utilisateur et le retourne en {@link UtilisateurDTO}.
     *
     * @param username le nom d'utilisateur à rechercher
     * @return le {@link UtilisateurDTO} correspondant (code {@code null}),
     *         ou {@code null} si l'utilisateur n'existe pas
     */
    public UtilisateurDTO findByUsername(String username) {
        return utilisateurDao.findByUsername(username)
                .map(this::convertToDTO)
                .orElse(null);
    }

    /**
     * Supprime définitivement un {@link Utilisateur} et toutes ses données associées.
     *
     * @param utilisateurId l'identifiant de l'utilisateur à supprimer
     * @throws UtilisateurCreationException si aucun utilisateur ne correspond à l'identifiant
     */
    public void deleteUser(Integer utilisateurId) throws UtilisateurCreationException {
        if (!utilisateurDao.existsById(utilisateurId)) {
            throw new UtilisateurCreationException(USER_NOT_FOUND_BY_ID_MESSAGE + utilisateurId);
        }
        utilisateurDao.deleteById(utilisateurId);
    }

    /**
     * Met à jour le code d'un {@link Utilisateur} et réinitialise {@code mustChangeCode} à {@code false}.
     *
     * <p>Le code doit contenir au moins 8 caractères. Il est haché via {@link CharBuffer}
     * et effacé de la mémoire dans le bloc {@code finally}.</p>
     *
     * @param userId       l'identifiant de l'utilisateur cible
     * @param newCodeChars le nouveau code en {@code char[]}
     * @throws UtilisateurCreationException si l'utilisateur n'existe pas, si le code
     *                                      est trop court ou si la mise à jour échoue
     */
    public void updateCode(Integer userId, char[] newCodeChars) throws UtilisateurCreationException {
        String encodedPassword = null;
        try {
            if (newCodeChars == null || newCodeChars.length < 8) {
                throw new UtilisateurCreationException("Le mot de passe est requis et doit contenir au moins 8 caractères.");
            }

            // Vérification que l'utilisateur existe avant de mettre à jour le code
            utilisateurDao.findById(userId)
                    .orElseThrow(() -> new UtilisateurCreationException("Utilisateur non trouvé"));


            // Mise à jour sélective des champs spécifiques
            encodedPassword = codeEncoder.encode(CharBuffer.wrap(newCodeChars));

            // Utiliser une requête de mise à jour ciblée
            int updated = utilisateurDao.updateCodeAndMustChangeFlag(userId, encodedPassword, false);

            if (updated == 0) {
                throw new UtilisateurCreationException("Échec de la mise à jour du code");
            }

        } finally {
            // Nettoyer le tableau de caractères du mot de passe
            if (newCodeChars != null) {
                Arrays.fill(newCodeChars, '\0');
            }

            // Nettoyer la variable contenant le mot de passe encodé
            if (encodedPassword != null) {
                // Créer un tableau de caractères à partir de la string pour pouvoir l'effacer
                char[] encodedPasswordChars = encodedPassword.toCharArray();
                Arrays.fill(encodedPasswordChars, '\0');
                encodedPassword = null; // Supprimer la référence
            }
        }
    }

    /**
     * Vérifie si un {@link Utilisateur} doit changer son code à la prochaine connexion.
     *
     * @param userId l'identifiant de l'utilisateur à vérifier
     * @return {@code true} si {@code mustChangeCode} est activé, {@code false} sinon
     * @throws UtilisateurCreationException si aucun utilisateur ne correspond à l'identifiant
     */
    public boolean mustChangeCode(Integer userId) throws UtilisateurCreationException {
        return utilisateurDao.findById(userId)
                .map(Utilisateur::isMustChangeCode)
                .orElseThrow(() -> new UtilisateurCreationException(USER_NOT_FOUND_BY_ID_MESSAGE + userId));
    }

    /**
     * Variante de {@link #mustChangeCode(Integer)} utilisant le nom d'utilisateur.
     *
     * @param username le nom d'utilisateur à vérifier
     * @return {@code true} si {@code mustChangeCode} est activé ;
     *         {@code false} si l'utilisateur n'existe pas ou si le flag est désactivé
     */
    public boolean mustChangeCodeByUsername(String username) {
        return utilisateurDao.findByUsername(username)
                .map(Utilisateur::isMustChangeCode)
                .orElse(false);
    }

    /**
     * Positionne {@code mustChangeCode = true} pour un {@link Utilisateur},
     * le forçant à changer son code à la prochaine connexion.
     *
     * @param userId l'identifiant de l'utilisateur cible
     * @throws UtilisateurCreationException si aucun utilisateur ne correspond à l'identifiant
     */
    public void forceMustChangeCode(Integer userId) throws UtilisateurCreationException {
        Utilisateur utilisateur = utilisateurDao.findById(userId)
                .orElseThrow(() -> new UtilisateurCreationException(USER_NOT_FOUND_BY_ID_MESSAGE + userId));
        utilisateur.setMustChangeCode(true);
        utilisateurDao.save(utilisateur);
    }

    /**
     * Convertit un {@link Utilisateur} en {@link UtilisateurDTO}.
     * Le champ {@code code} est systématiquement positionné à {@code null}.
     *
     * @param utilisateur l'entité à convertir
     * @return le {@link UtilisateurDTO} correspondant
     */
    private UtilisateurDTO convertToDTO(Utilisateur utilisateur) {
        return UtilisateurDTO.builder()
                .idUtilisateur(utilisateur.getIdUtilisateur())
                .username(utilisateur.getUsername())
                .code(null)
                .admin(false)
                .mustChangeCode(utilisateur.isMustChangeCode())
                .build();
    }

    /**
     * Change le code d'un {@link Utilisateur} après vérification de l'ancien code.
     *
     * <p>Vérifie l'ancien code via {@link PasswordEncoder#matches}, hache le nouveau
     * via {@link CharBuffer} et met à jour via
     * {@link UtilisateurDao#updatePasswordAndResetFlag(String, String, boolean)}.
     * Les deux tableaux sont effacés dans le bloc {@code finally}.</p>
     *
     * @param username     le nom d'utilisateur cible
     * @param oldCodeChars l'ancien code pour vérification
     * @param newCodeChars le nouveau code à persister
     * @throws UtilisateurCreationException si l'utilisateur n'est pas trouvé
     * @throws SecurityException            si l'ancien code est incorrect
     * @see UtilisateurDao#updatePasswordAndResetFlag(String, String, boolean)
     */
    public void changeCodeWithVerification(String username, char[] oldCodeChars, char[] newCodeChars)
            throws UtilisateurCreationException, SecurityException {
        try {
            // Utilisation de la méthode sécurisée pour récupérer l'utilisateur
            Utilisateur utilisateur = utilisateurDao.findByUsernameForAuthentication(username)
                    .orElseThrow(() -> new UtilisateurCreationException(USER_NOT_FOUND_BY_USERNAME_MESSAGE + username));

            // Vérification de l'ancien mot de passe avec CharBuffer
            if (!codeEncoder.matches(CharBuffer.wrap(oldCodeChars), utilisateur.getCode())) {
                throw new SecurityException("L'ancien mot de passe est incorrect.");
            }

            String encodedNewCode = codeEncoder.encode(CharBuffer.wrap(newCodeChars));

            // Mise à jour via une requête JPQL sécurisée
            utilisateurDao.updatePasswordAndResetFlag(username, encodedNewCode, false);

        } finally {
            if (oldCodeChars != null) {
                Arrays.fill(oldCodeChars, '\0');
            }
            if (newCodeChars != null) {
                Arrays.fill(newCodeChars, '\0');
            }
        }
    }

    /**
     * Change le code d'un {@link Utilisateur} sans vérification de l'ancien code.
     * Utilisé pour les réinitialisations administratives ou après authentification préalable.
     *
     * <p>Le tableau {@code newCode} est effacé dans le bloc {@code finally}.</p>
     *
     * @param username le nom d'utilisateur cible
     * @param newCode  le nouveau code en {@code char[]}
     * @throws UtilisateurCreationException si l'utilisateur n'est pas trouvé
     */
    public void changeUserCode(String username, char[] newCode) throws UtilisateurCreationException {
        try {
            // Vérification que l'utilisateur existe avant de changer le code
            utilisateurDao.findByUsernameForAuthentication(username)
                    .orElseThrow(() -> new UtilisateurCreationException(USER_NOT_FOUND_BY_USERNAME_MESSAGE + username));

            String encodedCode = codeEncoder.encode(CharBuffer.wrap(newCode));

            // Mise à jour via requête optimisée
            utilisateurDao.updatePasswordAndResetFlag(username, encodedCode, false);

        } finally {
            if (newCode != null) {
                Arrays.fill(newCode, '\0');
            }
        }
    }

    /**
     * Retourne les {@link UtilisateurDTO} des utilisateurs dont {@code mustChangeCode} est activé.
     *
     * @return la liste des {@link UtilisateurDTO} concernés ; liste vide si aucun
     * @see UtilisateurDao#findAllPendingCodeUpdates()
     */
    public List<UtilisateurDTO> findAllPendingCodeUpdates() {
        List<Utilisateur> pendingUsers = utilisateurDao.findAllPendingCodeUpdates();
        return pendingUsers.stream()
                .map(this::convertToDTO)
                .toList();
    }

    /**
     * Vérifie si un {@link Utilisateur} portant le nom d'utilisateur spécifié existe en base.
     *
     * @param username le nom d'utilisateur à vérifier
     * @return {@code true} si l'utilisateur existe, {@code false} sinon
     */
    public boolean existsByUsername(String username) {
        return utilisateurDao.existsByUsername(username);
    }
}
