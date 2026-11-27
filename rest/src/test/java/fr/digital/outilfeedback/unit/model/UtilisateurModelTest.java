package fr.bpce.digital.outilfeedback.unit.model;

import fr.bpce.digital.outilfeedback.model.Role;
import fr.bpce.digital.outilfeedback.model.RoleName;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.model.UtilisateurRole;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour l'entité {@link Utilisateur}.
 */
@DisplayName("Utilisateur (model)")
class UtilisateurModelTest {

    private Utilisateur utilisateur;

    @BeforeEach
    void setUp() {
        utilisateur = new Utilisateur();
    }

    // -------------------------------------------------------------------------
    // Constructeur
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constructeur no-args")
    class ConstructeurNoArgs {

        @Test
        @DisplayName("mustChangeCode doit être true par défaut")
        void mustChangeCodeDoitEtreTrueParDefaut() {
            assertThat(utilisateur.isMustChangeCode()).isTrue();
        }

        @Test
        @DisplayName("username doit être null par défaut")
        void usernameDoitEtreNull() {
            assertThat(utilisateur.getUsername()).isNull();
        }

        @Test
        @DisplayName("code doit être null par défaut")
        void codeDoitEtreNull() {
            assertThat(utilisateur.getCode()).isNull();
        }

        @Test
        @DisplayName("idUtilisateur doit être null par défaut")
        void idDoitEtreNull() {
            assertThat(utilisateur.getIdUtilisateur()).isNull();
        }
    }

    // -------------------------------------------------------------------------
    // Setters et getters basiques
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Setters et getters")
    class SettersGetters {

        @Test
        @DisplayName("setUsername / getUsername")
        void setGetUsername() {
            utilisateur.setUsername("jdupont");
            assertThat(utilisateur.getUsername()).isEqualTo("jdupont");
        }

        @Test
        @DisplayName("setCode / getCode")
        void setGetCode() {
            utilisateur.setCode("secret123");
            assertThat(utilisateur.getCode()).isEqualTo("secret123");
        }

        @Test
        @DisplayName("setIdUtilisateur / getIdUtilisateur")
        void setGetIdUtilisateur() {
            utilisateur.setIdUtilisateur(42);
            assertThat(utilisateur.getIdUtilisateur()).isEqualTo(42);
        }

        @Test
        @DisplayName("setMustChangeCode / isMustChangeCode")
        void setGetMustChangeCode() {
            utilisateur.setMustChangeCode(false);
            assertThat(utilisateur.isMustChangeCode()).isFalse();
        }
    }

    // -------------------------------------------------------------------------
    // getRoles()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getRoles()")
    class GetRoles {

        @Test
        @DisplayName("doit retourner USER par défaut quand aucun rôle n'est assigné")
        void doitRetournerUSERParDefaut() {
            Set<RoleName> roles = utilisateur.getRoles();

            assertThat(roles).containsExactly(RoleName.USER);
        }

        @Test
        @DisplayName("doit retourner le rôle ADMIN après ajout")
        void doitRetournerADMINApresAjout() {
            Role adminRole = new Role(RoleName.ADMIN, "Administrateur");
            utilisateur.addRole(adminRole);

            assertThat(utilisateur.getRoles()).contains(RoleName.ADMIN);
        }
    }

    // -------------------------------------------------------------------------
    // hasRole()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("hasRole(RoleName)")
    class HasRole {

        @Test
        @DisplayName("doit retourner true pour USER sans rôles explicites")
        void doitRetournerTruePourUSERSansRoles() {
            assertThat(utilisateur.hasRole(RoleName.USER)).isTrue();
        }

        @Test
        @DisplayName("doit retourner false pour ADMIN sans rôle ADMIN")
        void doitRetournerFalsePourADMINSansRoleADMIN() {
            assertThat(utilisateur.hasRole(RoleName.ADMIN)).isFalse();
        }

        @Test
        @DisplayName("doit retourner true pour ADMIN après addRole(ADMIN)")
        void doitRetournerTruePourADMINApresAddRole() {
            Role adminRole = new Role(RoleName.ADMIN, "Administrateur");
            utilisateur.addRole(adminRole);

            assertThat(utilisateur.hasRole(RoleName.ADMIN)).isTrue();
        }
    }

    // -------------------------------------------------------------------------
    // addRole() / removeRole()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("addRole() / removeRole()")
    class AddRemoveRole {

        @Test
        @DisplayName("addRole doit ajouter un rôle dans utilisateurRoles")
        void addRoleDoitAjouterRole() {
            Role userRole = new Role(RoleName.USER, "Utilisateur");
            utilisateur.addRole(userRole);

            assertThat(utilisateur.getUtilisateurRoles()).hasSize(1);
        }

        @Test
        @DisplayName("removeRole doit supprimer le rôle correspondant")
        void removeRoleDoitSupprimerRole() {
            Role userRole = new Role(RoleName.USER, "Utilisateur");
            utilisateur.addRole(userRole);
            utilisateur.removeRole(RoleName.USER);

            assertThat(utilisateur.getUtilisateurRoles()).isEmpty();
        }

        @Test
        @DisplayName("removeRole sur un rôle inexistant ne doit pas lever d'exception")
        void removeRoleSurRoleInexistantNeDoitPasLeverException() {
            org.junit.jupiter.api.Assertions.assertDoesNotThrow(
                    () -> utilisateur.removeRole(RoleName.ADMIN)
            );
        }
    }

    // -------------------------------------------------------------------------
    // getAuthorities()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getAuthorities()")
    class GetAuthorities {

        @Test
        @DisplayName("doit retourner ROLE_USER par défaut")
        void doitRetournerROLE_USERParDefaut() {
            Collection<GrantedAuthority> authorities = utilisateur.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .contains("ROLE_USER");
        }

        @Test
        @DisplayName("doit retourner ROLE_ADMIN après ajout du rôle ADMIN")
        void doitRetournerROLE_ADMINApresAjout() {
            Role adminRole = new Role(RoleName.ADMIN, "Administrateur");
            utilisateur.addRole(adminRole);

            Collection<GrantedAuthority> authorities = utilisateur.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .contains("ROLE_ADMIN");
        }
    }

    // -------------------------------------------------------------------------
    // isMustChangeCode() avec null
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("isMustChangeCode()")
    class IsMustChangeCode {

        @Test
        @DisplayName("doit retourner true quand mustChangeCode est null (protection défensive)")
        void doitRetournerTrueQuandMustChangeCodeEstNull() {
            utilisateur.setMustChangeCode(null);

            assertThat(utilisateur.isMustChangeCode()).isTrue();
        }

        @Test
        @DisplayName("doit retourner false quand mustChangeCode est explicitement false")
        void doitRetournerFalseQuandExplicitementFalse() {
            utilisateur.setMustChangeCode(false);

            assertThat(utilisateur.isMustChangeCode()).isFalse();
        }
    }
}
