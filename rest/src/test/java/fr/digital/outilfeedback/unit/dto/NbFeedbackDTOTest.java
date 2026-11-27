package fr.bpce.digital.outilfeedback.unit.dto;

import fr.bpce.digital.outilfeedback.dto.NbFeedbackDTO;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Classe de tests unitaires pour la classe {@link NbFeedbackDTO}.
 * <p>
 * Cette classe teste tous les aspects de {@link NbFeedbackDTO} incluant :
 * - Les constructeurs personnalisés (librairie seule, et constructeur paramétré complet)
 * - Les getters et setters de toutes les propriétés
 * - Le comportement de l'annotation {@code @NonNull} de Lombok sur le champ {@code librairie}
 * - Les méthodes générées par Lombok : {@code toString()}, {@code equals()} et {@code hashCode()}
 * - Les cas limites (valeurs nulles, valeurs extrêmes, chaînes vides)
 * - La cohérence avec des valeurs métier réalistes
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert) afin
 * de garantir la lisibilité et la maintenabilité des tests.
 * </p>
 *
 * @see NbFeedbackDTO
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
class NbFeedbackDTOTest {

    /**
     * Teste le constructeur personnalisé n'acceptant que le paramètre {@code librairie}.
     * <p>
     * Vérifie que :
     * <ul>
     *   <li>Le champ {@code librairie} est correctement initialisé avec la valeur fournie.</li>
     *   <li>Les champs {@code mois}, {@code annee} et {@code countFeedback} sont {@code null}
     *       car non renseignés par ce constructeur.</li>
     * </ul>
     * </p>
     */
    @Test
    void testConstructorWithLibrairieOnly() {
        // Act : On crée une instance de NbFeedbackDTO en utilisant le constructeur avec seulement la librairie.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO("Test Library");

        // Assert : Vérification des valeurs initiales des attributs de l'objet créé avec ce constructeur.
        assertThat(feedbackDTO.getMois()).isNull();
        assertThat(feedbackDTO.getAnnee()).isNull();
        assertThat(feedbackDTO.getCountFeedback()).isNull();
        assertThat(feedbackDTO.getLibrairie()).isEqualTo("Test Library");
    }

    /**
     * Teste le constructeur paramétré complet de {@link NbFeedbackDTO}.
     * <p>
     * Vérifie que tous les attributs ({@code mois}, {@code annee},
     * {@code countFeedback} et {@code librairie}) sont correctement initialisés
     * avec les valeurs passées en paramètres.
     * </p>
     */
    @Test
    void testParameterizedConstructor() {
        // Act : Création d'une instance de NbFeedbackDTO via le constructeur paramétré complet.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO(5, 2023, 10, "Librairie Test");

        // Assert : On vérifie que les valeurs des attributs correspondent aux valeurs passées au constructeur.
        assertThat(feedbackDTO.getMois()).isEqualTo(5);
        assertThat(feedbackDTO.getAnnee()).isEqualTo(2023);
        assertThat(feedbackDTO.getCountFeedback()).isEqualTo(10);
        assertThat(feedbackDTO.getLibrairie()).isEqualTo("Librairie Test");
    }

    /**
     * Teste les getters et setters de tous les champs de {@link NbFeedbackDTO}.
     * <p>
     * Vérifie que les valeurs assignées via les setters ({@code mois}, {@code annee},
     * {@code countFeedback} et {@code librairie}) sont correctement restituées
     * par les getters correspondants.
     * </p>
     */
    @Test
    void testSettersAndGetters() {
        // Arrange : Création d'une instance de NbFeedbackDTO pour effectuer le test.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO("Librairie Initiale");

        // Act : Utilisation des setters pour définir les valeurs des attributs de l'objet.
        feedbackDTO.setMois(3);
        feedbackDTO.setAnnee(2022);
        feedbackDTO.setCountFeedback(15);
        feedbackDTO.setLibrairie("Librairie Exemple");

        // Assert : Vérification que les getters restituent bien les valeurs définies par les setters.
        assertThat(feedbackDTO.getMois()).isEqualTo(3);
        assertThat(feedbackDTO.getAnnee()).isEqualTo(2022);
        assertThat(feedbackDTO.getCountFeedback()).isEqualTo(15);
        assertThat(feedbackDTO.getLibrairie()).isEqualTo("Librairie Exemple");
    }

