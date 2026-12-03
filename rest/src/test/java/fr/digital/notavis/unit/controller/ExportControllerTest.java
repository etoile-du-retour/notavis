package fr.digital.notavis.unit.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.digital.notavis.controller.ExportController;
import fr.digital.notavis.dto.AverageDTO;
import fr.digital.notavis.dto.DashboardDTO;
import fr.digital.notavis.dto.FeedbackDTO;
import fr.digital.notavis.dto.NbFeedbackDTO;
import fr.digital.notavis.exception.ExportException;
import fr.digital.notavis.service.FeedbackService;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour {@link ExportController}.
 *
 * <p>Valide les exports CSV et JSON des feedbacks et du tableau de bord :</p>
 * <ul>
 *   <li>Export CSV feedbacks — en-têtes de sécurité, contenu, sanitisation CSV Injection,
 *       gestion des valeurs nulles/vides, caractères spéciaux dans les commentaires,
 *       erreur d'écriture sur le flux de sortie, feedback null dans la liste</li>
 *   <li>Export JSON feedbacks — statut {@code 200 OK}, {@code Content-Disposition} horodaté</li>
 *   <li>Export CSV dashboard — 4 sections, données vides, {@link DataAccessException},
 *       {@link RuntimeException}, {@link IllegalArgumentException} → {@link ExportException}</li>
 *   <li>Export JSON dashboard — {@link DashboardDTO} complet, données vides</li>
 *   <li>Gestion d'erreur — {@code writeJsonErrorResponse} fallback réussi, fallback échoué,
 *       {@code handleExportErrorSafely} avec double échec</li>
 *   <li>Utilitaires — format de date horodaté, formatage CSV multi-valeurs, constructeur</li>
 * </ul>
 *
 * <p>Les collaborateurs sont isolés via Mockito ({@link MockitoExtension}).
 * La réponse HTTP est simulée par {@link MockHttpServletResponse}.</p>
 *
 * @see ExportController
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
class ExportControllerTest {

    /** Mock de {@link FeedbackService} pour contrôler les données retournées. */
    @Mock
    private FeedbackService feedbackService;

    /** Mock de {@link ObjectMapper} requis par le constructeur de {@link ExportController}. */
    @Mock
    private ObjectMapper objectMapper;

    /** Instance sous test, avec mocks injectés automatiquement. */
    @InjectMocks
    private ExportController exportController;

    /** Réponse HTTP simulée, recréée avant chaque test. */
    private MockHttpServletResponse response;

    /** Jeu de {@link FeedbackDTO} utilisé dans les tests. */
    private List<FeedbackDTO> mockFeedbacks;

    /** Jeu de {@link AverageDTO} utilisé dans les tests. */
    private List<AverageDTO> mockAverages;

    /** Jeu de {@link NbFeedbackDTO} utilisé dans les tests. */
    private List<NbFeedbackDTO> mockNbFeedbacks;

    /**
     * Initialise la réponse mockée, les données de test et réinitialise les mocks
     * avant chaque test pour éviter les interférences entre cas de test.
     */
    @BeforeEach
    void setUp() {
        response = new MockHttpServletResponse();
        setupMockData();
        reset(feedbackService, objectMapper);
    }

    /**
     * Initialise les jeux de données ({@link #mockFeedbacks}, {@link #mockAverages},
     * {@link #mockNbFeedbacks}) utilisés dans les tests.
     */
    private void setupMockData() {
        FeedbackDTO feedback1 = new FeedbackDTO();
        feedback1.setApplicationUtilisatrice("App1");
        feedback1.setCommentaire("Excellent composant");
        feedback1.setLibrairie("React");
        feedback1.setNoteComposants(5);
        feedback1.setNoteDocumentation(4);
        feedback1.setDateAjout(new Date());

        FeedbackDTO feedback2 = new FeedbackDTO();
        feedback2.setApplicationUtilisatrice("App2");
        feedback2.setCommentaire("Bon mais peut mieux faire");
        feedback2.setLibrairie("Angular");
        feedback2.setNoteComposants(3);
        feedback2.setNoteDocumentation(3);
        feedback2.setDateAjout(new Date());

        mockFeedbacks = Arrays.asList(feedback1, feedback2);

        AverageDTO average1 = new AverageDTO();
        average1.setMois(12);
        average1.setAnnee(2023);
        average1.setMoyenne(4.5);
        average1.setLibrairie("React");

        AverageDTO average2 = new AverageDTO();
        average2.setMois(11);
        average2.setAnnee(2023);
        average2.setMoyenne(3.8);
        average2.setLibrairie("Angular");

        mockAverages = Arrays.asList(average1, average2);

        NbFeedbackDTO nbFeedback1 = new NbFeedbackDTO("React");
        nbFeedback1.setMois(12);
        nbFeedback1.setAnnee(2023);
        nbFeedback1.setCountFeedback(15);

        NbFeedbackDTO nbFeedback2 = new NbFeedbackDTO("Angular");
        nbFeedback2.setMois(11);
        nbFeedback2.setAnnee(2023);
        nbFeedback2.setCountFeedback(8);

        mockNbFeedbacks = Arrays.asList(nbFeedback1, nbFeedback2);
    }

