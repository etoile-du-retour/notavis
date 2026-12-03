package fr.digital.notavis.unit.model;

import fr.digital.notavis.model.Feedback;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour l'entité {@link Feedback}.
 */
@DisplayName("Feedback (model)")
class FeedbackModelTest {

    // -------------------------------------------------------------------------
    // Constructeur no-args
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constructeur no-args")
    class ConstructeurNoArgs {

        @Test
        @DisplayName("doit créer une instance non null")
        void doitCreerInstanceNonNull() {
            assertThat(new Feedback()).isNotNull();
        }

        @Test
        @DisplayName("doit avoir un idFeedback null par défaut")
        void doitAvoirIdFeedbackNull() {
            assertThat(new Feedback().getIdFeedback()).isNull();
        }
    }

    // -------------------------------------------------------------------------
    // Constructeur @JsonCreator
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constructeur @JsonCreator")
    class ConstructeurJsonCreator {

        private Feedback feedback;
        private Date date;

        @BeforeEach
        void setUp() {
            date = new Date();
            feedback = new Feedback("MonApp", "Super commentaire", "JIRA-42", "LibA", 4, 5, date);
        }

        @Test
        @DisplayName("doit conserver applicationUtilisatrice")
        void doitConserverApplicationUtilisatrice() {
            assertThat(feedback.getApplicationUtilisatrice()).isEqualTo("MonApp");
        }

        @Test
        @DisplayName("doit conserver commentaire")
        void doitConserverCommentaire() {
            assertThat(feedback.getCommentaire()).isEqualTo("Super commentaire");
        }

        @Test
        @DisplayName("doit conserver idTicketJira")
        void doitConserverIdTicketJira() {
            assertThat(feedback.getIdTicketJira()).isEqualTo("JIRA-42");
        }

        @Test
        @DisplayName("doit conserver librairie")
        void doitConserverLibrairie() {
            assertThat(feedback.getLibrairie()).isEqualTo("LibA");
        }

        @Test
        @DisplayName("doit conserver noteDocumentation")
        void doitConserverNoteDocumentation() {
            assertThat(feedback.getNoteDocumentation()).isEqualTo(4);
        }

        @Test
        @DisplayName("doit conserver noteComposants")
        void doitConserverNoteComposants() {
            assertThat(feedback.getNoteComposants()).isEqualTo(5);
        }

        @Test
        @DisplayName("doit conserver dateAjout")
        void doitConserverDateAjout() {
            assertThat(feedback.getDateAjout()).isEqualTo(date);
        }
    }

    // -------------------------------------------------------------------------
    // Setters et getters
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Setters et getters")
    class SettersGetters {

        private Feedback feedback;

        @BeforeEach
        void setUp() {
            feedback = new Feedback();
        }

        @Test
        @DisplayName("setIdFeedback / getIdFeedback")
        void setGetIdFeedback() {
            feedback.setIdFeedback(99);
            assertThat(feedback.getIdFeedback()).isEqualTo(99);
        }

        @Test
        @DisplayName("setApplicationUtilisatrice / getApplicationUtilisatrice")
        void setGetApplicationUtilisatrice() {
            feedback.setApplicationUtilisatrice("AppTest");
            assertThat(feedback.getApplicationUtilisatrice()).isEqualTo("AppTest");
        }

        @Test
        @DisplayName("setCommentaire / getCommentaire")
        void setGetCommentaire() {
            feedback.setCommentaire("Un commentaire");
            assertThat(feedback.getCommentaire()).isEqualTo("Un commentaire");
        }

        @Test
        @DisplayName("setIdTicketJira / getIdTicketJira")
        void setGetIdTicketJira() {
            feedback.setIdTicketJira("JIRA-100");
            assertThat(feedback.getIdTicketJira()).isEqualTo("JIRA-100");
        }

        @Test
        @DisplayName("setLibrairie / getLibrairie")
        void setGetLibrairie() {
            feedback.setLibrairie("librairie-ui");
            assertThat(feedback.getLibrairie()).isEqualTo("librairie-ui");
        }

        @Test
        @DisplayName("setNoteDocumentation / getNoteDocumentation")
        void setGetNoteDocumentation() {
            feedback.setNoteDocumentation(3);
            assertThat(feedback.getNoteDocumentation()).isEqualTo(3);
        }

        @Test
        @DisplayName("setNoteComposants / getNoteComposants")
        void setGetNoteComposants() {
            feedback.setNoteComposants(2);
            assertThat(feedback.getNoteComposants()).isEqualTo(2);
        }

        @Test
        @DisplayName("setDateAjout / getDateAjout")
        void setGetDateAjout() {
            Date date = new Date();
            feedback.setDateAjout(date);
            assertThat(feedback.getDateAjout()).isEqualTo(date);
        }

        @Test
        @DisplayName("setter accepte null pour les champs String")
        void setterAccepteNullPourChainesDeCaracteres() {
            feedback.setApplicationUtilisatrice(null);
            feedback.setCommentaire(null);
            feedback.setIdTicketJira(null);
            feedback.setLibrairie(null);

            assertThat(feedback.getApplicationUtilisatrice()).isNull();
            assertThat(feedback.getCommentaire()).isNull();
            assertThat(feedback.getIdTicketJira()).isNull();
            assertThat(feedback.getLibrairie()).isNull();
        }
    }
}
