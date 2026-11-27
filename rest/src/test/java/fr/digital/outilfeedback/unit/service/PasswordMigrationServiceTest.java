package fr.digital.outilfeedback.unit.service;

import fr.digital.outilfeedback.dao.UtilisateurDao;
import fr.digital.outilfeedback.model.Utilisateur;
import fr.digital.outilfeedback.service.PasswordMigrationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires pour {@link PasswordMigrationService}.
 *
 * <p>Le DAO et l'encodeur sont simulés avec Mockito ; les utilisateurs sont de vrais objets
 * {@link Utilisateur}. Les messages journalisés (java.util.logging) sont capturés par un
 * {@link Handler} attaché au logger du service.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PasswordMigrationService")
class PasswordMigrationServiceTest {

    private static final String HASH = "$2a$10$hashBCryptDeTest";

    @Mock
    private UtilisateurDao utilisateurDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    private PasswordMigrationService service;

    private final Logger serviceLogger = Logger.getLogger(PasswordMigrationService.class.getName());
    private final List<LogRecord> logs = new ArrayList<>();
    private final Handler logCapture = new Handler() {
        @Override
        public void publish(LogRecord logRecord) {
            logs.add(logRecord);
        }

        @Override
        public void flush() {
            // rien à vider
        }

        @Override
        public void close() {
            // rien à fermer
        }
    };

    @BeforeEach
    void setUp() {
        service = new PasswordMigrationService(utilisateurDao, passwordEncoder);
        serviceLogger.addHandler(logCapture);
    }

    @AfterEach
    void tearDown() {
        serviceLogger.removeHandler(logCapture);
    }

    // -------------------------------------------------------------------------
    // run()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("run() — migration au démarrage")
    class Run {

        @Test
        @DisplayName("ne doit rien encoder ni sauvegarder si aucun utilisateur n'est à migrer")
        void aucunUtilisateurAMigrer() throws Exception {
            when(utilisateurDao.findAllPendingCodeUpdates()).thenReturn(new ArrayList<>());

            service.run();

            verifyNoInteractions(passwordEncoder);
            verify(utilisateurDao, never()).save(any());
            assertThat(messages()).contains("Migration terminée. Aucun mot de passe en clair à migrer.");
        }

        @Test
        @DisplayName("doit encoder et sauvegarder un code en clair")
        void doitEncoderUnCodeEnClair() throws Exception {
            Utilisateur alice = utilisateur(1, "secret");
            when(utilisateurDao.findAllPendingCodeUpdates()).thenReturn(listeModifiable(alice));
            when(passwordEncoder.encode("secret")).thenReturn(HASH);

            service.run();

            assertThat(alice.getCode()).isEqualTo(HASH);
            verify(utilisateurDao).save(alice);
            assertThat(messages()).contains("Migration effectuée avec succès.");
        }

        @ParameterizedTest(name = "préfixe {0}")
        @ValueSource(strings = {"$2a$10$dejaHache", "$2b$12$dejaHache", "$2y$10$dejaHache"})
        @DisplayName("ne doit pas ré-encoder un code déjà haché en BCrypt")
        void neDoitPasReencoderUnHashBcrypt(String hash) throws Exception {
            Utilisateur bob = utilisateur(2, hash);
            when(utilisateurDao.findAllPendingCodeUpdates()).thenReturn(listeModifiable(bob));

            service.run();

            assertThat(bob.getCode()).isEqualTo(hash);
            verifyNoInteractions(passwordEncoder);
            verify(utilisateurDao, never()).save(any());
        }

        @Test
        @DisplayName("doit ignorer un code null")
        void doitIgnorerUnCodeNull() throws Exception {
            Utilisateur sansCode = utilisateur(3, null);
            when(utilisateurDao.findAllPendingCodeUpdates()).thenReturn(listeModifiable(sansCode));

            service.run();

            assertThat(sansCode.getCode()).isNull();
            verifyNoInteractions(passwordEncoder);
            verify(utilisateurDao, never()).save(any());
        }

        @Test
        @DisplayName("doit ignorer un code vide")
        void doitIgnorerUnCodeVide() throws Exception {
            Utilisateur codeVide = utilisateur(4, "");
            when(utilisateurDao.findAllPendingCodeUpdates()).thenReturn(listeModifiable(codeVide));

            service.run();

            assertThat(codeVide.getCode()).isEmpty();
            verifyNoInteractions(passwordEncoder);
            verify(utilisateurDao, never()).save(any());
        }

