package fr.bpce.digital.outilfeedback.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO portant l'ancien et le nouveau code pour une requête de mise à jour de code via API REST.
 *
 * <p>Contraintes de validation appliquées :</p>
 * <ul>
 *   <li>{@code oldCode} — {@link NotBlank} : requis pour vérifier l'identité de l'utilisateur</li>
 *   <li>{@code newCode} — {@link NotBlank} : nouveau code à hacher et persister après validation</li>
 * </ul>
 *
 * <p>Diffère de {@link PasswordFormDTO} (formulaire web avec confirmation) et de
 * {@link PasswordChangeRequestDTO} (usage similaire). Les validations de complexité
 * supplémentaires sont déléguées au service.
 * Les accesseurs sont générés par Lombok ({@code @Data}).</p>
 *
 * @see PasswordFormDTO
 * @see PasswordChangeRequestDTO
 * @since 1.0
 */
@Data
public class UpdatePasswordRequestDTO {

    /**
     * Ancien code de l'utilisateur, utilisé pour vérifier son identité avant la mise à jour.
     * Vérifié côté serveur ; la requête est rejetée en cas d'échec. {@link NotBlank}.
     */
    @NotBlank(message = "L'ancien code ne peut pas être vide.")
    private String oldCode;

    /**
     * Nouveau code à hacher et persister après validation des politiques de sécurité.
     * Les validations de complexité supplémentaires sont déléguées au service. {@link NotBlank}.
     */
    @NotBlank(message = "Le nouveau code ne peut pas être vide.")
    private String newCode;
}
