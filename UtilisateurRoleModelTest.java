package fr.bpce.digital.outilfeedback.unit.model;

import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.model.UtilisateurRole;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour l'entité {@link UtilisateurRole}.
 */
@DisplayName("UtilisateurRole (model)")
class UtilisateurRoleModelTest {

    @Nested
    @DisplayName("Constructeur no-args")
    class ConstructeurNoArgs {

        @Test
        @DisplayName("doit créer une instance non null")
        void doitCreerInstanceNonNull() {
            assertThat(new UtilisateurRole()).isNotNull();
        }

        @Test
        @DisplayName("utilisateur doit être null par défaut")
        void utilisateurDoitEtreNull() {
            assertThat(new UtilisateurRole().getUtilisateur()).isNull();
        }

        @Test
        @DisplayName("role doit être null par défaut")
        void roleDoitEtreNull() {
            assertThat(new UtilisateurRole().getRole()).isNull();
        }

        @Test
        @DisplayName("idUtilisateurRole doit être null par défaut")
        void idDoitEtreNull() {
            assertThat(new UtilisateurRole().getIdUtilisateurRole()).isNull();
        }
    }

    @Nested
    @DisplayName("Constructeur(Utilisateur, Role)")
    class ConstructeurAvecArguments {

        @Test
        @DisplayName("doit conserver l'utilisateur fourni")
        void doitConserverUtilisateur() {
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setUsername("jdupont");
            Role role = new Role(RoleName.ADMIN, "Administrateur");

            UtilisateurRole utilisateurRole = new UtilisateurRole(utilisateur, role);

            assertThat(utilisateurRole.getUtilisateur()).isSameAs(utilisateur);
        }

        @Test
        @DisplayName("doit conserver le rôle fourni")
        void doitConserverRole() {
            Utilisateur utilisateur = new Utilisateur();
            Role role = new Role(RoleName.USER, "Utilisateur standard");

            UtilisateurRole utilisateurRole = new UtilisateurRole(utilisateur, role);

            assertThat(utilisateurRole.getRole()).isSameAs(role);
        }

        @Test
        @DisplayName("doit accepter null pour utilisateur")
        void doitAccepterNullPourUtilisateur() {
            Role role = new Role(RoleName.USER, "Utilisateur standard");

            UtilisateurRole utilisateurRole = new UtilisateurRole(null, role);

            assertThat(utilisateurRole.getUtilisateur()).isNull();
        }

        @Test
        @DisplayName("doit accepter null pour role")
        void doitAccepterNullPourRole() {
            Utilisateur utilisateur = new Utilisateur();

            UtilisateurRole utilisateurRole = new UtilisateurRole(utilisateur, null);

            assertThat(utilisateurRole.getRole()).isNull();
        }
    }

    @Nested
    @DisplayName("Setters et getters")
    class SettersGetters {

        @Test
        @DisplayName("setIdUtilisateurRole / getIdUtilisateurRole")
        void setGetId() {
            UtilisateurRole ur = new UtilisateurRole();
            ur.setIdUtilisateurRole(10);

            assertThat(ur.getIdUtilisateurRole()).isEqualTo(10);
        }

        @Test
        @DisplayName("setUtilisateur / getUtilisateur")
        void setGetUtilisateur() {
            UtilisateurRole ur = new UtilisateurRole();
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setUsername("testUser");

            ur.setUtilisateur(utilisateur);

            assertThat(ur.getUtilisateur()).isSameAs(utilisateur);
        }

        @Test
        @DisplayName("setRole / getRole")
        void setGetRole() {
            UtilisateurRole ur = new UtilisateurRole();
            Role role = new Role(RoleName.ADMIN, "Admin");

            ur.setRole(role);

            assertThat(ur.getRole()).isSameAs(role);
        }
    }
}
