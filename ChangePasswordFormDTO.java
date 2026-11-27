package fr.bpce.digital.outilfeedback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO portant le nouveau code et sa confirmation pour le formulaire de changement de code.
 *
 * <p>Contraintes de validation appliquées sur les deux champs ({@code newCode}
 * et {@code confirmCode}) :</p>
 * <ul>
 *   <li>{@link NotBlank} — ne peut pas être vide ou {@code null}</li>
 *   <li>{@link Size}{@code (min = 8, max = 100)} — longueur comprise entre 8 et 100 caractères</li>
 * </ul>
 *
 * <p><strong>Note de sécurité :</strong> les codes sont stockés en {@link String}
 * (requis par Bean Validation), mais peuvent être convertis en {@code char[]} via
 * {@link #getNewCodeAsCharArray()} et {@link #getConfirmCodeAsCharArray()} pour
 * un usage sécurisé. Appeler {@link #clearCodes()} dans un bloc {@code finally}
 * après utilisation.</p>
 *
 * @since 1.0
 */
public class ChangePasswordFormDTO {

    /** Nouveau code saisi par l'utilisateur. Non vide, entre 8 et 100 caractères. */
    @NotBlank(message = "Le nouveau code est requis.")
    @Size(min = 8, max = 100, message = "Le code doit contenir au moins 8 caractères.")
    private String newCode;

    /**
     * Confirmation du nouveau code.
     * Doit être identique à {@link #newCode} ; la vérification de correspondance
     * est effectuée au niveau du contrôleur ou du service.
     */
    @NotBlank(message = "La confirmation du code est requise.")
    @Size(min = 8, max = 100, message = "Le code doit contenir au moins 8 caractères.")
    private String confirmCode;

    /**
     * Retourne le nouveau code.
     *
     * @return le nouveau code, ou {@code null} si non défini
     */
    public String getNewCode() {
        return newCode;
    }

    /**
     * Définit le nouveau code.
     *
     * @param newCode le nouveau code à affecter
     */
    public void setNewCode(String newCode) {
        this.newCode = newCode;
    }

    /**
     * Retourne la confirmation du code.
     *
     * @return la confirmation du code, ou {@code null} si non définie
     */
    public String getConfirmCode() {
        return confirmCode;
    }

    /**
     * Définit la confirmation du code.
     *
     * @param confirmCode la confirmation du code à affecter
     */
    public void setConfirmCode(String confirmCode) {
        this.confirmCode = confirmCode;
    }

    /**
     * Retourne le nouveau code sous forme de {@code char[]} pour un usage sécurisé.
     *
     * <p><strong>Important :</strong> le tableau retourné doit être effacé manuellement
     * après usage via {@code Arrays.fill(array, ' ')}.</p>
     *
     * @return le nouveau code en {@code char[]}, ou {@code null} si {@link #newCode} est {@code null}
     */
    public char[] getNewCodeAsCharArray() {
        return (newCode == null) ? null : newCode.toCharArray();
    }

    /**
     * Retourne la confirmation du code sous forme de {@code char[]} pour un usage sécurisé.
     *
     * <p><strong>Important :</strong> le tableau retourné doit être effacé manuellement
     * après usage via {@code Arrays.fill(array, ' ')}.</p>
     *
     * @return la confirmation du code en {@code char[]}, ou {@code null} si {@link #confirmCode} est {@code null}
     */
    public char[] getConfirmCodeAsCharArray() {
        return (confirmCode == null) ? null : confirmCode.toCharArray();
    }

    /**
     * Remet {@link #newCode} et {@link #confirmCode} à {@code null} pour réduire
     * leur exposition en mémoire.
     *
     * <p>Les {@link String} Java ne pouvant pas être effacées directement,
     * cette méthode aide le garbage collector à récupérer la mémoire plus rapidement.
     * À appeler dans un bloc {@code finally} après utilisation des codes.</p>
     */
    public void clearCodes() {
        if (newCode != null) {
            // Pour les String, on ne peut pas vraiment les "nettoyer" de la mémoire
            // mais on peut les mettre à null pour aider le GC
            newCode = null;
        }
        if (confirmCode != null) {
            confirmCode = null;
        }
    }
}
