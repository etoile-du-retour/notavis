package fr.digital.notavis.unit.dto;

import fr.digital.notavis.dto.FeedbackDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Classe de tests unitaires pour la classe {@link FeedbackDTO}.
 * <p>
 * Cette classe teste tous les aspects de {@link FeedbackDTO} incluant :
 * - Les getters et setters de toutes les propriétés
 * - Le constructeur sans argument généré par Lombok ({@code @NoArgsConstructor})
 * - Le constructeur avec tous les arguments généré par Lombok ({@code @AllArgsConstructor})
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert) afin
 * de garantir la lisibilité et la maintenabilité des tests.
 * </p>
 *
 * @see FeedbackDTO
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
class FeedbackDTOTest {

    /**
     * Instance de {@link FeedbackDTO} réinitialisée avant chaque test
     * via le constructeur sans argument.
     */
    private FeedbackDTO feedbackDTO;

    /**
     * Initialise une nouvelle instance de {@link FeedbackDTO} avant chaque test
     * afin de garantir l'isolation entre les scénarios.
     */
    @BeforeEach
    void setUp() {
        feedbackDTO = new FeedbackDTO();
    }

    /**
     * Teste le getter et le setter du champ {@code applicationUtilisatrice}.
     * <p>
     * Vérifie que la valeur assignée via le setter est correctement restituée
     * par le getter.
     * </p>
     */
    @Test
    void testApplicationUtilisatrice() {
          // Arrange : On définit une valeur pour l'attribut applicationUtilisatrice.
        String applicationUtilisatrice = "TestApp";

        // Act : On utilise le setter pour attribuer la valeur définie à l'attribut applicationUtilisatrice de l'objet feedbackDTO.
        feedbackDTO.setApplicationUtilisatrice(applicationUtilisatrice);

        // Assert : On vérifie que la valeur de l'attribut applicationUtilisatrice, récupérée grâce au getter, est bien égale à la valeur attribuée précédemment.
        assertEquals(applicationUtilisatrice, feedbackDTO.getApplicationUtilisatrice());
    }

    /**
     * Teste le getter et le setter du champ {@code commentaire}.
     * <p>
     * Vérifie que la valeur assignée via le setter est correctement restituée
     * par le getter.
     * </p>
     */
    @Test
    void testCommentaire() {
        // Arrange : On définit une valeur pour l'attribut commentaire.
        String commentaire = "This is a test comment.";

        // Act : On utilise le setter pour attribuer la valeur définie à l'attribut commentaire de l'objet feedbackDTO.
        feedbackDTO.setCommentaire(commentaire);

        // Assert : On vérifie que la valeur de l'attribut commentaire, récupérée grâce au getter, est bien égale à la valeur attribuée précédemment.
        assertEquals(commentaire, feedbackDTO.getCommentaire());
    }

    /**
     * Teste le getter et le setter du champ {@code idTicketJira}.
     * <p>
     * Vérifie que la valeur assignée via le setter est correctement restituée
     * par le getter.
     * </p>
     */
    @Test
    void testIdTicketJira() {
        // Arrange : On définit une valeur pour l'attribut idTicketJira.
        String idTicketJira = "JIRA-1234";

        // Act : On utilise le setter pour attribuer la valeur définie à l'attribut idTicketJira de l'objet feedbackDTO.
        feedbackDTO.setIdTicketJira(idTicketJira);

        // Assert : On vérifie que la valeur de l'attribut idTicketJira, récupérée grâce au getter, est bien égale à la valeur attribuée précédemment.
        assertEquals(idTicketJira, feedbackDTO.getIdTicketJira());
    }

    /**
     * Teste le getter et le setter du champ {@code librairie}.
     * <p>
     * Vérifie que la valeur assignée via le setter est correctement restituée
     * par le getter.
     * </p>
     */
    @Test
    void testLibrairie() {
        // Arrange : On définit une valeur pour l'attribut librairie.
        String librairie = "TestLib";

        // Act : On utilise le setter pour attribuer la valeur définie à l'attribut librairie de l'objet feedbackDTO.
        feedbackDTO.setLibrairie(librairie);

        // Assert : On vérifie que la valeur de l'attribut librairie, récupérée grâce au getter, est bien égale à la valeur attribuée précédemment.
        assertEquals(librairie, feedbackDTO.getLibrairie());
    }