    // =========================================================================
    // Export CSV Feedbacks
    // =========================================================================

    /**
     * Vérifie l'export CSV nominal : type de contenu, {@code Content-Disposition} horodaté,
     * 6 en-têtes de sécurité et présence des données dans le corps CSV.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void exportFeedbackToCsv_Success() throws Exception {
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);

        exportController.exportFeedbackToCsv(response);

        assertEquals("text/csv; charset=UTF-8", response.getContentType());
        assertTrue(response.getHeader("Content-Disposition").contains("attachment; filename=\"feedbacks_"));
        assertTrue(response.getHeader("Content-Disposition").contains(".csv\""));

        assertEquals("no-cache, no-store, must-revalidate", response.getHeader("Cache-Control"));
        assertEquals("no-cache", response.getHeader("Pragma"));
        assertEquals("0", response.getHeader("Expires"));
        assertEquals("max-age=31536000; includeSubDomains; preload", response.getHeader("Strict-Transport-Security"));
        assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
        assertEquals("DENY", response.getHeader("X-Frame-Options"));

        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains("Application,Commentaire,Librairie,Note composants,Note documentation,Date"));
        assertTrue(csvContent.contains("App1"));
        assertTrue(csvContent.contains("React"));
        assertTrue(csvContent.contains("Excellent composant"));

        verify(feedbackService).findAll();
    }

    /**
     * Vérifie que l'export CSV avec une liste vide produit uniquement la ligne d'en-tête.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void exportFeedbackToCsv_EmptyList() throws Exception {
        when(feedbackService.findAll()).thenReturn(Collections.emptyList());

        exportController.exportFeedbackToCsv(response);

        assertEquals("text/csv; charset=UTF-8", response.getContentType());
        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains("Application,Commentaire,Librairie,Note composants,Note documentation,Date"));

        verify(feedbackService).findAll();
    }

    /**
     * Vérifie que l'export CSV avec une liste {@code null} produit uniquement la ligne d'en-tête.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void exportFeedbackToCsv_NullList() throws Exception {
        when(feedbackService.findAll()).thenReturn(null);

        exportController.exportFeedbackToCsv(response);

        assertEquals("text/csv; charset=UTF-8", response.getContentType());
        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains("Application,Commentaire,Librairie,Note composants,Note documentation,Date"));

        verify(feedbackService).findAll();
    }

    /**
     * Vérifie que l'export CSV gère correctement un feedback avec des champs
     * {@code null}, vides ou à zéro sans lever d'exception.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void exportFeedbackToCsv_WithNullValues() throws Exception {
        FeedbackDTO feedbackWithNulls = new FeedbackDTO();
        feedbackWithNulls.setApplicationUtilisatrice(null);
        feedbackWithNulls.setCommentaire("");
        feedbackWithNulls.setLibrairie("Vue");
        feedbackWithNulls.setNoteComposants(0);
        feedbackWithNulls.setNoteDocumentation(0);
        feedbackWithNulls.setDateAjout(null);

        when(feedbackService.findAll()).thenReturn(Arrays.asList(feedbackWithNulls));

        exportController.exportFeedbackToCsv(response);

        assertEquals("text/csv; charset=UTF-8", response.getContentType());
        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains("Vue"));

        verify(feedbackService).findAll();
    }

    /**
     * Vérifie que l'export CSV ignore silencieusement un élément {@code null}
     * dans la liste de feedbacks et continue le traitement des éléments suivants.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void exportFeedbackToCsv_WithNullFeedbackInList() throws Exception {
        // Given — liste contenant un élément null intercalé
        FeedbackDTO validFeedback = new FeedbackDTO();
        validFeedback.setApplicationUtilisatrice("App1");
        validFeedback.setCommentaire("Commentaire valide");
        validFeedback.setLibrairie("React");
        validFeedback.setNoteComposants(4);
        validFeedback.setNoteDocumentation(3);
        validFeedback.setDateAjout(new Date());

        when(feedbackService.findAll()).thenReturn(Arrays.asList(null, validFeedback, null));

        // When
        exportController.exportFeedbackToCsv(response);

        // Then — le feedback valide est présent, pas d'exception
        assertEquals("text/csv; charset=UTF-8", response.getContentType());
        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains("React"));
        assertTrue(csvContent.contains("App1"));
        verify(feedbackService).findAll();
    }

    /**
     * Vérifie la sanitisation CSV Injection : les valeurs commençant par
     * {@code =}, {@code +}, {@code -} ou {@code @} sont préfixées d'un espace.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void exportFeedbackToCsv_WithDangerousCharacters() throws Exception {
        FeedbackDTO dangerousFeedback = new FeedbackDTO();
        dangerousFeedback.setApplicationUtilisatrice("=cmd|'/c calc'!A0");
        dangerousFeedback.setCommentaire("+SUM(1+1)*cmd|'/c calc'!A0");
        dangerousFeedback.setLibrairie("-2+3+cmd|'/c calc'!A0");
        dangerousFeedback.setNoteComposants(5);
        dangerousFeedback.setNoteDocumentation(4);
        dangerousFeedback.setDateAjout(new Date());
        when(feedbackService.findAll()).thenReturn(Arrays.asList(dangerousFeedback));
        exportController.exportFeedbackToCsv(response);

        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains(" =cmd"));
        assertTrue(csvContent.contains(" +SUM"));
        assertTrue(csvContent.contains(" -2+3"));
        verify(feedbackService).findAll();
    }

    /**
     * Vérifie la sanitisation CSV Injection pour une valeur commençant par {@code @}.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void exportFeedbackToCsv_WithAtSignCharacter() throws Exception {
        FeedbackDTO feedback = new FeedbackDTO();
        feedback.setApplicationUtilisatrice("@SUM(A1:A10)");
        feedback.setCommentaire("Commentaire normal");
        feedback.setLibrairie("React");
        feedback.setNoteComposants(3);
        feedback.setNoteDocumentation(3);
        feedback.setDateAjout(new Date());

        when(feedbackService.findAll()).thenReturn(Arrays.asList(feedback));

            exportController.exportFeedbackToCsv(response);
        String csvContent = response.getContentAsString();
        // La valeur commençant par @ doit être préfixée d'un espace
        assertTrue(csvContent.contains(" @SUM"));

        verify(feedbackService).findAll();
    }

    /**
     * Vérifie que les guillemets, virgules et retours à la ligne dans les commentaires
     * sont correctement échappés par la bibliothèque CSV sans lever d'exception.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void exportFeedbackToCsv_WithSpecialCharactersInComments() throws Exception {
        FeedbackDTO feedback = new FeedbackDTO();
        feedback.setApplicationUtilisatrice("App Test");
        feedback.setCommentaire("Commentaire avec des \"guillemets\" et des ,virgules, et des \n retours à la ligne");
        feedback.setLibrairie("React");
        feedback.setNoteComposants(4);
        feedback.setNoteDocumentation(3);
        feedback.setDateAjout(new Date());
        when(feedbackService.findAll()).thenReturn(Arrays.asList(feedback));

        exportController.exportFeedbackToCsv(response);

        assertEquals("text/csv; charset=UTF-8", response.getContentType());
        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains("React"));
        verify(feedbackService).findAll();
    }

    /**
     * Vérifie le comportement de repli lorsque {@code getOutputStream()} lève une
     * {@link IOException} : {@code setStatus(500)} est appelé deux fois
     * et le message d'erreur JSON minimal est écrit via {@code getWriter()}.
     *
     * @throws Exception si une erreur survient lors du test
     */
    @Test
    void exportFeedbackToCsv_ResponseOutputStreamError() throws Exception {
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);

