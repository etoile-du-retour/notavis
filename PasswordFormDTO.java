package fr.bpce.digital.outilfeedback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO portant le nouveau code et sa confirmation pour les formulaires web de changement de code.
 *
 * <p>Contrairement à {@link PasswordChangeRequestDTO}, ce DTO ne requiert pas l'ancien code :
 * il est destiné aux réinitialisations administratives ou aux changements après
 * authentification préalable.</p>
 *
 * <p>Contraintes de validation appliquées :</p>
 * <ul>
 *   <li>{@code newCode} — {@link NotBlank}, {@link Size}{@code (min = 8)}</li>
 *   <li>{@code confirmCode} — {@link NotBlank} ; la correspondance avec {@code newCode}
 *       est vérifiée au niveau du contrôleur ou du service</li>
 * </ul>
 *
 * <p>Fournit {@link #getNewCodeAsCharArray()} et {@link #getConfirmCodeAsCharArray()}
 * pour un usage sécurisé en {@code char[]}, ainsi que {@link #clearPasswords()}
 * pour réduire l'exposition des codes en mémoire.
 * Les accesseurs sont générés par Lombok ({@code @Data}).</p>
 *
 * @see PasswordChangeRequestDTO
 * @since 1.0
 */
@Data
public class PasswordFormDTO {

    /**
     * Nouveau code saisi par l'utilisateur.
     * {@link NotBlank}, minimum 8 caractères ({@link Size}).
     */
    @NotBlank(message = "Le nouveau code ne peut pas être vide.")
    @Size(min = 8, message = "Le code doit contenir au moins 8 caractères")
    private String newCode;

    /**
     * Confirmation du nouveau code. {@link NotBlank}.
     * Doit être identique à {@link #newCode} ; la vérification est déléguée au contrôleur ou au service.
     */
    @NotBlank(message = "La confirmation du code ne peut pas être vide.")
    private String confirmCode;

    /**
     * Remet {@link #newCode} et {@link #confirmCode} à {@code null} pour réduire
     * leur exposition en mémoire.
     *
     * <p>Les {@link String} Java ne pouvant pas être effacées directement,
     * cette méthode aide le garbage collector à récupérer la mémoire plus rapidement.
     * À appeler dans un bloc {@code finally} après utilisation des codes.</p>
     */
    public void clearPasswords() {
        this.newCode = null;
        this.confirmCode = null;
    }

    /**
     * Retourne le nouveau code sous forme de {@code char[]} pour un usage sécurisé.
     *
     * <p><strong>Important :</strong> le tableau retourné doit être effacé manuellement
     * après usage via {@code Arrays.fill(array, ' ')}.</p>
     *
     * @return le nouveau code en {@code char[]}, ou {@code null} si {@link #newCode} est {@code null}
     * @see java.util.Arrays#fill(char[], char)
     */
    public char[] getNewCodeAsCharArray() {
        return newCode != null ? newCode.toCharArray() : null;
    }

    /**
     * Retourne la confirmation du code sous forme de {@code char[]} pour un usage sécurisé.
     *
     * <p><strong>Important :</strong> le tableau retourné doit être effacé manuellement
     * après usage via {@code Arrays.fill(array, ' ')}.</p>
     *
     * @return la confirmation du code en {@code char[]}, ou {@code null} si {@link #confirmCode} est {@code null}
     * @see java.util.Arrays#fill(char[], char)
     */
    public char[] getConfirmCodeAsCharArray() {
        return confirmCode != null ? confirmCode.toCharArray() : null;
    }
}
