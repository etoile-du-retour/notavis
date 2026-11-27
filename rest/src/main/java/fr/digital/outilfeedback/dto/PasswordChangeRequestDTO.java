package fr.bpce.digital.outilfeedback.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * DTO portant l'ancien et le nouveau code pour une requête de changement de code
 * nécessitant la vérification de l'ancien code (changement par l'utilisateur lui-même).
 *
 * <p>Contraintes de validation appliquées sur les deux champs :</p>
 * <ul>
 *   <li>{@code oldCode} — {@link NotBlank} : requis pour authentifier l'utilisateur</li>
 *   <li>{@code newCode} — {@link NotBlank} : nouveau code à persister après validation</li>
 * </ul>
 *
 * <p>Diffère de {@link PasswordFormDTO} qui ne requiert pas l'ancien code
 * (usage administratif). Les validations de complexité supplémentaires
 * (longueur, caractères spéciaux) sont déléguées au service.
 * Les accesseurs et constructeurs sont générés par Lombok
 * ({@code @Data}, {@code @NoArgsConstructor}, {@code @AllArgsConstructor}).</p>
 *
 * @see PasswordFormDTO
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordChangeRequestDTO {

    /**
     * Ancien code de l'utilisateur, utilisé pour vérifier son identité avant le changement.
     * Doit correspondre au code actuellement stocké en base. {@link NotBlank}.
     */
    @NotBlank(message = "L'ancien code est requis.")
    private String oldCode;

    /**
     * Nouveau code à persister après validation de l'ancien code.
     * Les validations de complexité supplémentaires sont déléguées au service. {@link NotBlank}.
     */
    @NotBlank(message = "Le nouveau code est requis.")
    private String newCode;
}