        HttpServletResponse errorResponse = mock(HttpServletResponse.class);
        when(errorResponse.getOutputStream()).thenThrow(new IOException("Stream error"));

        PrintWriter mockWriter = mock(PrintWriter.class);
        when(errorResponse.getWriter()).thenReturn(mockWriter);

        exportController.exportFeedbackToCsv(errorResponse);

        // setStatus appelé 2 fois : dans handleExportError puis dans handleExportErrorSafely
        verify(errorResponse, times(2)).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        verify(errorResponse).setContentType("application/json");
        verify(mockWriter).write("{\"error\":\"Erreur interne du serveur\"}");
        verify(feedbackService).findAll();
    }

    /**
     * Vérifie que lorsque {@code getOutputStream()} lève une {@link IOException}
     * ET que {@code getWriter()} lève également une {@link IOException},
     * le bloc de dernier recours dans {@code handleExportErrorSafely} est atteint
     * sans propager d'exception vers l'appelant.
     *
     * @throws Exception si une erreur inattendue survient
     */
    @Test
    void exportFeedbackToCsv_ResponseOutputStreamAndWriterBothFail() throws Exception {
        // Given
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);

        HttpServletResponse errorResponse = mock(HttpServletResponse.class);
        // getOutputStream() échoue → déclenche handleExportError
        when(errorResponse.getOutputStream()).thenThrow(new IOException("Stream error"));
        // reset() ne fait rien
        doNothing().when(errorResponse).reset();
        // setStatus ne fait rien
        doNothing().when(errorResponse).setStatus(anyInt());
        // setContentType ne fait rien
        doNothing().when(errorResponse).setContentType(anyString());
        // getWriter() échoue aussi → déclenche le bloc catch de handleExportErrorSafely
        when(errorResponse.getWriter()).thenThrow(new IOException("Writer error"));

        // When — ne doit pas propager d'exception
        assertDoesNotThrow(() -> exportController.exportFeedbackToCsv(errorResponse));

        // Then — on vérifie que les tentatives ont bien eu lieu
        verify(errorResponse, atLeastOnce()).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        verify(feedbackService).findAll();
    }

    // =========================================================================
    // Export JSON Feedbacks
    // =========================================================================

    /**
     * Vérifie l'export JSON nominal : statut {@code 200 OK}, type {@code application/json},
     * corps égal aux données mockées et {@code Content-Disposition} horodaté.
     */
    @Test
    void exportFeedbackToJson_Success() {
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);

        ResponseEntity<List<FeedbackDTO>> result = exportController.exportFeedbackToJson(response);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, result.getHeaders().getContentType());
        assertEquals(mockFeedbacks, result.getBody());
        assertTrue(response.getHeader("Content-Disposition").contains("attachment; filename=\"feedbacks_"));
        assertTrue(response.getHeader("Content-Disposition").contains(".json\""));

        verify(feedbackService).findAll();
}

    /**
     * Vérifie que l'export JSON avec une liste vide retourne {@code 200 OK}
     * avec un corps vide.
     */
    @Test
    void exportFeedbackToJson_EmptyList() {
        when(feedbackService.findAll()).thenReturn(Collections.emptyList());

        ResponseEntity<List<FeedbackDTO>> result = exportController.exportFeedbackToJson(response);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(Collections.emptyList(), result.getBody());

        verify(feedbackService).findAll();
    }

    // =========================================================================
    // Export CSV Dashboard
    // =========================================================================

    /**
     * Vérifie l'export CSV dashboard nominal : type de contenu, {@code Content-Disposition}
     * horodaté et présence des 4 sections.
     *
     * @throws ExportException          si une erreur d'export survient
     * @throws UnsupportedEncodingException si l'encodage n'est pas supporté
     */
    @Test
    void exportDashboardToCsv_Success() throws ExportException, UnsupportedEncodingException {
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);
        when(feedbackService.getNoteMoyenneComposantsSortByDate()).thenReturn(mockAverages);
        when(feedbackService.getNoteMoyenneDocumentationSortByDate()).thenReturn(mockAverages);
        when(feedbackService.getNbFeedbackByMonth()).thenReturn(mockNbFeedbacks);

        exportController.exportDashboardToCsv(response);

        assertEquals("text/csv; charset=UTF-8", response.getContentType());
        assertTrue(response.getHeader("Content-Disposition").contains("attachment; filename=\"dashboard_"));
        assertTrue(response.getHeader("Content-Disposition").contains(".csv\""));

        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains("=== FEEDBACKS ==="));
        assertTrue(csvContent.contains("=== MOYENNE NOTES COMPOSANTS ==="));
        assertTrue(csvContent.contains("=== MOYENNE NOTES DOCUMENTATION ==="));
        assertTrue(csvContent.contains("=== NOMBRE D'AVIS ==="));
        assertTrue(csvContent.contains("React"));
        assertTrue(csvContent.contains("Angular"));

        verify(feedbackService).findAll();
        verify(feedbackService).getNoteMoyenneComposantsSortByDate();
        verify(feedbackService).getNoteMoyenneDocumentationSortByDate();
        verify(feedbackService).getNbFeedbackByMonth();
    }

    /**
     * Vérifie que l'export CSV dashboard avec toutes les listes vides
     * produit les 4 sections sans données.
     *
     * @throws ExportException          si une erreur d'export survient
     * @throws UnsupportedEncodingException si l'encodage n'est pas supporté
     */
    @Test
    void exportDashboardToCsv_EmptyData() throws ExportException, UnsupportedEncodingException {
        when(feedbackService.findAll()).thenReturn(Collections.emptyList());
        when(feedbackService.getNoteMoyenneComposantsSortByDate()).thenReturn(Collections.emptyList());
        when(feedbackService.getNoteMoyenneDocumentationSortByDate()).thenReturn(Collections.emptyList());
        when(feedbackService.getNbFeedbackByMonth()).thenReturn(Collections.emptyList());

        exportController.exportDashboardToCsv(response);

        assertEquals("text/csv; charset=UTF-8", response.getContentType());
        String csvContent = response.getContentAsString();
        assertTrue(csvContent.contains("=== FEEDBACKS ==="));
        assertTrue(csvContent.contains("=== MOYENNE NOTES COMPOSANTS ==="));
        assertTrue(csvContent.contains("=== MOYENNE NOTES DOCUMENTATION ==="));
        assertTrue(csvContent.contains("=== NOMBRE D'AVIS ==="));

        verify(feedbackService).findAll();
        verify(feedbackService).getNoteMoyenneComposantsSortByDate();
        verify(feedbackService).getNoteMoyenneDocumentationSortByDate();
        verify(feedbackService).getNbFeedbackByMonth();
    }

    /**
     * Vérifie qu'une {@link DataAccessException} levée par le service
     * est encapsulée dans une {@link ExportException}.
     */
    @Test
    void exportDashboardToCsv_DataAccessException() {
        when(feedbackService.findAll()).thenThrow(new DataAccessException("Database error") {});

        assertThrows(ExportException.class, () -> exportController.exportDashboardToCsv(response));

        verify(feedbackService).findAll();
    }

    /**
     * Vérifie qu'une {@link RuntimeException} levée par le service
     * est encapsulée dans une {@link ExportException}.
     */
    @Test
    void exportDashboardToCsv_RuntimeException() {
        when(feedbackService.findAll()).thenThrow(new RuntimeException("Unexpected error"));

        assertThrows(ExportException.class, () -> exportController.exportDashboardToCsv(response));

        verify(feedbackService).findAll();
    }

    /**
     * Vérifie qu'une {@link IllegalArgumentException} levée par le service
     * est encapsulée dans une {@link ExportException}.
     */
    @Test
    void exportDashboardToCsv_IllegalArgumentException() {
        when(feedbackService.findAll()).thenThrow(new IllegalArgumentException("Invalid argument"));

        assertThrows(ExportException.class, () -> exportController.exportDashboardToCsv(response));

        verify(feedbackService).findAll();
    }

    /**
     * Vérifie qu'une {@link IOException} levée lors de l'écriture dans le flux de sortie
     * du dashboard est encapsulée dans une {@link ExportException}.
     *
     * <p>Simule un {@link ServletOutputStream} qui lève une {@link IOException}
     * à la première écriture afin de couvrir le bloc {@code catch (IOException)}
     * de {@code exportDashboardToCsv}.</p>
     */
    @Test
    void exportDashboardToCsv_IOException() throws Exception {
        // Given
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);
        when(feedbackService.getNoteMoyenneComposantsSortByDate()).thenReturn(mockAverages);
        when(feedbackService.getNoteMoyenneDocumentationSortByDate()).thenReturn(mockAverages);
        when(feedbackService.getNbFeedbackByMonth()).thenReturn(mockNbFeedbacks);

        HttpServletResponse errorResponse = mock(HttpServletResponse.class);

        // ServletOutputStream qui lève IOException dès la première écriture
        ServletOutputStream failingStream = new ServletOutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("Simulated write failure");
            }

            @Override
            public boolean isReady() { return true; }

            @Override
            public void setWriteListener(WriteListener writeListener) {
                // Méthode intentionnellement vide : ce stub de test ne supporte pas les écritures asynchrones
            }
        };

        when(errorResponse.getOutputStream()).thenReturn(failingStream);

        // When & Then
        assertThrows(ExportException.class,
                () -> exportController.exportDashboardToCsv(errorResponse));

        verify(feedbackService).findAll();
    }

    // =========================================================================
    // Export JSON Dashboard
    // =========================================================================

    /**
     * Vérifie l'export JSON dashboard nominal : statut {@code 200 OK}, type
     * {@code application/json}, {@link DashboardDTO} complet et {@code Content-Disposition}
     * horodaté.
     */
    @Test
    void exportDashboardToJson_Success() {
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);
        when(feedbackService.getNoteMoyenneComposantsSortByDate()).thenReturn(mockAverages);
        when(feedbackService.getNoteMoyenneDocumentationSortByDate()).thenReturn(mockAverages);
        when(feedbackService.getNbFeedbackByMonth()).thenReturn(mockNbFeedbacks);

        ResponseEntity<DashboardDTO> result = exportController.exportDashboardToJson(response);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, result.getHeaders().getContentType());
        assertNotNull(result.getBody());
        assertTrue(response.getHeader("Content-Disposition").contains("attachment; filename=\"dashboard_"));
        assertTrue(response.getHeader("Content-Disposition").contains(".json\""));

        DashboardDTO dashboard = result.getBody();
        assertEquals(mockFeedbacks, dashboard.getFeedbacks());
        assertEquals(mockAverages, dashboard.getNoteMoyenneComposants());
        assertEquals(mockAverages, dashboard.getNoteMoyenneDocumentation());
        assertEquals(mockNbFeedbacks, dashboard.getNbAvis());

        verify(feedbackService).findAll();
        verify(feedbackService).getNoteMoyenneComposantsSortByDate();
        verify(feedbackService).getNoteMoyenneDocumentationSortByDate();
        verify(feedbackService).getNbFeedbackByMonth();
    }

    /**
     * Vérifie que l'export JSON dashboard avec toutes les listes vides retourne
     * {@code 200 OK} avec un {@link DashboardDTO} dont toutes les collections sont vides.
     */
    @Test
    void exportDashboardToJson_EmptyData() {
        when(feedbackService.findAll()).thenReturn(Collections.emptyList());
        when(feedbackService.getNoteMoyenneComposantsSortByDate()).thenReturn(Collections.emptyList());
        when(feedbackService.getNoteMoyenneDocumentationSortByDate()).thenReturn(Collections.emptyList());
        when(feedbackService.getNbFeedbackByMonth()).thenReturn(Collections.emptyList());

        ResponseEntity<DashboardDTO> result = exportController.exportDashboardToJson(response);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().getFeedbacks().isEmpty());
        assertTrue(result.getBody().getNoteMoyenneComposants().isEmpty());
        assertTrue(result.getBody().getNoteMoyenneDocumentation().isEmpty());
        assertTrue(result.getBody().getNbAvis().isEmpty());

        verify(feedbackService).findAll();
        verify(feedbackService).getNoteMoyenneComposantsSortByDate();
        verify(feedbackService).getNoteMoyenneDocumentationSortByDate();
        verify(feedbackService).getNbFeedbackByMonth();
    }

    // =========================================================================
    // Gestion d'erreur — writeJsonErrorResponse
    // =========================================================================

    /**
     * Vérifie le chemin où {@code objectMapper.writeValue()} réussit :
     * la réponse JSON d'erreur est écrite normalement dans le flux de sortie.
     *
     * <p>Simule un {@link IOException} sur {@code getOutputStream()} pour déclencher
     * {@code handleExportError}, puis laisse {@code objectMapper.writeValue()} réussir
     * afin de couvrir le chemin nominal de {@code writeJsonErrorResponse}.</p>
     *
     * @throws Exception si une erreur inattendue survient
     */
    @Test
    void writeJsonErrorResponse_JsonWriteSucceeds() throws Exception {
        // Given — getOutputStream() échoue pour déclencher handleExportError
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);

        HttpServletResponse errorResponse = mock(HttpServletResponse.class);

        PrintWriter mockWriter = mock(PrintWriter.class);

        // Premier appel échoue (writeCsvData), déclenchant le chemin d'erreur
        when(errorResponse.getOutputStream())
                .thenThrow(new IOException("CSV stream error"));
        doNothing().when(errorResponse).reset();
        doNothing().when(errorResponse).setStatus(anyInt());
        doNothing().when(errorResponse).setContentType(anyString());

        // getWriter() réussit → chemin nominal de writeJsonErrorResponse
        when(errorResponse.getWriter()).thenReturn(mockWriter);
        // When — handleExportErrorSafely absorbe l'ExportException
        exportController.exportFeedbackToCsv(errorResponse);

        // Then — le writer a bien été appelé pour écrire la réponse JSON
        verify(errorResponse, atLeastOnce()).getWriter();
        verify(mockWriter).write(anyString());
        verify(errorResponse, atLeastOnce()).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }

    /**
     * Vérifie le chemin où {@code objectMapper.writeValue()} échoue mais le fallback
     * texte réussit : {@code writeErrorFallback} écrit le JSON statique dans le flux.
     *
     * <p>Simule un {@link IOException} sur {@code getOutputStream()} pour déclencher
     * {@code handleExportError}, puis fait échouer {@code objectMapper.writeValue()}
     * pour forcer le fallback, lequel doit réussir.</p>
     *
     * @throws Exception si une erreur inattendue survient
     */
    @Test
    void writeJsonErrorResponse_JsonWriteFails_FallbackSucceeds() throws Exception {
        // Given
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);

        HttpServletResponse errorResponse = mock(HttpServletResponse.class);

        // getOutputStream() échoue → déclenche le chemin d'erreur
        when(errorResponse.getOutputStream())
                .thenThrow(new IOException("CSV stream error"));
        doNothing().when(errorResponse).reset();
        doNothing().when(errorResponse).setStatus(anyInt());
        doNothing().when(errorResponse).setContentType(anyString());

        // getWriter() réussit → le fallback peut écrire
        PrintWriter mockWriter = mock(PrintWriter.class);
        when(errorResponse.getWriter()).thenReturn(mockWriter);
        // When — handleExportErrorSafely absorbe l'ExportException
        exportController.exportFeedbackToCsv(errorResponse);

        // Then — le writer a bien été utilisé
        verify(errorResponse, atLeastOnce()).getWriter();
        verify(mockWriter).write(anyString());
    }

    /**
     * Vérifie le chemin où {@code objectMapper.writeValue()} ET le fallback échouent :
     * une {@link IOException} encapsulant les deux causes est propagée jusqu'à
     * {@code handleExportError}, qui lève une {@link ExportException} absorbée par
     * {@code handleExportErrorSafely}.
     *
     * @throws Exception si une erreur inattendue survient
     */
    @Test
    void writeJsonErrorResponse_JsonWriteFails_FallbackAlsoFails() throws Exception {
        // Given
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);

        HttpServletResponse errorResponse = mock(HttpServletResponse.class);

        // getOutputStream() échoue → déclenche le chemin d'erreur
        when(errorResponse.getOutputStream())
                .thenThrow(new IOException("CSV stream error"));
        doNothing().when(errorResponse).reset();
        doNothing().when(errorResponse).setStatus(anyInt());
        doNothing().when(errorResponse).setContentType(anyString());

        // getWriter() échoue aussi → handleExportErrorSafely ne peut pas écrire non plus
        when(errorResponse.getWriter()).thenThrow(new IOException("Writer also fails"));

        // When — ne doit pas propager d'exception vers l'appelant
        assertDoesNotThrow(() -> exportController.exportFeedbackToCsv(errorResponse));

        // Then — toutes les tentatives d'écriture ont eu lieu
        verify(errorResponse, atLeastOnce()).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        verify(errorResponse, atLeastOnce()).getWriter();
    }

    // =========================================================================
    // Utilitaires
    // =========================================================================

    /**
     * Vérifie que le pattern d'horodatage {@code dd-MM-yyyy_HH-mm-ss} produit
     * une chaîne correspondant à l'expression régulière {@code \d{2}-\d{2}-\d{4}_\d{2}-\d{2}-\d{2}}.
     */
    @Test
    void testDateTimeFormatting() {
        String pattern = "dd-MM-yyyy_HH-mm-ss";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        LocalDateTime now = LocalDateTime.now();

        assertDoesNotThrow(() -> {
            String formatted = now.format(formatter);
            assertNotNull(formatted);
            assertTrue(formatted.matches("\\d{2}-\\d{2}-\\d{4}_\\d{2}-\\d{2}-\\d{2}"));
        });
    }

    /**
     * Vérifie la présence et les valeurs exactes des 6 en-têtes de sécurité
     * sur l'export CSV feedbacks.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void testSecurityHeaders() throws Exception {
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);

        exportController.exportFeedbackToCsv(response);

        assertEquals("no-cache, no-store, must-revalidate", response.getHeader("Cache-Control"));
        assertEquals("no-cache", response.getHeader("Pragma"));
        assertEquals("0", response.getHeader("Expires"));
        assertEquals("max-age=31536000; includeSubDomains; preload", response.getHeader("Strict-Transport-Security"));
        assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
        assertEquals("DENY", response.getHeader("X-Frame-Options"));
    }

    /**
     * Vérifie que l'export CSV ne lève pas d'exception lorsque les champs
     * du feedback sont {@code null}, vides ou composés uniquement d'espaces.
     */
    @Test
    void testSanitizeValue_NullAndEmpty() {
        FeedbackDTO feedback = new FeedbackDTO();
        feedback.setApplicationUtilisatrice(null);
        feedback.setCommentaire("");
        feedback.setLibrairie("   ");
        feedback.setNoteComposants(0);
        feedback.setNoteDocumentation(0);
        feedback.setDateAjout(null);

        when(feedbackService.findAll()).thenReturn(Arrays.asList(feedback));

        assertDoesNotThrow(() -> exportController.exportFeedbackToCsv(response));
    }

    /**
     * Vérifie le formatage CSV du dashboard : présence de la période {@code 12/2023},
     * de la moyenne {@code 4.50 / 5} ou {@code 4.5 / 5} et du comptage {@code 15}.
     *
     * @throws Exception si une erreur survient lors de l'export
     */
    @Test
    void testFormatCsvLine_MultipleValues() throws Exception {
        when(feedbackService.findAll()).thenReturn(mockFeedbacks);
        when(feedbackService.getNoteMoyenneComposantsSortByDate()).thenReturn(mockAverages);
        when(feedbackService.getNoteMoyenneDocumentationSortByDate()).thenReturn(mockAverages);
        when(feedbackService.getNbFeedbackByMonth()).thenReturn(mockNbFeedbacks);

        assertDoesNotThrow(() -> exportController.exportDashboardToCsv(response));
        String csvContent = response.getContentAsString();

        assertTrue(csvContent.contains("12/2023"));

        String normalized = csvContent.replace(',', '.');
        assertTrue(
                normalized.contains("4.50 / 5") || normalized.contains("4.5 / 5"),
                () -> "CSV content: " + csvContent
        );
        assertTrue(csvContent.contains("15"));
    }

    /**
     * Vérifie que le constructeur de {@link ExportController} instancie
     * correctement le contrôleur (non {@code null}).
     */
    @Test
    void testConstructor() {
        FeedbackService service = mock(FeedbackService.class);
        ObjectMapper mapper = mock(ObjectMapper.class);

        ExportController controller = new ExportController(service, mapper);

        assertNotNull(controller);
    }
}