    /**
     * Teste le comportement de {@code @NonNull} sur {@code librairie} dans le constructeur paramétré complet.
     * <p>
     * Vérifie que :
     * <ul>
     *   <li>Le constructeur paramétré personnalisé accepte {@code null} pour {@code librairie}
     *       car {@code @NonNull} de Lombok ne génère pas de validation dans les constructeurs
     *       écrits manuellement.</li>
     *   <li>En revanche, le setter généré par Lombok rejette {@code null} et lève
     *       une {@link NullPointerException}.</li>
     * </ul>
     * </p>
     */
    @Test
    void testNonNullLibrairieInConstructor() {
        // Arrange + Act : Le constructeur paramétré personnalisé accepte null pour librairie.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO(5, 2023, 10, null);
        assertThat(feedbackDTO.getLibrairie()).isNull();

        // Assert : Le setter généré par Lombok doit rejeter null avec une NullPointerException.
        assertThatThrownBy(() -> {
            feedbackDTO.setLibrairie(null);
        }).isInstanceOf(NullPointerException.class)
                .hasMessageContaining("librairie is marked non-null but is null");
    }

    /**
     * Teste le comportement du constructeur à un seul argument lorsque {@code librairie} est {@code null}.
     * <p>
     * Contrairement au constructeur paramétré complet, ce constructeur personnalisé
     * intègre une validation explicite de {@code @NonNull} et doit lever une
     * {@link NullPointerException} si {@code null} est passé en argument.
     * </p>
     */
    @Test
    void testConstructorWithNullLibrairie() {
        // Assert : Le constructeur à un seul argument doit rejeter null pour librairie.
        assertThatThrownBy(() -> {
            new NbFeedbackDTO((String) null);
        }).isInstanceOf(NullPointerException.class)
                .hasMessageContaining("librairie is marked non-null but is null");
    }

    /**
     * Teste que le setter de {@code librairie} rejette {@code null}.
     * <p>
     * Vérifie que l'annotation {@code @NonNull} de Lombok génère bien une
     * validation dans le setter et lève une {@link NullPointerException}
     * lorsqu'une valeur {@code null} est passée.
     * </p>
     */
    @Test
    void testSetLibrairieWithNull() {
        // Arrange : Création d'une instance valide.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO("Test Library");

        // Assert : Le setter doit lever une NullPointerException pour une valeur null.
        assertThatThrownBy(() -> {
            feedbackDTO.setLibrairie(null);
        }).isInstanceOf(NullPointerException.class)
                .hasMessageContaining("librairie is marked non-null but is null");
    }

    /**
     * Teste la méthode {@code toString()} générée par Lombok.
     * <p>
     * Vérifie que la représentation textuelle de {@link NbFeedbackDTO} contient
     * le nom de la classe ainsi que les valeurs de tous les champs
     * ({@code mois}, {@code annee}, {@code countFeedback}, {@code librairie}).
     * </p>
     */
    @Test
    void testToString() {
        // Arrange : Création d'une instance avec des valeurs connues.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO(3, 2023, 15, "Test Library");

        // Act : Appel de toString().
        String toStringResult = feedbackDTO.toString();

        // Assert : Vérification que toString contient le nom de la classe et les valeurs des champs.
        assertThat(toStringResult)
                .contains("mois=3")
                .contains("annee=2023")
                .contains("countFeedback=15")
                .contains("librairie=Test Library")
                .contains("NbFeedbackDTO");
    }

