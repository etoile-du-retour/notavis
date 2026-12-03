package fr.digital.notavis.unit.controller;

import fr.digital.notavis.dto.FeedbackCreationDTO;
import fr.digital.notavis.service.FeedbackService;
import fr.digital.notavis.dto.FeedbackDTO;
import fr.digital.notavis.dto.AverageDTO;
import fr.digital.notavis.dto.NbFeedbackDTO;
import fr.digital.notavis.controller.FeedbackController;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.http.ResponseEntity;

import jakarta.validation.ValidationException;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

/**
 * Tests unitaires pour {@link FeedbackController}.
 *
 * <p>Valide les méthodes du contrôleur en isolation via Mockito
 * ({@link MockitoAnnotations}) :</p>
 * <ul>
 *   <li>{@code findAll()} — délégation au service et retour de la liste</li>
 *   <li>{@code saveFeedback()} — statut {@code 200 OK} et propagation
 *       d'une {@link ValidationException}</li>
 *   <li>{@code getNoteMoyenneComposants()} — statut {@code 200 OK} et corps
 *       égal aux {@link AverageDTO} du service</li>
 *   <li>{@code getNoteMoyenneDocumentation()} — même logique pour les notes documentation</li>
 *   <li>{@code getNbFeedback()} — statut {@code 200 OK} et corps
 *       égal aux {@link NbFeedbackDTO} du service</li>
 * </ul>
 *
 * @see FeedbackController
 * @see FeedbackService
 * @since 1.0
 */
class FeedbackControllerTest {

    /** Instance sous test, avec mocks injectés automatiquement par {@link MockitoAnnotations}. */
    @InjectMocks
    private FeedbackController controller;

    /** Mock de {@link FeedbackService} pour contrôler les réponses sans accès base de données. */
    @Mock
    private FeedbackService service;

    /**
     * Initialise les mocks via {@link MockitoAnnotations#openMocks(Object)}
     * avant chaque test pour garantir l'isolation entre les cas de test.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Vérifie que {@link FeedbackController#findAll()} délègue au service
     * et retourne la liste sans modification.
     */
    @Test
    void testFindAll() {
        // Arrange : Préparer une liste de FeedbackDTO et configurer le mock.
        List<FeedbackDTO> feedbackDTOList = new ArrayList<>();
        when(service.findAll()).thenReturn(feedbackDTOList);

        // Act : Appeler la méthode findAll du contrôleur.
        List<FeedbackDTO> result = controller.findAll();

        // Assert : Vérifier que le résultat est conforme aux attentes.
        assertEquals(feedbackDTOList, result);
        verify(service, times(1)).findAll();
    }

        /**
     * Vérifie que {@link FeedbackController#saveFeedback(FeedbackCreationDTO)}
     * retourne {@code 200 OK} et invoque le service une fois.
     */
    @Test
    void testSaveFeedback() {
        // Arrange : Créer un FeedbackCreationDTO à sauvegarder.
        FeedbackCreationDTO createDTO = new FeedbackCreationDTO();
        createDTO.setApplicationUtilisatrice("App Test");
        createDTO.setCommentaire("Excellent");
        createDTO.setIdTicketJira("JIRA-123");
        createDTO.setLibrairie("lib-test");
        createDTO.setNoteComposants(5);
        createDTO.setNoteDocumentation(4);

        // Act : Appeler la méthode saveFeedback du contrôleur.
        ResponseEntity<Void> response = controller.saveFeedback(createDTO);

        // Assert : Vérifier que la méthode saveFeedback du service a été appelée et le statut 201 Created.
        assertEquals(201, response.getStatusCode().value());
        verify(service, times(1)).saveFeedback(createDTO);
    }

