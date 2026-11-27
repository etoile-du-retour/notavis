package fr.bpce.digital.outilfeedback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propriétés de configuration liées à la gestion des utilisateurs.
 *
 * <p>Mappées depuis le préfixe {@code app.utilisateur} dans les fichiers
 * de configuration Spring ({@code application.yml} / {@code application.properties}).</p>
 *
 * @see org.springframework.boot.context.properties.ConfigurationProperties
 * @since 1.0
 */
@Component
@ConfigurationProperties(prefix = "app.utilisateur")
public class UtilisateurProperties {

    /**
     * Chemin de redirection vers la page de changement de code lors de la première connexion.
     * Correspond à la propriété {@code app.utilisateur.change-code-first-login-path}.
     */
    private String changeCodeFirstLoginPath;

    /**
     * Retourne le chemin de redirection vers la page de changement de code.
     *
     * @return le chemin configuré, ou {@code null} si non défini
     */
    public String getChangeCodeFirstLoginPath() {
        return changeCodeFirstLoginPath;
    }

    /**
     * Définit le chemin de redirection vers la page de changement de code.
     *
     * @param changeCodeFirstLoginPath le chemin à configurer
     */
    public void setChangeCodeFirstLoginPath(String changeCodeFirstLoginPath) {
        this.changeCodeFirstLoginPath = changeCodeFirstLoginPath;
    }
}
