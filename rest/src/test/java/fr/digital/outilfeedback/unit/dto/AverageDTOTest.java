package fr.bpce.digital.outilfeedback.unit.dto;

import fr.bpce.digital.outilfeedback.dto.AverageDTO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

/**
 * Tests unitaires pour la classe {@link AverageDTO}.
 * <p>
 * Cette classe vérifie le comportement complet du DTO {@code AverageDTO},
 * couvrant la construction, l'accès aux données, la validation des contraintes
 * Bean Validation, la sérialisation/désérialisation JSON ainsi que les méthodes
 * générées par Lombok ({@code equals}, {@code hashCode}, {@code toString}).
 * </p>
 * <p>
 * <strong>Domaines fonctionnels testés :</strong>
 * </p>
 * <ul>
 *   <li><strong>Constructeurs :</strong> Constructeur par défaut et constructeur paramétré</li>
 *   <li><strong>Accesseurs :</strong> Getters et setters générés par Lombok</li>
 *   <li><strong>Validation :</strong> Contraintes Bean Validation ({@code @NotBlank} sur {@code librairie})</li>
 *   <li><strong>Égalité :</strong> Méthodes {@code equals()} et {@code hashCode()} générées par Lombok</li>
 *   <li><strong>Représentation :</strong> Méthode {@code toString()} générée par Lombok</li>
 *   <li><strong>Sérialisation JSON :</strong> Conversion objet vers JSON et JSON vers objet</li>
 *   <li><strong>Cas limites :</strong> Valeurs nulles, moyennes extrêmes, champs optionnels</li>
 * </ul>
 * <p>
 * <strong>Outils utilisés :</strong>
 * </p>
 * <ul>
 *   <li><strong>AssertJ :</strong> Assertions fluides et expressives</li>
 *   <li><strong>Bean Validation :</strong> Validation des contraintes via {@link jakarta.validation.Validator}</li>
 *   <li><strong>Jackson ObjectMapper :</strong> Sérialisation et désérialisation JSON</li>
 * </ul>
 *
 * @see AverageDTO
 * @since 1.0
 */
class AverageDTOTest {

    /**
     * Validateur Bean Validation utilisé pour vérifier les contraintes déclarées sur {@link AverageDTO}.
     * <p>
     * Initialisé via la factory par défaut avant chaque test.
     * </p>
     */
    private Validator validator;

    /**
     * Mapper Jackson utilisé pour la sérialisation et la désérialisation JSON de {@link AverageDTO}.
     * <p>
     * Configuré avec les paramètres par défaut d'ObjectMapper.
     * </p>
     */
    private ObjectMapper objectMapper;

