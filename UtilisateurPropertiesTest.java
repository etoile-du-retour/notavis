package fr.bpce.digital.outilfeedback.unit.config;

import fr.bpce.digital.outilfeedback.config.UtilisateurProperties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour {@link UtilisateurProperties}.
 */
@DisplayName("UtilisateurProperties")
class UtilisateurPropertiesTest {

    private UtilisateurProperties utilisateurProperties;

    @BeforeEach
    void setUp() {
        utilisateurProperties = new UtilisateurProperties();
    }

    @Nested
    @DisplayName("changeCodeFirstLoginPath")
    class ChangeCodeFirstLoginPath {

        @Test
        @DisplayName("doit retourner null par défaut")
        void doitRetournerNullParDefaut() {
            assertThat(utilisateurProperties.getChangeCodeFirstLoginPath()).isNull();
        }

        @Test
        @DisplayName("doit conserver le chemin défini via le setter")
        void doitConserverLeCheminDefini() {
            String path = "/feedback/change-code-first-login";

            utilisateurProperties.setChangeCodeFirstLoginPath(path);

            assertThat(utilisateurProperties.getChangeCodeFirstLoginPath()).isEqualTo(path);
        }

        @Test
        @DisplayName("doit accepter un chemin null via le setter")
        void doitAccepterCheminNull() {
            utilisateurProperties.setChangeCodeFirstLoginPath("/some-path");
            utilisateurProperties.setChangeCodeFirstLoginPath(null);

            assertThat(utilisateurProperties.getChangeCodeFirstLoginPath()).isNull();
        }

        @Test
        @DisplayName("doit accepter un chemin vide via le setter")
        void doitAccepterCheminVide() {
            utilisateurProperties.setChangeCodeFirstLoginPath("");

            assertThat(utilisateurProperties.getChangeCodeFirstLoginPath()).isEmpty();
        }

        @Test
        @DisplayName("doit mettre à jour le chemin lors d'un second appel au setter")
        void doitMettreAJourLeCheminLorsDunSecondAppel() {
            utilisateurProperties.setChangeCodeFirstLoginPath("/premier-chemin");
            utilisateurProperties.setChangeCodeFirstLoginPath("/second-chemin");

            assertThat(utilisateurProperties.getChangeCodeFirstLoginPath()).isEqualTo("/second-chemin");
        }

        @Test
        @DisplayName("doit conserver les caractères spéciaux dans le chemin")
        void doitConserverLesCaracteresSpeciaux() {
            String path = "/feedback/change-code?param=val&other=123";

            utilisateurProperties.setChangeCodeFirstLoginPath(path);

            assertThat(utilisateurProperties.getChangeCodeFirstLoginPath()).isEqualTo(path);
        }
    }
}
