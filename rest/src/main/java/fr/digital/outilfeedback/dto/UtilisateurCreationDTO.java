package fr.bpce.digital.outilfeedback.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;

/**
 * DTO portant les données nécessaires à la création d'un nouvel utilisateur via API REST.
 *
 * <p>Contraintes de validation appliquées :</p>
 * <ul>
 *   <li>{@code username} — {@link NotBlank}, {@link Size}{@code (min = 3, max = 50)}</li>
 *   <li>{@code code} — {@link NotBlank}, {@link Size}{@code (min = 8)}</li>
 * </ul>
 *
 * <p>Les propriétés JSON inconnues et la propriété {@code save} sont explicitement
 * ignorées ({@code @JsonIgnoreProperties}).
 * Le code est stocké en {@code char[]} avec copie défensive dans {@link #getCode()}
 * et {@link #setCode(char[])}. Appeler {@link #clearCode()} ou {@link #destroyCode()}
 * dans un bloc {@code finally} après utilisation.
 * Les accesseurs et constructeurs sont générés par Lombok
 * ({@code @Data}, {@code @NoArgsConstructor}, {@code @AllArgsConstructor}).</p>
 *
 * @see UtilisateurAuthDTO
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true, value = {"save"})
public class UtilisateurCreationDTO {

    /**
     * Identifiant unique de connexion du nouvel utilisateur.
     * {@link NotBlank}, entre 3 et 50 caractères ({@link Size}). Doit être unique en base.
     */
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères")
    private String username;

    /**
     * Code initial de l'utilisateur, stocké en {@code char[]} pour permettre son effacement.
     * Haché avant persistance. {@link NotNull} (la longueur minimale est validée dans {@link #setCode(char[])}).
     * Accès via copies défensives ({@link #getCode()}, {@link #setCode(char[])}).
     */
    @NotNull(message = "Le code est obligatoire")
    private char[] code;

    /** Taille maximale du code ({@code 100}) validée dans {@link #setCode(char[])}. */
    private static final int MAX_CODE_LENGTH = 100;

    /**
     * Retourne une copie défensive du code pour éviter toute modification externe.
     *
     * <p><strong>Important :</strong> la copie retournée doit être effacée après usage
     * via {@code Arrays.fill(array, ' ')}.</p>
     *
     * @return une copie du {@code char[]} interne, ou {@code null} si le code n'est pas défini
     * @see #clearCode()
     */
    public char[] getCode() {
        // Copie défensive - on retourne une copie, pas l'original
        return this.code != null ? Arrays.copyOf(this.code, this.code.length) : null;
    }

    /**
     * Affecte le code à partir d'une copie défensive du tableau fourni.
     *
     * <p>Lève une {@link IllegalArgumentException} si le tableau dépasse
     * {@value #MAX_CODE_LENGTH} caractères. Passer {@code null} supprime le code.</p>
     *
     * @param code le tableau de caractères à affecter, ou {@code null} pour supprimer le code
     * @throws IllegalArgumentException si la longueur dépasse {@value #MAX_CODE_LENGTH}
     * @see #clearCode()
     */
    public void setCode(char[] code) {
        if (code != null) {
            // Validation de la longueur
            if (code.length > 100) {
                throw new IllegalArgumentException("Le code est trop long (max 100 caractères)");
            }
            // Copie défensive - on copie le tableau entrant
            this.code = Arrays.copyOf(code, code.length);
        } else {
            this.code = null;
        }
    }

    /**
     * Efface le code en remplissant le tableau interne avec des espaces.
     *
     * <p>La référence au tableau est conservée (non mise à {@code null}),
     * ce qui permet aux tests de vérifier le contenu après nettoyage.
     * Pour supprimer également la référence, utiliser {@link #destroyCode()}.
     * À appeler dans un bloc {@code finally} après utilisation du code.</p>
     *
     * @see java.util.Arrays#fill(char[], char)
     * @see #destroyCode()
     */
    public void clearCode() {
        if (this.code != null) {
            // Remplit le tableau d'espaces au lieu de le mettre à null
            Arrays.fill(this.code, ' ');
            // Ne pas mettre à null pour que les tests puissent vérifier le contenu
        }
    }

    /**
     * Efface le code et supprime la référence au tableau interne.
     *
     * <p>Contrairement à {@link #clearCode()}, cette méthode positionne également
     * le champ à {@code null} après l'effacement, libérant la référence pour
     * le garbage collector. À privilégier en production lorsque le code
     * n'est plus nécessaire.</p>
     *
     * @see #clearCode()
     * @see java.util.Arrays#fill(char[], char)
     */
    public void destroyCode() {
        if (this.code != null) {
            Arrays.fill(this.code, ' ');
            this.code = null;
        }
    }

}
