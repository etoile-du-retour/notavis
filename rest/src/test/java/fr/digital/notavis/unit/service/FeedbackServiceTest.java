package fr.digital.notavis.unit.service;

import fr.digital.notavis.dto.FeedbackCreationDTO;
import fr.digital.notavis.service.FeedbackService;
import fr.digital.notavis.dao.FeedbackDao;
import fr.digital.notavis.model.Feedback;
import fr.digital.notavis.dto.FeedbackDTO;
import fr.digital.notavis.dto.AverageDTO;
import fr.digital.notavis.dto.NbFeedbackDTO;
import fr.digital.notavis.exception.FeedbackNotFoundException;
import fr.digital.notavis.exception.FeedbackRetrievalException;
import fr.digital.notavis.exception.FeedbackCreationException;
import fr.digital.notavis.logger.LoggerWrapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.contains;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import java.util.logging.Level;

import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
 * Classe de tests unitaires pour la classe {@link FeedbackService}.
 * <p>
 * Cette classe teste toutes les méthodes du service de gestion des feedbacks, incluant :
 * - {@code findFeedbackById} : recherche par identifiant, gestion des cas non trouvé
 *   et propagation des exceptions DAO
 * - {@code findAll} : récupération de tous les feedbacks, liste vide et gestion des
 *   éléments {@code null} dans la liste retournée par le DAO
 * - {@code saveFeedback} : sauvegarde avec mapping complet du DTO vers l'entité,
 *   valeurs {@code null} et propagation des exceptions DAO
 * - {@code getNoteMoyenneDocumentationSortByDate} et {@code getNoteMoyenneComposantsSortByDate} :
 *   récupération des moyennes triées par date, liste vide
 * - {@code getNbFeedbackByMonth} : récupération du nombre de feedbacks par mois
 * - {@code convertToAverageDTO} et {@code convertToNbFeedbackDTO} : conversion des
 *   résultats bruts ({@code Object[]}) en DTOs, gestion des données invalides
 *   ({@link ClassCastException}) et des éléments {@code null} ({@link NullPointerException})
 * </p>
 * <p>
 * Le {@link FeedbackDao} et le {@link LoggerWrapper} sont mockés via Mockito.
 * Un {@link org.mockito.ArgumentCaptor} est utilisé pour inspecter l'entité
 * {@link Feedback} passée au DAO lors des sauvegardes.
 * </p>
 * <p>
 * Chaque méthode de test suit le patron AAA (Arrange / Act / Assert).
 * </p>
 *
 * @see FeedbackService
 * @see FeedbackDao
 * @see LoggerWrapper
 *
 * @author Votre Nom
 * @since 1.0
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    /**
     * Mock de {@link FeedbackDao} utilisé pour simuler les interactions
     * avec la base de données sans dépendance réelle.
     */
    @Mock
    private FeedbackDao feedbackDao;

    /**
     * Mock de {@link LoggerWrapper} utilisé pour vérifier que les erreurs
     * de conversion et les exceptions sont correctement journalisées.
     */
    @Mock
    private LoggerWrapper loggerWrapper;

    /**
     * Instance de {@link FeedbackService} sous test, avec {@link #feedbackDao}
     * et {@link #loggerWrapper} injectés automatiquement par Mockito.
     */
    @InjectMocks
    private FeedbackService feedbackService;

    /**
     * Captor Mockito permettant de capturer l'entité {@link Feedback} passée
     * à {@link FeedbackDao#save(Object)} lors des tests de sauvegarde,
     * afin d'inspecter le mapping DTO → entité.
     */
    @Captor
    private ArgumentCaptor<Feedback> feedbackCaptor;

    /**
     * Teste que {@code findFeedbackById(int)} retourne le {@link Feedback} correspondant
     * lorsque l'identifiant existe en base.
     * <p>
     * Vérifie que l'identifiant du feedback retourné correspond à celui demandé
     * et que le DAO est interrogé exactement une fois.
     * </p>
     */
    @Test
    void findFeedbackById_ExistingId_ReturnsFeedback() {
        // Arrange
        int idFeedback = 1;
        Feedback feedback = new Feedback();
        feedback.setIdFeedback(idFeedback);
        Optional<Feedback> optionalFeedback = Optional.of(feedback);

        when(feedbackDao.findById(idFeedback)).thenReturn(optionalFeedback);

        // Act
        Feedback result = feedbackService.findFeedbackById(idFeedback);

        // Assert
        assertEquals(idFeedback, result.getIdFeedback());
        verify(feedbackDao, times(1)).findById(idFeedback);
    }

    /**
     * Teste que {@code findFeedbackById(int)} lève une {@link FeedbackNotFoundException}
     * lorsque l'identifiant n'existe pas en base ({@link java.util.Optional#empty()}).
     */
    @Test
    void findFeedbackById_NonExistingId_ThrowsFeedbackNotFoundException() {
        // Arrange
        int idFeedback = 1;
        when(feedbackDao.findById(idFeedback)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(FeedbackNotFoundException.class, () -> feedbackService.findFeedbackById(idFeedback));
        verify(feedbackDao, times(1)).findById(idFeedback);
    }

    /**
     * Teste que {@code findFeedbackById(int)} encapsule toute exception levée par le DAO
     * dans une {@link FeedbackRetrievalException}.
     */
    @Test
    void findFeedbackById_ExceptionThrownByDao_ThrowsFeedbackRetrievalException() {
        // Arrange
        int idFeedback = 1;
        when(feedbackDao.findById(idFeedback)).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(FeedbackRetrievalException.class, () -> feedbackService.findFeedbackById(idFeedback));
        verify(feedbackDao, times(1)).findById(idFeedback);
    }

    /**
     * Teste que {@code findAll()} retourne une liste de {@link FeedbackDTO} correctement
     * mappée à partir des entités {@link Feedback} retournées par le DAO.
     * <p>
     * Vérifie la taille de la liste et les valeurs des champs {@code applicationUtilisatrice}
     * et {@code commentaire} pour chaque élément.
     * </p>
     */
    @Test
    void findAll_ReturnsListOfFeedbackDTOs() {
        // Arrange
        Feedback feedback1 = new Feedback();
        feedback1.setApplicationUtilisatrice("App1");
        feedback1.setCommentaire("Comment 1");
        Feedback feedback2 = new Feedback();
        feedback2.setApplicationUtilisatrice("App2");
        feedback2.setCommentaire("Comment 2");

        List<Feedback> feedbacks = Arrays.asList(feedback1, feedback2);
        when(feedbackDao.findAll()).thenReturn(feedbacks);

        // Act
        List<FeedbackDTO> result = feedbackService.findAll();

        // Assert
        assertEquals(2, result.size());
        assertEquals("App1", result.getFirst().getApplicationUtilisatrice());
        assertEquals("Comment 1", result.getFirst().getCommentaire());
        assertEquals("App2", result.get(1).getApplicationUtilisatrice());
        assertEquals("Comment 2", result.get(1).getCommentaire());
        verify(feedbackDao, times(1)).findAll();
    }

    /**
     * Teste que {@code findAll()} retourne une liste vide lorsque le DAO
     * ne retourne aucun feedback.
     */
    @Test
    void findAll_EmptyList_ReturnsEmptyList() {
        // Arrange
        when(feedbackDao.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<FeedbackDTO> result = feedbackService.findAll();

        // Assert
        assertTrue(result.isEmpty());
        verify(feedbackDao, times(1)).findAll();
    }

    /**
     * Teste que {@code findAll()} filtre les éléments {@code null} présents dans la liste
     * retournée par le DAO (via {@code safeMap}) et journalise l'exception associée.
     * <p>
     * Vérifie que :
     * <ul>
     *   <li>Seuls les éléments non {@code null} sont présents dans le résultat.</li>
     *   <li>Une {@link NullPointerException} est journalisée au niveau {@link Level#SEVERE}
     *       via {@link LoggerWrapper#logException}.</li>
     * </ul>
     * </p>
     */
    @Test
    void findAll_HandlesNullInListGracefully() {
        // Arrange
        Feedback feedback1 = new Feedback();
        feedback1.setApplicationUtilisatrice("App1");
        List<Feedback> feedbacks = Arrays.asList(feedback1, null); // Simule un problème potentiel
        when(feedbackDao.findAll()).thenReturn(feedbacks);

        // Act
        List<FeedbackDTO> result = feedbackService.findAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals("App1", result.getFirst().getApplicationUtilisatrice());
        verify(feedbackDao, times(1)).findAll();
        verify(loggerWrapper, times(1)).logException(eq(Level.SEVERE), eq("Exception: "), any(NullPointerException.class));
    }

    /**
     * Teste que {@code saveFeedback(FeedbackCreationDTO)} mappe correctement tous les champs
     * du {@link FeedbackCreationDTO} vers l'entité {@link Feedback} passée au DAO.
     * <p>
     * Vérifie via {@link #feedbackCaptor} que les champs {@code applicationUtilisatrice},
     * {@code commentaire}, {@code idTicketJira}, {@code librairie}, {@code noteDocumentation},
     * {@code noteComposants} et {@code dateAjout} sont correctement renseignés.
     * </p>
     */
    @Test
    void saveFeedback_ValidCreateFeedbackDTO_SavesFeedback() {
        // Arrange
        FeedbackCreationDTO feedbackCreationDTO = new FeedbackCreationDTO();
        feedbackCreationDTO.setApplicationUtilisatrice("TestApp");
        feedbackCreationDTO.setCommentaire("Great!");
        feedbackCreationDTO.setIdTicketJira("JIRA-123");
        feedbackCreationDTO.setLibrairie("TestLib");
        feedbackCreationDTO.setNoteDocumentation(5);
        feedbackCreationDTO.setNoteComposants(4);

        // Act
        feedbackService.saveFeedback(feedbackCreationDTO);

        // Assert - capture de l'entité passée au DAO pour vérifier le mapping
        verify(feedbackDao, times(1)).save(feedbackCaptor.capture());
        Feedback capturedFeedback = feedbackCaptor.getValue();

        assertEquals("TestApp", capturedFeedback.getApplicationUtilisatrice());
        assertEquals("Great!", capturedFeedback.getCommentaire());
        assertEquals("JIRA-123", capturedFeedback.getIdTicketJira());
        assertEquals("TestLib", capturedFeedback.getLibrairie());
        assertEquals(5, capturedFeedback.getNoteDocumentation());
        assertEquals(4, capturedFeedback.getNoteComposants());
        assertNotNull(capturedFeedback.getDateAjout());
    }

    /**
     * Teste que {@code saveFeedback(FeedbackCreationDTO)} gère correctement les champs
     * {@code null} du DTO : les champs non renseignés sont sauvegardés à {@code null}
     * dans l'entité, à l'exception de {@code dateAjout} qui est toujours initialisée.
     */
    @Test
    void saveFeedback_WithNullValues_SavesFeedbackWithNullFields() {
        // Arrange
        FeedbackCreationDTO feedbackCreationDTO = new FeedbackCreationDTO();
        feedbackCreationDTO.setApplicationUtilisatrice("TestApp");
        feedbackCreationDTO.setLibrairie("TestLib");
        // Les autres champs restent null

        // Act
        feedbackService.saveFeedback(feedbackCreationDTO);

        // Assert
        verify(feedbackDao, times(1)).save(feedbackCaptor.capture());
        Feedback capturedFeedback = feedbackCaptor.getValue();

        assertEquals("TestLib", capturedFeedback.getLibrairie());
        assertEquals("TestApp", capturedFeedback.getApplicationUtilisatrice());
        assertNull(capturedFeedback.getCommentaire());
        assertNull(capturedFeedback.getIdTicketJira());
        assertNotNull(capturedFeedback.getDateAjout());
    }

    /**
     * Teste que {@code saveFeedback(FeedbackCreationDTO)} encapsule toute exception
     * levée par le DAO dans une {@link FeedbackCreationException}.
     * <p>
     * Vérifie également que {@link FeedbackDao#save} a bien été appelé avant
     * que l'exception ne soit levée.
     * </p>
     */
    @Test
    void saveFeedback_DaoThrowsException_ThrowsFeedbackCreationException() {
        // Arrange
        FeedbackCreationDTO feedbackCreationDTO = new FeedbackCreationDTO();
        feedbackCreationDTO.setApplicationUtilisatrice("TestApp");
        doThrow(new RuntimeException("Database error")).when(feedbackDao).save(any(Feedback.class));

        // Act & Assert
        assertThrows(FeedbackCreationException.class, () -> feedbackService.saveFeedback(feedbackCreationDTO));
        verify(feedbackDao, times(1)).save(any(Feedback.class));
    }

    /**
     * Teste que {@code getNoteMoyenneDocumentationSortByDate()} retourne une liste de
     * {@link AverageDTO} correctement construite à partir des résultats bruts du DAO.
     */
    @Test
    void getNoteMoyenneDocumentationSortByDate_ReturnsListOfAverageDTOs() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{1, 2023, 2.5, "Lib1"},
                new Object[]{2, 2024, 3.0, "Lib2"}
        );
        when(feedbackDao.noteMoyenneDocumentationSortByDate()).thenReturn(rawResults);

        List<AverageDTO> averageDTOs = Arrays.asList(
                new AverageDTO(1, 2023, 2.5, "Lib1"),
                new AverageDTO(2, 2024, 3.0, "Lib2")
        );

        // Act
        List<AverageDTO> result = feedbackService.getNoteMoyenneDocumentationSortByDate();

        // Assert
        assertEquals(averageDTOs, result);
        verify(feedbackDao, times(1)).noteMoyenneDocumentationSortByDate();
    }

    /**
     * Teste que {@code getNoteMoyenneDocumentationSortByDate()} retourne une liste vide
     * lorsque le DAO ne retourne aucun résultat.
     */
    @Test
    void getNoteMoyenneDocumentationSortByDate_EmptyResults_ReturnsEmptyList() {
        // Arrange
        when(feedbackDao.noteMoyenneDocumentationSortByDate()).thenReturn(Collections.emptyList());

        // Act
        List<AverageDTO> result = feedbackService.getNoteMoyenneDocumentationSortByDate();

        // Assert
        assertTrue(result.isEmpty());
        verify(feedbackDao, times(1)).noteMoyenneDocumentationSortByDate();
    }

    /**
     * Teste que {@code getNoteMoyenneComposantsSortByDate()} retourne une liste de
     * {@link AverageDTO} correctement construite à partir des résultats bruts du DAO.
     */
    @Test
    void getNoteMoyenneComposantsSortByDate_ReturnsListOfAverageDTOs() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{1, 2023, 2.5, "Lib1"},
                new Object[]{2, 2024, 3.0, "Lib2"}
        );
        when(feedbackDao.noteMoyenneComposantsSortByDate()).thenReturn(rawResults);

        List<AverageDTO> averageDTOs = Arrays.asList(
                new AverageDTO(1, 2023, 2.5, "Lib1"),
                new AverageDTO(2, 2024, 3.0, "Lib2")
        );

        // Act
        List<AverageDTO> result = feedbackService.getNoteMoyenneComposantsSortByDate();

        // Assert
        assertEquals(averageDTOs, result);
        verify(feedbackDao, times(1)).noteMoyenneComposantsSortByDate();
    }

    /**
     * Teste que {@code getNoteMoyenneComposantsSortByDate()} retourne une liste vide
     * lorsque le DAO ne retourne aucun résultat.
     */
    @Test
    void getNoteMoyenneComposantsSortByDate_EmptyResults_ReturnsEmptyList() {
        // Arrange
        when(feedbackDao.noteMoyenneComposantsSortByDate()).thenReturn(Collections.emptyList());

        // Act
        List<AverageDTO> result = feedbackService.getNoteMoyenneComposantsSortByDate();

        // Assert
        assertTrue(result.isEmpty());
        verify(feedbackDao, times(1)).noteMoyenneComposantsSortByDate();
    }

    /**
     * Teste que {@code getNbFeedbackByMonth()} retourne une liste de
     * {@link NbFeedbackDTO} correctement construite à partir des résultats bruts du DAO.
     */
    @Test
    void getNbFeedbackByMonth_ReturnsListOfNbFeedbackDTOs() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{1, 2023, 5, "Lib1"},
                new Object[]{2, 2024, 10, "Lib2"}
        );
        when(feedbackDao.nbFeedbackByMonth()).thenReturn(rawResults);

        List<NbFeedbackDTO> nbFeedbackDTOs = Arrays.asList(
                new NbFeedbackDTO(1, 2023, 5, "Lib1"),
                new NbFeedbackDTO(2, 2024, 10, "Lib2")
        );

        // Act
        List<NbFeedbackDTO> result = feedbackService.getNbFeedbackByMonth();

        // Assert
        assertEquals(nbFeedbackDTOs, result);
        verify(feedbackDao, times(1)).nbFeedbackByMonth();
    }

    /**
     * Teste que {@code getNbFeedbackByMonth()} retourne une liste vide
     * lorsque le DAO ne retourne aucun résultat.
     */
    @Test
    void getNbFeedbackByMonth_EmptyResults_ReturnsEmptyList() {
        // Arrange
        when(feedbackDao.nbFeedbackByMonth()).thenReturn(Collections.emptyList());

        // Act
        List<NbFeedbackDTO> result = feedbackService.getNbFeedbackByMonth();

        // Assert
        assertTrue(result.isEmpty());
        verify(feedbackDao, times(1)).nbFeedbackByMonth();
    }

    /**
     * Teste que {@code convertToAverageDTO(List)} convertit correctement une liste
     * de tableaux {@code Object[]} valides en une liste de {@link AverageDTO}.
     * <p>
     * Vérifie les champs {@code mois}, {@code annee}, {@code moyenne} et
     * {@code librairie} pour chaque élément converti.
     * </p>
     */
    @Test
    void convertToAverageDTO_ValidRawResults_ReturnsListOfAverageDTOs() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{1, 2023, 2.5, "Lib1"},
                new Object[]{2, 2024, 3.0, "Lib2"}
        );

        // Act
        List<AverageDTO> result = feedbackService.convertToAverageDTO(rawResults);

        // Assert
        assertEquals(2, result.size());
        assertEquals(1, result.getFirst().getMois());
        assertEquals(2023, result.getFirst().getAnnee());
        assertEquals(2.5, result.getFirst().getMoyenne());
        assertEquals("Lib1", result.getFirst().getLibrairie());
        assertEquals(2, result.get(1).getMois());
        assertEquals(2024, result.get(1).getAnnee());
        assertEquals(3.0, result.get(1).getMoyenne());
        assertEquals("Lib2", result.get(1).getLibrairie());
    }

    /**
     * Teste que {@code convertToAverageDTO(List)} retourne une liste vide
     * lorsque la liste d'entrée est {@code null}.
     */
    @Test
    void convertToAverageDTO_NullRawResults_ReturnsEmptyList() {
        // Arrange
        List<Object[]> rawResults = null;

        // Act
        List<AverageDTO> result = feedbackService.convertToAverageDTO(rawResults);

        // Assert
        assertTrue(result.isEmpty());
    }

    /**
     * Teste que {@code convertToAverageDTO(List)} retourne une liste vide
     * lorsque la liste d'entrée est vide.
     */
    @Test
    void convertToAverageDTO_EmptyList_ReturnsEmptyList() {
        // Arrange
        List<Object[]> rawResults = Collections.emptyList();

        // Act
        List<AverageDTO> result = feedbackService.convertToAverageDTO(rawResults);

        // Assert
        assertTrue(result.isEmpty());
    }

    /**
     * Teste que {@code convertToAverageDTO(List)} ignore les entrées dont le type
     * est incorrect (ex. : {@link String} au lieu d'{@link Integer} pour le mois)
     * et journalise une {@link ClassCastException} au niveau {@link Level#SEVERE}.
     * <p>
     * Seule l'entrée valide doit être présente dans le résultat.
     * </p>
     */
    @Test
    void convertToAverageDTO_InvalidData_LogsErrorAndSkipsEntry() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{"invalid", 2023, 2.5, "Lib1"}, // String au lieu d'Integer pour mois
                new Object[]{1, 2024, 3.0, "Lib2"}           // Entrée valide
        );

        // Act
        List<AverageDTO> result = feedbackService.convertToAverageDTO(rawResults);

        // Assert
        assertEquals(1, result.size());
        verify(loggerWrapper, times(1)).logException(eq(Level.SEVERE), contains("Erreur lors de la conversion"), any(ClassCastException.class));
    }

    /**
     * Teste que {@code convertToAverageDTO(List)} ignore les entrées contenant
     * un élément {@code null} pour la moyenne (provoquant une {@link NullPointerException}
     * lors de l'unboxing) et journalise l'erreur au niveau {@link Level#SEVERE}.
     * <p>
     * Seule l'entrée valide doit être présente dans le résultat.
     * </p>
     */
    @Test
    void convertToAverageDTO_NullElements_LogsErrorAndSkipsEntry() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{1, 2023, null, "Lib1"}, // null pour moyenne -> NullPointerException
                new Object[]{1, 2024, 3.0, "Lib2"}   // Entrée valide
        );

        // Act
        List<AverageDTO> result = feedbackService.convertToAverageDTO(rawResults);

        // Assert
        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().getMois());
        assertEquals(2024, result.getFirst().getAnnee());
        assertEquals(3.0, result.getFirst().getMoyenne());
        assertEquals("Lib2", result.getFirst().getLibrairie());
        verify(loggerWrapper, times(1)).logException(eq(Level.SEVERE), contains("Erreur lors de la conversion"), any(NullPointerException.class));
    }

    /**
     * Teste que {@code convertToNbFeedbackDTO(List)} convertit correctement une liste
     * de tableaux {@code Object[]} valides en une liste de {@link NbFeedbackDTO}.
     * <p>
     * Vérifie les champs {@code mois}, {@code annee}, {@code countFeedback} et
     * {@code librairie} pour chaque élément converti.
     * </p>
     */
    @Test
    void convertToNbFeedbackDTO_ValidRawResults_ReturnsListOfNbFeedbackDTOs() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{1, 2023, 5, "Lib1"},
                new Object[]{2, 2024, 10, "Lib2"}
        );

        // Act
        List<NbFeedbackDTO> result = feedbackService.convertToNbFeedbackDTO(rawResults);

        // Assert
        assertEquals(2, result.size());
        assertEquals(1, result.getFirst().getMois());
        assertEquals(2023, result.getFirst().getAnnee());
        assertEquals(5, result.getFirst().getCountFeedback());
        assertEquals("Lib1", result.getFirst().getLibrairie());
        assertEquals(2, result.get(1).getMois());
        assertEquals(2024, result.get(1).getAnnee());
        assertEquals(10, result.get(1).getCountFeedback());
        assertEquals("Lib2", result.get(1).getLibrairie());
    }

    /**
     * Teste que {@code convertToNbFeedbackDTO(List)} retourne une liste vide
     * lorsque la liste d'entrée est {@code null}.
     */
    @Test
    void convertToNbFeedbackDTO_NullRawResults_ReturnsEmptyList() {
        // Arrange
        List<Object[]> rawResults = null;

        // Act
        List<NbFeedbackDTO> result = feedbackService.convertToNbFeedbackDTO(rawResults);

        // Assert
        assertTrue(result.isEmpty());
    }

    /**
     * Teste que {@code convertToNbFeedbackDTO(List)} retourne une liste vide
     * lorsque la liste d'entrée est vide.
     */
    @Test
    void convertToNbFeedbackDTO_EmptyList_ReturnsEmptyList() {
        // Arrange
        List<Object[]> rawResults = Collections.emptyList();

        // Act
        List<NbFeedbackDTO> result = feedbackService.convertToNbFeedbackDTO(rawResults);

        // Assert
        assertTrue(result.isEmpty());
    }

    /**
     * Teste que {@code convertToNbFeedbackDTO(List)} ignore les entrées dont le type
     * est incorrect (ex. : {@link String} au lieu d'{@link Integer} pour le mois)
     * et journalise une {@link ClassCastException} au niveau {@link Level#SEVERE}.
     * <p>
     * Seule l'entrée valide doit être présente dans le résultat.
     * </p>
     */
    @Test
    void convertToNbFeedbackDTO_InvalidData_LogsErrorAndSkipsEntry() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{"invalid", 2023, 5, "Lib1"}, // String au lieu d'Integer pour mois
                new Object[]{1, 2024, 10, "Lib2"}          // Entrée valide
        );

        // Act
        List<NbFeedbackDTO> result = feedbackService.convertToNbFeedbackDTO(rawResults);

        // Assert
        assertEquals(1, result.size());
        verify(loggerWrapper, times(1)).logException(eq(Level.SEVERE), contains("Erreur lors de la conversion"), any(ClassCastException.class));
    }

    /**
     * Teste que {@code convertToNbFeedbackDTO(List)} ignore les entrées contenant
     * un élément {@code null} pour le compteur (provoquant une {@link NullPointerException}
     * lors de l'unboxing) et journalise l'erreur au niveau {@link Level#SEVERE}.
     * <p>
     * Seule l'entrée valide doit être présente dans le résultat.
     * </p>
     */
    @Test
    void convertToNbFeedbackDTO_NullElements_LogsErrorAndSkipsEntry() {
        // Arrange
        List<Object[]> rawResults = Arrays.asList(
                new Object[]{1, 2023, null, "Lib1"}, // null pour countFeedback -> NullPointerException
                new Object[]{1, 2024, 10, "Lib2"}    // Entrée valide
        );

        // Act
        List<NbFeedbackDTO> result = feedbackService.convertToNbFeedbackDTO(rawResults);

        // Assert
        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().getMois());
        assertEquals(2024, result.getFirst().getAnnee());
        assertEquals(10, result.getFirst().getCountFeedback());
        assertEquals("Lib2", result.getFirst().getLibrairie());
        verify(loggerWrapper, times(1)).logException(eq(Level.SEVERE), contains("Erreur lors de la conversion"), any(NullPointerException.class));
    }
}