    /**
     * Teste le getter et le setter du champ {@code noteComposants}.
     * <p>
     * Vérifie que la valeur entière assignée via le setter est correctement
     * restituée par le getter.
     * </p>
     */
    @Test
    void testNoteComposants() {
        // Arrange : On définit une valeur pour l'attribut noteComposants.
        int noteComposants = 5;

        // Act : On utilise le setter pour attribuer la valeur définie à l'attribut noteComposants de l'objet feedbackDTO.
        feedbackDTO.setNoteComposants(noteComposants);

        // Assert : On vérifie que la valeur de l'attribut noteComposants, récupérée grâce au getter, est bien égale à la valeur attribuée précédemment.
        assertEquals(noteComposants, feedbackDTO.getNoteComposants());
    }

    /**
     * Teste le getter et le setter du champ {@code noteDocumentation}.
     * <p>
     * Vérifie que la valeur entière assignée via le setter est correctement
     * restituée par le getter.
     * </p>
     */
    @Test
    void testNoteDocumentation() {
        // Arrange : On définit une valeur pour la note du document (noteDocumentation) que l'on va utiliser pour tester le getter et le setter.
        int noteDocumentation = 4;

        // Act : On utilise le setter pour définir la valeur de l'attribut noteDocumentation de l'objet feedbackDTO.
        feedbackDTO.setNoteDocumentation(noteDocumentation);

        // Assert : On vérifie que la valeur de l'attribut noteDocumentation récupérée avec le getter est bien égale à la valeur que l'on a définie avec le setter.
        assertEquals(noteDocumentation, feedbackDTO.getNoteDocumentation());
    }

    /**
     * Teste le getter et le setter du champ {@code dateAjout}.
     * <p>
     * Vérifie que :
     * <ul>
     *   <li>La valeur assignée via le setter n'est pas {@code null}.</li>
     *   <li>La valeur restituée par le getter est identique à celle assignée.</li>
     * </ul>
     * </p>
     */
    @Test
    void testDateAjout() {
        // Arrange : Création d'une instance de Date pour tester le getter et le setter de l'attribut dateAjout.
        Date dateAjout = new Date();

        // Act : On utilise le setter pour définir la valeur de l'attribut dateAjout.
        feedbackDTO.setDateAjout(dateAjout);

        // Assert 1 : L'attribut dateAjout ne doit pas être null (car on vient de lui assigner une valeur).
        assertNotNull(feedbackDTO.getDateAjout());

        // Assert 2 : La valeur de l'attribut dateAjout est bien celle que l'on a définie.
        assertEquals(dateAjout, feedbackDTO.getDateAjout());
    }

    /**
     * Teste le constructeur avec tous les arguments généré par Lombok ({@code @AllArgsConstructor}).
     * <p>
     * Vérifie que chaque attribut de l'objet {@link FeedbackDTO} est correctement
     * initialisé avec la valeur correspondante passée au constructeur :
     * {@code applicationUtilisatrice}, {@code commentaire}, {@code idTicketJira},
     * {@code librairie}, {@code noteComposants}, {@code noteDocumentation} et {@code dateAjout}.
     * </p>
     */
    @Test
    void testAllArgsConstructor() {
        // Arrange : Création d'une instance de Date que l'on utilisera pour initialiser le FeedbackDTO.
        Date dateAjout = new Date();

        // Act : Création d'une instance de FeedbackDTO via le constructeur avec tous les arguments.
        FeedbackDTO feedbackDTO2 = new FeedbackDTO("TestApp", "This is a test comment.", "JIRA-1234", "TestLib", 5, 4, dateAjout);

        // Assert : On vérifie que chaque attribut a bien été initialisé avec la valeur correspondante.
        assertEquals("TestApp", feedbackDTO2.getApplicationUtilisatrice());
        assertEquals("This is a test comment.", feedbackDTO2.getCommentaire());
        assertEquals("JIRA-1234", feedbackDTO2.getIdTicketJira());
        assertEquals("TestLib", feedbackDTO2.getLibrairie());
        assertEquals(5, feedbackDTO2.getNoteComposants());
        assertEquals(4, feedbackDTO2.getNoteDocumentation());
        assertEquals(dateAjout, feedbackDTO2.getDateAjout());
    }

    /**
     * Teste le constructeur sans argument généré par Lombok ({@code @NoArgsConstructor}).
     * <p>
     * Vérifie que le constructeur sans argument crée bien une instance non nulle
     * de {@link FeedbackDTO}, sans lever d'exception.
     * </p>
     */
    @Test
    void testNoArgsConstructor() {
        // Act : Création d'une instance de FeedbackDTO via le constructeur sans argument.
        FeedbackDTO feedbackDTO3 = new FeedbackDTO();

        // Assert : On vérifie que l'instance a bien été créée, c'est-à-dire qu'elle n'est pas nulle.
        assertNotNull(feedbackDTO3);
    }
}