    /**
     * Teste la méthode {@code equals()} générée par Lombok.
     * <p>
     * Vérifie que :
     * <ul>
     *   <li>Deux instances ayant les mêmes valeurs sont considérées comme égales.</li>
     *   <li>Une instance différant sur au moins un champ n'est pas égale.</li>
     *   <li>Une instance est égale à elle-même (réflexivité).</li>
     *   <li>Une instance n'est pas égale à {@code null} ni à un objet d'un autre type.</li>
     * </ul>
     * </p>
     */
    @Test
    void testEquals() {
        // Arrange : Deux instances identiques et une instance différente.
        NbFeedbackDTO feedbackDTO1 = new NbFeedbackDTO(3, 2023, 15, "Test Library");
        NbFeedbackDTO feedbackDTO2 = new NbFeedbackDTO(3, 2023, 15, "Test Library");
        NbFeedbackDTO feedbackDTO3 = new NbFeedbackDTO(4, 2023, 15, "Test Library");

        // Assert : Vérification des règles d'égalité.
        assertThat(feedbackDTO1)
                .isEqualTo(feedbackDTO2)
                .isNotEqualTo(feedbackDTO3)
                .isEqualTo(feedbackDTO1)
                .isNotEqualTo(null)
                .isNotEqualTo("autre objet");
    }

    /**
     * Teste la méthode {@code hashCode()} générée par Lombok.
     * <p>
     * Vérifie la cohérence entre {@code equals()} et {@code hashCode()} :
     * <ul>
     *   <li>Deux instances égales doivent avoir le même {@code hashCode}.</li>
     *   <li>Deux instances différentes doivent avoir des {@code hashCode} distincts
     *       (dans la mesure du possible).</li>
     * </ul>
     * </p>
     */
    @Test
    void testHashCode() {
        // Arrange : Deux instances identiques et une instance différente.
        NbFeedbackDTO feedbackDTO1 = new NbFeedbackDTO(3, 2023, 15, "Test Library");
        NbFeedbackDTO feedbackDTO2 = new NbFeedbackDTO(3, 2023, 15, "Test Library");
        NbFeedbackDTO feedbackDTO3 = new NbFeedbackDTO(4, 2023, 15, "Test Library");

        // Assert : Vérification de la cohérence entre equals et hashCode.
        assertThat(feedbackDTO1).hasSameHashCodeAs(feedbackDTO2);
        assertThat(feedbackDTO1.hashCode()).isNotEqualTo(feedbackDTO3.hashCode());
    }

    /**
     * Teste les cas limites de {@link NbFeedbackDTO}.
     * <p>
     * Vérifie que :
     * <ul>
     *   <li>Les champs {@code mois}, {@code annee} et {@code countFeedback} acceptent {@code null}
     *       (seul {@code librairie} est contraint par {@code @NonNull}).</li>
     *   <li>Les valeurs extrêmes ({@link Integer#MAX_VALUE}, {@link Integer#MIN_VALUE}, {@code 0})
     *       sont correctement acceptées.</li>
     *   <li>Une chaîne vide est acceptée pour {@code librairie}.</li>
     * </ul>
     * </p>
     */
    @Test
    void testEdgeCases() {
        // Arrange : Création d'une instance avec une librairie initiale.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO("Empty Library");

        // Act + Assert : Les champs optionnels acceptent null (librairie exclue car @NonNull).
        feedbackDTO.setMois(null);
        feedbackDTO.setAnnee(null);
        feedbackDTO.setCountFeedback(null);
        // feedbackDTO.setLibrairie(null); // Ne peut pas être null à cause de @NonNull

        assertThat(feedbackDTO.getMois()).isNull();
        assertThat(feedbackDTO.getAnnee()).isNull();
        assertThat(feedbackDTO.getCountFeedback()).isNull();
        assertThat(feedbackDTO.getLibrairie()).isEqualTo("Empty Library");

        // Act + Assert : Les valeurs extrêmes sont correctement acceptées.
        feedbackDTO.setMois(Integer.MAX_VALUE);
        feedbackDTO.setAnnee(Integer.MIN_VALUE);
        feedbackDTO.setCountFeedback(0);
        feedbackDTO.setLibrairie(""); // Chaîne vide acceptée

        assertThat(feedbackDTO.getMois()).isEqualTo(Integer.MAX_VALUE);
        assertThat(feedbackDTO.getAnnee()).isEqualTo(Integer.MIN_VALUE);
        assertThat(feedbackDTO.getCountFeedback()).isZero();
        assertThat(feedbackDTO.getLibrairie()).isEmpty();
    }

