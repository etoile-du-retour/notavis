package fr.bpce.digital.outilfeedback.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

/**
 * DTO représentant un compte utilisateur pour le transfert de données entre les couches
 * contrôleur, service et repository.
 *
 * <p>Contraintes de validation appliquées :</p>
 * <ul>
 *   <li>{@code username} — {@link NotNull}, {@link NotBlank},
 *       {@link Size}{@code (min = 3, max = 50)}</li>
 *   <li>{@code code} — {@link NotNull}, {@link NotBlank},
 *       {@link Size}{@code (min = 6, max = 100)}</li>
 * </ul>
 *
 * <p>Le code est stocké haché en base ; {@code mustChangeCode} force le changement
 * à la prochaine connexion (valeur par défaut : {@code true}).
 * Les accesseurs, constructeurs et méthodes utilitaires sont générés par Lombok
 * ({@code @Data}, {@code @NoArgsConstructor}, {@code @AllArgsConstructor}, {@code @Builder}).
 * La sérialisation JSON est gérée par {@code @JsonAutoDetect}.</p>
 *
 * @see UtilisateurCreationDTO
 * @see UtilisateurAuthDTO
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonAutoDetect
@Builder
public class UtilisateurDTO {

    /**
     * Clé primaire de l'utilisateur, générée automatiquement par la base de données.
     * Optionnel à la création ; utilisé pour les opérations de mise à jour et de suppression.
     */
    private Integer idUtilisateur;

    /**
     * Identifiant unique de connexion de l'utilisateur.
     * {@link NotNull}, {@link NotBlank}, entre 3 et 50 caractères ({@link Size}). Doit être unique en base.
     */
    @NotNull
    @NotBlank
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères")
    private String username;

    /**
     * Code de l'utilisateur, stocké haché (bcrypt) en base de données.
     * Dans les réponses de l'API, ce champ est systématiquement {@code null}
     * afin de ne jamais exposer le code haché ou en clair.
     * {@link NotNull}, {@link NotBlank}, entre 6 et 100 caractères ({@link Size}).
     */
    @NotNull
    @NotBlank
    @Size(min = 6, max = 100, message = "Le code doit contenir entre 6 et 100 caractères")
    private String code;

    /**
     * Indique si l'utilisateur possède des droits d'administration.
     * Critique pour le contrôle d'accès ; toute modification doit être réservée aux super-administrateurs.
     * Valeur par défaut : {@code false}.
     */
    private boolean admin;

    /**
     * Indique si l'utilisateur doit changer son code à la prochaine connexion.
     * Quand {@code true}, le système redirige vers la page de changement de code
     * avant tout accès aux fonctionnalités. Valeur par défaut : {@code true}.
     */
    @Builder.Default
    private boolean mustChangeCode = true;
}
