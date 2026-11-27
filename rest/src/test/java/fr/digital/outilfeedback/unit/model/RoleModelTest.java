package fr.bpce.digital.outilfeedback.unit.model;

import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour l'entité {@link Role}.
 */
@DisplayName("Role (model)")
class RoleModelTest {

    @Nested
    @DisplayName("Constructeur no-args")
    class ConstructeurNoArgs {

        @Test
        @DisplayName("doit créer une instance non null")
        void doitCreerInstanceNonNull() {
            assertThat(new Role()).isNotNull();
        }

        @Test
        @DisplayName("roleName doit être null par défaut")
        void roleNameDoitEtreNull() {
            assertThat(new Role().getRoleName()).isNull();
        }

        @Test
        @DisplayName("description doit être null par défaut")
        void descriptionDoitEtreNull() {
            assertThat(new Role().getDescription()).isNull();
        }

        @Test
        @DisplayName("utilisateurRoles doit être une collection vide par défaut")
        void utilisateurRolesDoitEtreVide() {
            assertThat(new Role().getUtilisateurRoles()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Constructeur(RoleName, String)")
    class ConstructeurAvecArguments {

        @Test
        @DisplayName("doit conserver roleName")
        void doitConserverRoleName() {
            Role role = new Role(RoleName.ADMIN, "Administrateur");

            assertThat(role.getRoleName()).isEqualTo(RoleName.ADMIN);
        }

        @Test
        @DisplayName("doit conserver description")
        void doitConserverDescription() {
            Role role = new Role(RoleName.USER, "Utilisateur standard");

            assertThat(role.getDescription()).isEqualTo("Utilisateur standard");
        }

        @Test
        @DisplayName("doit accepter une description null")
        void doitAccepterDescriptionNull() {
            Role role = new Role(RoleName.ADMIN, null);

            assertThat(role.getDescription()).isNull();
        }
    }

    @Nested
    @DisplayName("Setters et getters")
    class SettersGetters {

        @Test
        @DisplayName("setIdRole / getIdRole")
        void setGetIdRole() {
            Role role = new Role();
            role.setIdRole(1);

            assertThat(role.getIdRole()).isEqualTo(1);
        }

        @Test
        @DisplayName("setRoleName / getRoleName")
        void setGetRoleName() {
            Role role = new Role();
            role.setRoleName(RoleName.USER);

            assertThat(role.getRoleName()).isEqualTo(RoleName.USER);
        }

        @Test
        @DisplayName("setDescription / getDescription")
        void setGetDescription() {
            Role role = new Role();
            role.setDescription("Rôle de test");

            assertThat(role.getDescription()).isEqualTo("Rôle de test");
        }
    }
}