    /**
     * Vérifie qu'une {@link ValidationException} levée par le service
     * est bien propagée par {@link FeedbackController#saveFeedback(FeedbackCreationDTO)}.
     */
    @Test
    void testSaveFeedback_ValidationException() {
        // Arrange : Créer un FeedbackCreationDTO et simuler une exception.
        FeedbackCreationDTO createDTO = new FeedbackCreationDTO();
        createDTO.setApplicationUtilisatrice("App Test");
        createDTO.setCommentaire("Invalid comment");
        createDTO.setIdTicketJira("INVALID-ID");
        createDTO.setLibrairie("lib-test");
        createDTO.setNoteComposants(-1); // Note invalide pour déclencher l'exception
        createDTO.setNoteDocumentation(10); // Note invalide pour déclencher l'exception

        // Configurer le mock pour lever une ValidationException
        doThrow(new ValidationException("Données invalides"))
                .when(service).saveFeedback(createDTO);

        // Act & Assert : Appeler la méthode et vérifier que l'exception est propagée
        assertThrows(ValidationException.class, () -> {
            controller.saveFeedback(createDTO);
        });

        // Vérifier que le service a bien été appelé
        verify(service, times(1)).saveFeedback(createDTO);
    }

    /**
     * Vérifie que {@link FeedbackController#getNoteMoyenneComposants()} retourne
     * {@code 200 OK} avec les {@link AverageDTO} fournis par le service.
     */
    @Test
    void testGetNoteMoyenneComposants() {
        // Arrange : Préparer des données d'attente pour le test.
        AverageDTO average1 = new AverageDTO(10, 2024, 3.5, "lib123");
        AverageDTO average2 = new AverageDTO(10, 2024, 4.0, "lib124");
        List<AverageDTO> expectedAverages = Arrays.asList(average1, average2);

        when(service.getNoteMoyenneComposantsSortByDate()).thenReturn(expectedAverages);

        // Act : Appeler la méthode getNoteMoyenneComposants du contrôleur.
        ResponseEntity<List<AverageDTO>> response = controller.getNoteMoyenneComposants();

        // Assert : Vérifier que le résultat est conforme aux attentes.
        assertEquals(200, response.getStatusCode().value());
        assertEquals(expectedAverages, response.getBody());
        verify(service, times(1)).getNoteMoyenneComposantsSortByDate();
    }

    /**
     * Vérifie que {@link FeedbackController#getNoteMoyenneDocumentation()} retourne
     * {@code 200 OK} avec les {@link AverageDTO} fournis par le service.
     */
    @Test
    void testGetNoteMoyenneDocumentation() {
        // Arrange : Préparer des données d'attente pour le test.
        AverageDTO average1 = new AverageDTO(10, 2024, 3.0, "doc123");
        AverageDTO average2 = new AverageDTO(10, 2024, 4.0, "doc124");
        List<AverageDTO> expectedAverages = Arrays.asList(average1, average2);

        when(service.getNoteMoyenneDocumentationSortByDate()).thenReturn(expectedAverages);

        // Act : Appeler la méthode getNoteMoyenneDocumentation du contrôleur.
        ResponseEntity<List<AverageDTO>> response = controller.getNoteMoyenneDocumentation();

        // Assert : Vérifier que le résultat est conforme aux attentes.
        assertEquals(200, response.getStatusCode().value());
        assertEquals(expectedAverages, response.getBody());
        verify(service, times(1)).getNoteMoyenneDocumentationSortByDate();
    }

    /**
     * Vérifie que {@link FeedbackController#getNbFeedback()} retourne
     * {@code 200 OK} avec les {@link NbFeedbackDTO} fournis par le service.
     */
    @Test
    void testGetNbFeedback_WithResults() {
        // Arrange : Préparer des résultats simulés pour le test.
        List<NbFeedbackDTO> mockFeedback = new ArrayList<>();
        mockFeedback.add(new NbFeedbackDTO(1, 2023, 10, "Librairie A"));
        mockFeedback.add(new NbFeedbackDTO(2, 2023, 5, "Librairie B"));
        when(service.getNbFeedbackByMonth()).thenReturn(mockFeedback);

        // Act : Appeler la méthode getNbFeedback du contrôleur.
        ResponseEntity<List<NbFeedbackDTO>> response = controller.getNbFeedback();

        // Assert : Vérifier que le résultat est conforme aux attentes.
        assertEquals(200, response.getStatusCode().value());
        assertEquals(mockFeedback, response.getBody());
        verify(service, times(1)).getNbFeedbackByMonth();
    }
}