    /**
     * Teste la cohérence de {@link NbFeedbackDTO} avec des valeurs métier réalistes.
     * <p>
     * Vérifie que les valeurs typiques d'un feedback métier respectent les
     * contraintes attendues : mois compris entre 1 et 12, année supérieure à 2000,
     * nombre de feedbacks positif ou nul, et librairie non vide.
     * </p>
     */
    @Test
    void testBusinessLogicValues() {
        // Arrange + Act : Création d'une instance avec des valeurs métier réalistes.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO(12, 2024, 150, "Spring Boot");

        // Assert : Vérification de la cohérence métier des valeurs.
        assertThat(feedbackDTO.getMois()).isBetween(1, 12);
        assertThat(feedbackDTO.getAnnee()).isGreaterThan(2000);
        assertThat(feedbackDTO.getCountFeedback()).isGreaterThanOrEqualTo(0);
        assertThat(feedbackDTO.getLibrairie()).isNotEmpty();
    }

    /**
     * Teste le constructeur à un seul argument et la complétion ultérieure via les setters.
     * <p>
     * Vérifie que :
     * <ul>
     *   <li>Après construction, seul {@code librairie} est initialisé ; les autres champs
     *       sont {@code null}.</li>
     *   <li>Les champs {@code mois}, {@code annee} et {@code countFeedback} peuvent être
     *       renseignés ultérieurement via les setters.</li>
     * </ul>
     * </p>
     */
    @Test
    void testConstructorWithOnlyLibrairie() {
        // Arrange + Act : Création via le constructeur à un seul argument.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO("Angular");

        // Assert : Seul librairie est initialisé, les autres champs sont null.
        assertThat(feedbackDTO.getLibrairie()).isEqualTo("Angular");
        assertThat(feedbackDTO.getMois()).isNull();
        assertThat(feedbackDTO.getAnnee()).isNull();
        assertThat(feedbackDTO.getCountFeedback()).isNull();

        // Act : Complétion des autres champs via les setters.
        feedbackDTO.setMois(6);
        feedbackDTO.setAnnee(2024);
        feedbackDTO.setCountFeedback(25);

        // Assert : Vérification des valeurs assignées.
        assertThat(feedbackDTO.getMois()).isEqualTo(6);
        assertThat(feedbackDTO.getAnnee()).isEqualTo(2024);
        assertThat(feedbackDTO.getCountFeedback()).isEqualTo(25);
    }

    /**
     * Teste la mutabilité du champ {@code librairie} après construction.
     * <p>
     * Vérifie que {@code librairie}, bien que marqué {@code @NonNull}, reste
     * modifiable après construction via le setter, à condition de fournir
     * une valeur non nulle.
     * </p>
     */
    @Test
    void testImmutableLibrairieAfterConstruction() {
        // Arrange : Création d'une instance avec une librairie initiale.
        NbFeedbackDTO feedbackDTO = new NbFeedbackDTO("React");
        assertThat(feedbackDTO.getLibrairie()).isEqualTo("React");

        // Act : Modification de la librairie via le setter.
        feedbackDTO.setLibrairie("Vue.js");

        // Assert : La nouvelle valeur est bien prise en compte.
        assertThat(feedbackDTO.getLibrairie()).isEqualTo("Vue.js");
    }
}
