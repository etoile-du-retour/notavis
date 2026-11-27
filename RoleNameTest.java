package fr.bpce.digital.outilfeedback.unit.model;

import fr.bpce.digital.outilfeedback.model.RoleName;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests unitaires pour l'énumération {@link RoleName}.
 */
@DisplayName("RoleName")
class RoleNameTest {

    @Test
    @DisplayName("doit contenir exactement 2 valeurs")
    void doitContenirDeuxValeurs() {
        assertThat(RoleName.values()).hasSize(2);
    }

    @Test
    @DisplayName("doit contenir ADMIN et USER")
    void doitContenirADMINEtUSER() {
        assertThat(RoleName.values()).containsExactlyInAnyOrder(RoleName.ADMIN, RoleName.USER);
    }

    @Test
    @DisplayName("valueOf doit lever IllegalArgumentException pour une valeur inconnue")
    void valueOfDoitLeverExceptionPourValeurInconnue() {
        assertThatThrownBy(() -> RoleName.valueOf("SUPERADMIN"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Nested
    @DisplayName("ADMIN")
    class Admin {

        @Test
        @DisplayName("getAuthority() doit retourner 'ROLE_ADMIN'")
        void getAuthorityDoitRetournerROLE_ADMIN() {
            assertThat(RoleName.ADMIN.getAuthority()).isEqualTo("ROLE_ADMIN");
        }

        @Test
        @DisplayName("getDescription() ne doit pas être null ni vide")
        void getDescriptionDoitEtreRenseigne() {
            assertThat(RoleName.ADMIN.getDescription()).isNotNull().isNotEmpty();
        }

        @Test
        @DisplayName("name() doit retourner 'ADMIN'")
        void nameDoitRetournerADMIN() {
            assertThat(RoleName.ADMIN.name()).isEqualTo("ADMIN");
        }
    }

    @Nested
    @DisplayName("USER")
    class User {

        @Test
        @DisplayName("getAuthority() doit retourner 'ROLE_USER'")
        void getAuthorityDoitRetournerROLE_USER() {
            assertThat(RoleName.USER.getAuthority()).isEqualTo("ROLE_USER");
        }

        @Test
        @DisplayName("getDescription() ne doit pas être null ni vide")
        void getDescriptionDoitEtreRenseigne() {
            assertThat(RoleName.USER.getDescription()).isNotNull().isNotEmpty();
        }

        @Test
        @DisplayName("name() doit retourner 'USER'")
        void nameDoitRetournerUSER() {
            assertThat(RoleName.USER.name()).isEqualTo("USER");
        }
    }

    @Nested
    @DisplayName("getAuthority()")
    class GetAuthority {

        @Test
        @DisplayName("doit préfixer le nom du rôle avec 'ROLE_'")
        void doitPrefixerAvecROLE_() {
            for (RoleName role : RoleName.values()) {
                assertThat(role.getAuthority()).startsWith("ROLE_");
                assertThat(role.getAuthority()).endsWith(role.name());
            }
        }

        @Test
        @DisplayName("chaque rôle doit avoir une authority distincte")
        void chaqueRoleDoitAvoirUneAuthorityDistincte() {
            assertThat(RoleName.ADMIN.getAuthority()).isNotEqualTo(RoleName.USER.getAuthority());
        }
    }
}