        @Test
        @DisplayName("ne doit migrer que les codes en clair d'une liste mixte")
        void doitMigrerUniquementLesCodesEnClair() throws Exception {
            Utilisateur enClair1 = utilisateur(5, "motdepasse1");
            Utilisateur dejaHache = utilisateur(6, "$2a$10$dejaHache");
            Utilisateur sansCode = utilisateur(7, null);
            Utilisateur enClair2 = utilisateur(8, "motdepasse2");
            when(utilisateurDao.findAllPendingCodeUpdates())
                    .thenReturn(listeModifiable(enClair1, dejaHache, sansCode, enClair2));
            when(passwordEncoder.encode("motdepasse1")).thenReturn("$2a$10$hash1");
            when(passwordEncoder.encode("motdepasse2")).thenReturn("$2a$10$hash2");

            service.run();

            assertThat(enClair1.getCode()).isEqualTo("$2a$10$hash1");
            assertThat(enClair2.getCode()).isEqualTo("$2a$10$hash2");
            assertThat(dejaHache.getCode()).isEqualTo("$2a$10$dejaHache");
            verify(utilisateurDao).save(enClair1);
            verify(utilisateurDao).save(enClair2);
            verify(utilisateurDao, never()).save(dejaHache);
            verify(utilisateurDao, never()).save(sansCode);
        }

        @Test
        @DisplayName("doit journaliser le démarrage de la migration")
        void doitJournaliserLeDemarrage() throws Exception {
            when(utilisateurDao.findAllPendingCodeUpdates()).thenReturn(new ArrayList<>());

            service.run();

            assertThat(messages()).first().isEqualTo("Démarrage de la migration des mots de passe...");
        }
    }

    // -------------------------------------------------------------------------
    // migrateUser()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("migrateUser(Utilisateur)")
    class MigrateUser {

        @Test
        @DisplayName("doit encoder et sauvegarder le code de l'utilisateur")
        void doitEncoderEtSauvegarder() {
            Utilisateur alice = utilisateur(10, "secret");
            when(passwordEncoder.encode("secret")).thenReturn(HASH);

            service.migrateUser(alice);

            assertThat(alice.getCode()).isEqualTo(HASH);
            verify(utilisateurDao).save(alice);
        }

        @Test
        @DisplayName("ne doit rien faire si le code est null")
        void codeNull() {
            Utilisateur sansCode = utilisateur(11, null);

            service.migrateUser(sansCode);

            verifyNoInteractions(passwordEncoder, utilisateurDao);
        }

        @Test
        @DisplayName("ne doit rien faire si le code est vide")
        void codeVide() {
            Utilisateur codeVide = utilisateur(12, "");

            service.migrateUser(codeVide);

            verifyNoInteractions(passwordEncoder, utilisateurDao);
        }

        @Test
        @DisplayName("ne doit pas propager une erreur de sauvegarde et doit la journaliser avec l'id")
        void erreurDeSauvegarde() {
            Utilisateur alice = utilisateur(42, "secret");
            when(passwordEncoder.encode("secret")).thenReturn(HASH);
            doThrow(new IllegalStateException("base indisponible")).when(utilisateurDao).save(alice);

            assertThatCode(() -> service.migrateUser(alice)).doesNotThrowAnyException();

            assertThat(logs)
                    .anySatisfy(logRecord -> {
                        assertThat(logRecord.getLevel()).isEqualTo(Level.SEVERE);
                        assertThat(logRecord.getMessage())
                                .isEqualTo("Erreur lors de la migration de l'utilisateur: 42");
                    });
        }

        @Test
        @DisplayName("ne doit pas propager une erreur d'encodage")
        void erreurDEncodage() {
            Utilisateur alice = utilisateur(43, "secret");
            when(passwordEncoder.encode("secret")).thenThrow(new IllegalArgumentException("encodage impossible"));

            assertThatCode(() -> service.migrateUser(alice)).doesNotThrowAnyException();

            verify(utilisateurDao, never()).save(any());
            assertThat(messages()).contains("Erreur lors de la migration de l'utilisateur: 43");
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Utilisateur utilisateur(int id, String code) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(id);
        utilisateur.setUsername("user" + id);
        utilisateur.setCode(code);
        return utilisateur;
    }

    /**
     * Liste modifiable : {@code run()} vide la liste reçue du DAO après la migration.
     */
    private static List<Utilisateur> listeModifiable(Utilisateur... utilisateurs) {
        return new ArrayList<>(List.of(utilisateurs));
    }

    private List<String> messages() {
        return logs.stream().map(LogRecord::getMessage).toList();
    }
}
