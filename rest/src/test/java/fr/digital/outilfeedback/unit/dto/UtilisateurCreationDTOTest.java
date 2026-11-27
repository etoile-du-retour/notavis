package fr.digital.outilfeedback.unit.dto;

import fr.digital.outilfeedback.dto.UtilisateurCreationDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests unitaires pour {@link UtilisateurCreationDTO}.
 *
 * <p>Couvre les copies défensives du code, la limite de 100 caractères,
 * l'effacement du code ({@code clearCode} / {@code destroyCode}) et les
 * contraintes Bean Validation sur {@code username} et {@code code}.</p>
 */
@DisplayName("UtilisateurCreationDTO")
class UtilisateurCreationDTOTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Nested
    @DisplayName("setCode() / getCode()")
    class CodeAccessors {

        @Test
        @DisplayName("setCode() doit copier le tableau reçu")
        void setCodeDoitCopierLeTableau() {
            char[] source = {'a', 'b', 'c'};
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();

            dto.setCode(source);
            source[0] = 'z';

            assertThat(dto.getCode()).containsExactly('a', 'b', 'c');
        }

        @Test
        @DisplayName("getCode() doit retourner une copie")
        void getCodeDoitRetournerUneCopie() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setCode(new char[]{'a', 'b', 'c'});

            char[] lu = dto.getCode();
            lu[0] = 'z';

            assertThat(dto.getCode()).containsExactly('a', 'b', 'c');
        }

        @Test
        @DisplayName("setCode(null) doit donner un code null")
        void setCodeNull() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setCode(new char[]{'a'});

            dto.setCode(null);

            assertThat(dto.getCode()).isNull();
        }

        @Test
        @DisplayName("setCode() doit accepter un code de 100 caractères")
        void setCodeDoitAccepter100Caracteres() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();

            dto.setCode(new char[100]);

            assertThat(dto.getCode()).hasSize(100);
        }

        @Test
        @DisplayName("setCode() doit refuser un code de plus de 100 caractères")
        void setCodeDoitRefuserCodeTropLong() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();

            assertThatThrownBy(() -> dto.setCode(new char[101]))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("100");
        }
    }

    @Nested
    @DisplayName("clearCode() / destroyCode()")
    class Effacement {

        @Test
        @DisplayName("clearCode() doit remplacer chaque caractère par un espace")
        void clearCodeDoitRemplirDEspaces() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setCode(new char[]{'s', 'e', 'c', 'r', 'e', 't'});

            dto.clearCode();

            char[] attendu = new char[6];
            Arrays.fill(attendu, ' ');
            assertThat(dto.getCode()).containsExactly(attendu);
        }

        @Test
        @DisplayName("clearCode() ne doit pas échouer si le code est null")
        void clearCodeSansCode() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();

            dto.clearCode();

            assertThat(dto.getCode()).isNull();
        }

        @Test
        @DisplayName("destroyCode() doit mettre le code à null")
        void destroyCodeDoitMettreANull() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setCode(new char[]{'s', 'e', 'c'});

            dto.destroyCode();

            assertThat(dto.getCode()).isNull();
        }
    }

    @Nested
    @DisplayName("Bean Validation")
    class BeanValidation {

        @Test
        @DisplayName("un DTO complet ne doit produire aucune violation")
        void dtoValide() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setUsername("alice");
            dto.setCode(new char[]{'p', 'w', 'd'});

            assertThat(validator.validate(dto)).isEmpty();
        }

        @Test
        @DisplayName("un username vide doit être rejeté")
        void usernameVide() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setUsername(" ");
            dto.setCode(new char[]{'p', 'w', 'd'});

            assertThat(champsEnErreur(dto)).contains("username");
        }

        @Test
        @DisplayName("un username de moins de 3 caractères doit être rejeté")
        void usernameTropCourt() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setUsername("ab");
            dto.setCode(new char[]{'p', 'w', 'd'});

            assertThat(champsEnErreur(dto)).containsExactly("username");
        }

        @Test
        @DisplayName("un username de plus de 50 caractères doit être rejeté")
        void usernameTropLong() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setUsername("a".repeat(51));
            dto.setCode(new char[]{'p', 'w', 'd'});

            assertThat(champsEnErreur(dto)).containsExactly("username");
        }

        @Test
        @DisplayName("un code null doit être rejeté")
        void codeNull() {
            UtilisateurCreationDTO dto = new UtilisateurCreationDTO();
            dto.setUsername("alice");

            assertThat(champsEnErreur(dto)).containsExactly("code");
        }

        private Set<String> champsEnErreur(UtilisateurCreationDTO dto) {
            Set<ConstraintViolation<UtilisateurCreationDTO>> violations = validator.validate(dto);
            return violations.stream()
                    .map(v -> v.getPropertyPath().toString())
                    .collect(java.util.stream.Collectors.toSet());
        }
    }
}