    /**
     * Initialise les ressources communes avant chaque test.
     * <p>
     * Configure le {@link Validator} Bean Validation via la factory par défaut
     * et instancie un {@link ObjectMapper} Jackson pour les tests de sérialisation JSON.
     * </p>
     */
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        objectMapper = new ObjectMapper();
    }

    /**
     * Teste le constructeur par défaut de {@link AverageDTO}.
     * <p>
     * Vérifie que l'instance créée sans paramètres est non nulle et que tous
     * ses champs ont les valeurs par défaut attendues :
     * </p>
     * <ul>
     *   <li>{@code mois} : {@code null} (Integer)</li>
     *   <li>{@code annee} : {@code null} (Integer)</li>
     *   <li>{@code moyenne} : {@code 0.0} (double primitif)</li>
     *   <li>{@code librairie} : {@code null} (String)</li>
     * </ul>
     */
    @Test
    void testDefaultConstructor() {
        AverageDTO averageDTO = new AverageDTO();

        assertThat(averageDTO).isNotNull();
        assertThat(averageDTO.getMois()).isNull();
        assertThat(averageDTO.getAnnee()).isNull();
        assertThat(averageDTO.getMoyenne()).isEqualTo(0.0);
        assertThat(averageDTO.getLibrairie()).isNull();
    }

    /**
     * Teste le constructeur paramétré de {@link AverageDTO}.
     * <p>
     * Vérifie que les valeurs passées en paramètres sont correctement affectées
     * à chacun des champs de l'objet lors de sa construction.
     * </p>
     */
    @Test
    void testParameterizedConstructor() {
        AverageDTO averageDTO = new AverageDTO(5, 2023, 4.5, "Librairie A");

        assertThat(averageDTO.getMois()).isEqualTo(5);
        assertThat(averageDTO.getAnnee()).isEqualTo(2023);
        assertThat(averageDTO.getMoyenne()).isEqualTo(4.5);
        assertThat(averageDTO.getLibrairie()).isEqualTo("Librairie A");
    }

    /**
     * Teste les getters et setters générés par Lombok sur {@link AverageDTO}.
     * <p>
     * Vérifie que chaque setter affecte correctement la valeur du champ correspondant
     * et que le getter associé retourne bien cette valeur.
     * </p>
     */
    @Test
    void testSettersAndGetters() {
        AverageDTO averageDTO = new AverageDTO();
        averageDTO.setMois(7);
        averageDTO.setAnnee(2023);
        averageDTO.setMoyenne(3.8);
        averageDTO.setLibrairie("Librairie B");

        assertThat(averageDTO.getMois()).isEqualTo(7);
        assertThat(averageDTO.getAnnee()).isEqualTo(2023);
        assertThat(averageDTO.getMoyenne()).isEqualTo(3.8);
        assertThat(averageDTO.getLibrairie()).isEqualTo("Librairie B");
    }

    /**
     * Teste la contrainte de validation {@code @NotBlank} sur le champ {@code librairie}.
     * <p>
     * Vérifie qu'une violation de contrainte est bien levée lorsque {@code librairie}
     * est {@code null}, et que le message d'erreur et le chemin de propriété sont corrects.
     * </p>
     */
    @Test
    void testLibrairieNotNullValidation() {
        AverageDTO averageDTO = new AverageDTO(5, 2023, 4.5, null);

        Set<ConstraintViolation<AverageDTO>> violations = validator.validate(averageDTO);

        assertThat(violations).hasSize(1);
        ConstraintViolation<AverageDTO> violation = violations.iterator().next();
        assertThat(violation.getPropertyPath()).hasToString("librairie");
        assertThat(violation.getMessage()).contains("ne doit pas être nulle ou vide");
    }

    /**
     * Teste l'absence de violation de contrainte lorsque {@code librairie} est renseignée.
     * <p>
     * Vérifie qu'un {@link AverageDTO} avec une valeur valide pour {@code librairie}
     * passe la validation Bean Validation sans aucune erreur.
     * </p>
     */
    @Test
    void testLibrairieNotNullValidationWithValidValue() {
        AverageDTO averageDTO = new AverageDTO(5, 2023, 4.5, "Librairie A");

        Set<ConstraintViolation<AverageDTO>> violations = validator.validate(averageDTO);

        assertThat(violations).isEmpty();
    }

    /**
     * Teste les méthodes {@code equals()} et {@code hashCode()} générées par Lombok.
     * <p>
     * Vérifie que :
     * </p>
     * <ul>
     *   <li>Deux instances avec les mêmes valeurs de champs sont considérées égales.</li>
     *   <li>Deux instances égales produisent le même {@code hashCode}.</li>
     *   <li>Deux instances avec des valeurs différentes ne sont pas égales.</li>
     *   <li>Des instances inégales produisent des {@code hashCode} différents
     *       (comportement typique du {@code hashCode} généré par Lombok).</li>
     * </ul>
     */
    @Test
    void testEqualsAndHashCode() {
        AverageDTO averageDTO1 = new AverageDTO(5, 2023, 4.5, "Librairie A");
        AverageDTO averageDTO2 = new AverageDTO(5, 2023, 4.5, "Librairie A");
        AverageDTO averageDTO3 = new AverageDTO(6, 2023, 4.5, "Librairie A");

        assertThat(averageDTO1)
                .isEqualTo(averageDTO2)
                .hasSameHashCodeAs(averageDTO2)
                .isNotEqualTo(averageDTO3);
        assertThat(averageDTO1.hashCode()).isNotEqualTo(averageDTO3.hashCode());
    }

    /**
     * Teste la méthode {@code toString()} générée par Lombok.
     * <p>
     * Vérifie que la représentation textuelle de l'objet contient le nom de la classe
     * ainsi que les valeurs de tous ses champs.
     * </p>
     */
    @Test
    void testToString() {
        AverageDTO averageDTO = new AverageDTO(5, 2023, 4.5, "Librairie A");

        String toString = averageDTO.toString();

        assertThat(toString)
                .contains("AverageDTO")
                .contains("mois=5")
                .contains("annee=2023")
                .contains("moyenne=4.5")
                .contains("librairie=Librairie A");
    }

    /**
     * Teste la sérialisation JSON de {@link AverageDTO} via Jackson.
     * <p>
     * Vérifie que la conversion d'un objet {@code AverageDTO} en chaîne JSON
     * produit un résultat contenant les noms de champs et valeurs attendus.
     * </p>
     *
     * @throws JsonProcessingException si la sérialisation échoue
     */
    @Test
    void testJsonSerialization() throws JsonProcessingException {
        AverageDTO averageDTO = new AverageDTO(5, 2023, 4.5, "Librairie A");

        String json = objectMapper.writeValueAsString(averageDTO);

        assertThat(json)
                .contains("\"mois\":5")
                .contains("\"annee\":2023")
                .contains("\"moyenne\":4.5")
                .contains("\"librairie\":\"Librairie A\"");
    }

    /**
     * Teste la désérialisation JSON vers {@link AverageDTO} via Jackson.
     * <p>
     * Vérifie que la conversion d'une chaîne JSON en objet {@code AverageDTO}
     * affecte correctement les valeurs à chacun des champs correspondants.
     * </p>
     *
     * @throws JsonProcessingException si la désérialisation échoue
     */
    @Test
    void testJsonDeserialization() throws JsonProcessingException {
        String json = "{\"mois\":7,\"annee\":2024,\"moyenne\":3.8,\"librairie\":\"Librairie B\"}";

        AverageDTO averageDTO = objectMapper.readValue(json, AverageDTO.class);

        assertThat(averageDTO.getMois()).isEqualTo(7);
        assertThat(averageDTO.getAnnee()).isEqualTo(2024);
        assertThat(averageDTO.getMoyenne()).isEqualTo(3.8);
        assertThat(averageDTO.getLibrairie()).isEqualTo("Librairie B");
    }

    /**
     * Teste les cas limites pour le champ {@code moyenne}.
     * <p>
     * Vérifie que le champ {@code moyenne} accepte et restitue correctement
     * des valeurs aux bornes de son domaine :
     * </p>
     * <ul>
     *   <li>{@code 0.0} : valeur neutre</li>
     *   <li>{@code -1.5} : valeur négative (cas théorique)</li>
     *   <li>{@code 999.99} : valeur très élevée</li>
     * </ul>
     */
    @Test
    void testEdgeCasesForMoyenne() {
        AverageDTO averageDTO1 = new AverageDTO(1, 2023, 0.0, "Librairie A");
        assertThat(averageDTO1.getMoyenne()).isEqualTo(0.0);

        AverageDTO averageDTO2 = new AverageDTO(2, 2023, -1.5, "Librairie B");
        assertThat(averageDTO2.getMoyenne()).isEqualTo(-1.5);

        AverageDTO averageDTO3 = new AverageDTO(3, 2023, 999.99, "Librairie C");
        assertThat(averageDTO3.getMoyenne()).isEqualTo(999.99);
    }

    /**
     * Teste l'acceptation des valeurs {@code null} pour les champs optionnels.
     * <p>
     * Vérifie que {@code mois} et {@code annee}, qui ne portent aucune contrainte
     * de validation, acceptent des valeurs {@code null} sans déclencher de violation.
     * Seul le champ {@code librairie} est soumis à une contrainte ({@code @NotBlank}).
     * </p>
     */
    @Test
    void testNullValuesForOptionalFields() {
        AverageDTO averageDTO = new AverageDTO(null, null, 4.5, "Librairie A");

        assertThat(averageDTO.getMois()).isNull();
        assertThat(averageDTO.getAnnee()).isNull();
        assertThat(averageDTO.getMoyenne()).isEqualTo(4.5);
        assertThat(averageDTO.getLibrairie()).isEqualTo("Librairie A");

        Set<ConstraintViolation<AverageDTO>> violations = validator.validate(averageDTO);
        assertThat(violations).isEmpty();
    }
}

