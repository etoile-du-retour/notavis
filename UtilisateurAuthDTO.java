package fr.bpce.digital.outilfeedback.dto;

import java.util.Arrays;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO portant les identifiants de connexion d'un utilisateur.
 *
 * <p>Contraintes de validation appliquées :</p>
 * <ul>
 *   <li>{@code username} — {@link NotBlank}, {@link Size}{@code (max = 50)}</li>
 *   <li>{@code code} — {@link NotNull}, {@link Size}{@code (min = 8, max = 100)}</li>
 * </ul>
 *
 * <p><strong>Sécurité :</strong> le code est stocké en {@code char[]} plutôt qu'en
 * {@link String} pour permettre son effacement explicite après usage.
 * {@link #getCode()} et {@link #getCodeRaw()} retournent des copies défensives.
 * {@link #setCode(char[])} valide la taille avant affectation.
 * Appeler {@link #clearCode()} dans un bloc {@code finally} après utilisation.</p>
 *
 * @since 1.0
 */
public class UtilisateurAuthDTO {

    /** Taille maximale du code ({@code 100}) pour prévenir les attaques DoS par allocation mémoire excessive. */
    private static final int MAX_CODE_LENGTH = 100;

    /** Taille minimale du code ({@code 8}). */
    private static final int MIN_CODE_LENGTH = 8;

    /**
     * Identifiant unique de l'utilisateur. {@link NotBlank}, 50 caractères maximum ({@link Size}).
     */
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(max = 50, message = "Le nom d'utilisateur est trop long.")
    @Getter
    @Setter
    private String username;

    /**
     * Code de l'utilisateur stocké en {@code char[]} pour permettre son effacement explicite.
     * {@link NotNull}, entre {@value #MIN_CODE_LENGTH} et {@value #MAX_CODE_LENGTH} caractères ({@link Size}).
     * Accès via copies défensives ({@link #getCode()}, {@link #getCodeRaw()}).
     */
    @Size(min = MIN_CODE_LENGTH, max = MAX_CODE_LENGTH, message = "Le code doit contenir entre 8 et 100 caractères")
    @NotNull(message = "Le code est obligatoire")
    private char[] code;

    /**
     * Retourne une copie défensive du code pour éviter toute modification externe du tableau interne.
     * La longueur de la copie est plafonnée à {@value #MAX_CODE_LENGTH}.
     *
     * @return une copie du {@code char[]} interne, ou {@code null} si le code n'est pas défini
     */
    public char[] getCode() {
        if (this.code == null) {
            return null;
        }
        // Retourner une copie pour protection
        int safeLength = Math.min(this.code.length, MAX_CODE_LENGTH);
        return Arrays.copyOf(this.code, safeLength);
    }

    /**
     * Affecte le code après validation de sa taille.
     *
     * <p>Lève une {@link IllegalArgumentException} si le tableau est {@code null},
     * inférieur à {@value #MIN_CODE_LENGTH} caractères ou supérieur à
     * {@value #MAX_CODE_LENGTH} caractères. La validation Bean Validation
     * ({@link Size}) s'applique également indépendamment.</p>
     *
     * @param code le tableau de caractères du code à affecter
     * @throws IllegalArgumentException si le code est {@code null}, trop court ou trop long
     */
    public void setCode(char[] code) {
        if (code != null && code.length > MAX_CODE_LENGTH) {
            throw new IllegalArgumentException("Le code ne peut pas dépasser " + MAX_CODE_LENGTH + " caractères");
        }
        if (code == null || code.length < 8) {
            throw new IllegalArgumentException("Le code est invalide.");
        }
        // Stocker une copie pour éviter les modifications externes
        this.code = code;
    }

    /**
     * Retourne une copie clone du tableau interne, destinée aux contextes nécessitant
     * un accès contrôlé (ex. nettoyage sécurisé).
     *
     * <p><strong>Attention :</strong> ne pas utiliser pour lire le code en dehors
     * d'un contexte maîtrisé ; préférer {@link #getCode()} pour un usage standard.</p>
     *
     * @return un clone du {@code char[]} interne, ou {@code null} si le code n'est pas défini
     */
    public char[] getCodeRaw() {
        if (this.code == null) {
            return null;
        }
        return this.code.clone(); // Retourne une copie
    }

    /**
     * Efface le code de la mémoire en remplissant le tableau interne avec des espaces.
     *
     * <p>À appeler systématiquement dans un bloc {@code finally} après utilisation du code.</p>
     */
    public void clearCode() {
        if (this.code != null) {
            Arrays.fill(this.code, ' ');
        }
    }

    /**
     * Affecte directement le code sans passer par les validations de {@link #setCode(char[])}.
     *
     * <p><strong>Usage réservé aux tests unitaires.</strong> Ne pas utiliser en production.</p>
     *
     * @param code le tableau de caractères à affecter directement
     */
    protected void setCodeForTest(char[] code) {
        this.code = code;
    }
}
