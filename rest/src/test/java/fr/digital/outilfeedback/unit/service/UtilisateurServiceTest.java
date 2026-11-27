package fr.bpce.digital.outilfeedback.unit.service;

import fr.bpce.digital.outilfeedback.dao.UtilisateurDao;
import fr.bpce.digital.outilfeedback.dto.UtilisateurCreationDTO;
import fr.bpce.digital.outilfeedback.dto.UtilisateurDTO;
import fr.bpce.digital.outilfeedback.exception.UtilisateurCreationException;
import fr.bpce.digital.outilfeedback.model.Utilisateur;
import fr.bpce.digital.outilfeedback.service.UtilisateurService;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.CharBuffer;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires pour la classe {@link UtilisateurService}.
 * <p>
 * Cette classe de test utilise Mockito pour simuler les dépendances (DAO et PasswordEncoder)
 * afin de tester la logique métier de UtilisateurService de manière isolée.
 * Les tests couvrent à la fois les nouvelles méthodes sécurisées et les méthodes dépréciées
 * pour assurer la compatibilité ascendante.
 * </p>
 * <p>
 * <strong>Couverture des tests :</strong>
 * </p>
 * <ul>
 *   <li>Authentification sécurisée avec findByUsernameForAuthentication</li>
 *   <li>Authentification legacy (dépréciée)</li>
 *   <li>Gestion des mots de passe avec nettoyage mémoire</li>
 *   <li>Nouvelles méthodes utilitaires</li>
 *   <li>Conversion DTO et sécurité des données</li>
 * </ul>
 *
 * @see UtilisateurService
 * @see UtilisateurDao
 * @see PasswordEncoder
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    /**
     * Mock de {@link UtilisateurDao} utilisé pour simuler les interactions
     * avec la base de données sans dépendance réelle.
     */
    @Mock
    private UtilisateurDao utilisateurDao;

    /**
     * Mock de {@link PasswordEncoder} utilisé pour simuler l'encodage
     * et la vérification des mots de passe sans calcul BCrypt réel.
     */
    @Mock
    private PasswordEncoder passwordEncoder;

    /**
     * Instance de {@link UtilisateurService} sous test, avec
     * {@link #utilisateurDao} et {@link #passwordEncoder} injectés
     * automatiquement par Mockito.
     */
    @InjectMocks
    private UtilisateurService utilisateurService;

    /**
     * Instance de {@link Utilisateur} initialisée avant chaque test
     * avec des valeurs de référence (id=1, username="utilisateurtest",
     * mot de passe haché, {@code mustChangeCode=false}).
     */
    private Utilisateur utilisateurTest;

    /**
     * Initialise {@link #utilisateurTest} avec des valeurs de référence
     * avant chaque test, afin de garantir l'isolation entre les scénarios.
     */
    @BeforeEach
    void initialisation() {
        utilisateurTest = new Utilisateur();
        utilisateurTest.setIdUtilisateur(1);
        utilisateurTest.setUsername("utilisateurtest");
        utilisateurTest.setCode("motDePasseHache");
        utilisateurTest.setMustChangeCode(false);
    }

    /**
     * Teste que {@code findAll()} retourne une liste de {@link UtilisateurDTO}
     * correctement mappée et que le mot de passe n'est jamais exposé ({@code code=null}).
     */
    @Test
    void findAll_devrait_retourner_liste_utilisateurs_dto() {
        // Etant donné
        when(utilisateurDao.findAll()).thenReturn(Collections.singletonList(utilisateurTest));

        // Quand
        List<UtilisateurDTO> resultat = utilisateurService.findAll();

        // Alors
        assertNotNull(resultat);
        assertEquals(1, resultat.size());
        assertEquals("utilisateurtest", resultat.get(0).getUsername());
        assertNull(resultat.get(0).getCode()); // Vérifier que le mot de passe n'est pas exposé
        verify(utilisateurDao, times(1)).findAll();
    }

    /**
     * Teste que {@code saveUser(UtilisateurCreationDTO)} sauvegarde correctement
     * un nouvel utilisateur avec le mot de passe encodé, le flag {@code mustChangeCode}
     * à {@code true}, et que {@code clearCode()} est appelé après la sauvegarde.
     */
    @Test
    void saveUser_devrait_sauvegarder_nouvel_utilisateur_avec_succes() throws UtilisateurCreationException {
        // Etant donné
        UtilisateurCreationDTO creationDTO = spy(new UtilisateurCreationDTO());
        creationDTO.setUsername("nouvelutilisateur");
        creationDTO.setCode("MotDePasse123".toCharArray());

        when(utilisateurDao.existsByUsername("nouvelutilisateur")).thenReturn(false);
        when(passwordEncoder.encode(any(CharSequence.class))).thenReturn("motDePasseEncode");

        ArgumentCaptor<Utilisateur> utilisateurCaptor = ArgumentCaptor.forClass(Utilisateur.class);

        // Quand
        utilisateurService.saveUser(creationDTO);

        // Alors
        verify(utilisateurDao).save(utilisateurCaptor.capture());
        Utilisateur utilisateurSauvegarde = utilisateurCaptor.getValue();

        assertEquals("nouvelutilisateur", utilisateurSauvegarde.getUsername());
        assertEquals("motDePasseEncode", utilisateurSauvegarde.getCode());
        assertTrue(utilisateurSauvegarde.isMustChangeCode());

        // Vérifier que clearCode() a été appelée
        verify(creationDTO).clearCode();
    }

    /**
     * Teste que {@code saveUser(UtilisateurCreationDTO)} lève une
     * {@link UtilisateurCreationException} lorsque le nom d'utilisateur est déjà pris,
     * et que le mot de passe est effacé (remplacé par des espaces) même en cas d'échec.
     */
    @Test
    void saveUser_devrait_lever_exception_si_nom_utilisateur_existe() {
        // Etant donné
        UtilisateurCreationDTO creationDTO = new UtilisateurCreationDTO();
        creationDTO.setUsername("utilisateurexistant");
        creationDTO.setCode("MotDePasse123".toCharArray());

        when(utilisateurDao.existsByUsername("utilisateurexistant")).thenReturn(true);

        // Quand & Alors
        UtilisateurCreationException exception = assertThrows(UtilisateurCreationException.class, () -> {
            utilisateurService.saveUser(creationDTO);
        });

        assertEquals("Ce nom d'utilisateur est déjà utilisé.", exception.getMessage());
        verify(utilisateurDao, never()).save(any(Utilisateur.class));

        char[] motDePasseEffaceAttendu = new char[13];
        Arrays.fill(motDePasseEffaceAttendu, ' ');
        assertArrayEquals(motDePasseEffaceAttendu, creationDTO.getCode());
    }

    /**
     * Teste que {@code authenticateUser(String, char[])} retourne un {@link UtilisateurDTO}
     * (sans mot de passe exposé) lorsque les identifiants sont corrects, et que le tableau
     * de caractères est effacé ({@code '\0'}) après l'opération.
     * <p>
     * Vérifie également que la méthode sécurisée
     * {@code findByUsernameForAuthentication()} est utilisée.
     * </p>
     */
    @Test
    void authenticateUser_devrait_retourner_utilisateur_dto_si_succes() {
        // Etant donné
        char[] motDePasseBrut = "motdepasse".toCharArray();
        when(utilisateurDao.findByUsernameForAuthentication("utilisateurtest")).thenReturn(Optional.of(utilisateurTest));
        when(passwordEncoder.matches(CharBuffer.wrap(motDePasseBrut), "motDePasseHache")).thenReturn(true);

        // Quand
        UtilisateurDTO resultat = utilisateurService.authenticateUser("utilisateurtest", motDePasseBrut);

        // Alors
        assertNotNull(resultat);
        assertEquals("utilisateurtest", resultat.getUsername());
        assertNull(resultat.getCode()); // Le mot de passe ne doit jamais être exposé

        // Vérification que le mot de passe a été effacé avec des caractères null
        char[] motDePasseEffaceAttendu = new char[motDePasseBrut.length];
        Arrays.fill(motDePasseEffaceAttendu, '\0');
        assertArrayEquals(motDePasseEffaceAttendu, motDePasseBrut);

        // Vérifier l'utilisation de la nouvelle méthode sécurisée
        verify(utilisateurDao).findByUsernameForAuthentication("utilisateurtest");
    }

    /**
     * Teste que {@code authenticateUser(String, char[])} retourne {@code null}
     * lorsque le mot de passe fourni ne correspond pas au hash stocké,
     * et que le tableau de caractères est effacé ({@code '\0'}) dans tous les cas.
     */
    @Test
    void authenticateUser_devrait_retourner_null_si_mauvais_mot_de_passe() {
        // Etant donné
        char[] motDePasseBrut = "mauvaisMotDePasse".toCharArray();
        when(utilisateurDao.findByUsernameForAuthentication("utilisateurtest")).thenReturn(Optional.of(utilisateurTest));
        when(passwordEncoder.matches(CharBuffer.wrap(motDePasseBrut), "motDePasseHache")).thenReturn(false);

        // Quand
        UtilisateurDTO resultat = utilisateurService.authenticateUser("utilisateurtest", motDePasseBrut);

        // Alors
        assertNull(resultat);

        // Vérification que le mot de passe a été effacé avec des caractères null
        char[] motDePasseEffaceAttendu = new char[motDePasseBrut.length];
        Arrays.fill(motDePasseEffaceAttendu, '\0');
        assertArrayEquals(motDePasseEffaceAttendu, motDePasseBrut);
    }

    /**
     * Teste que {@code authenticateUser(String, char[])} retourne {@code null}
     * lorsque l'utilisateur n'existe pas, sans appeler {@link PasswordEncoder#matches},
     * et que le tableau de caractères est effacé ({@code '\0'}) même en cas d'échec.
     */
    @Test
    void authenticateUser_devrait_retourner_null_si_utilisateur_non_trouve() {
        // Etant donné
        char[] motDePasseBrut = "motdepasse".toCharArray();
        when(utilisateurDao.findByUsernameForAuthentication("utilisateurinconnu")).thenReturn(Optional.empty());

        // Quand
        UtilisateurDTO resultat = utilisateurService.authenticateUser("utilisateurinconnu", motDePasseBrut);

        // Alors
        assertNull(resultat);
        verify(passwordEncoder, never()).matches(any(CharSequence.class), anyString());

        // Vérification du nettoyage mémoire même en cas d'échec
        char[] motDePasseEffaceAttendu = new char[motDePasseBrut.length];
        Arrays.fill(motDePasseEffaceAttendu, '\0');
        assertArrayEquals(motDePasseEffaceAttendu, motDePasseBrut);
    }

    /**
     * Teste que {@code findByUsername(String)} retourne un {@link UtilisateurDTO}
     * correctement mappé (sans mot de passe exposé) lorsque l'utilisateur existe.
     */
    @Test
    void findByUsername_devrait_retourner_dto_quand_trouve() {
        // Etant donné
        when(utilisateurDao.findByUsername("utilisateurtest")).thenReturn(Optional.of(utilisateurTest));

        // Quand
        UtilisateurDTO resultat = utilisateurService.findByUsername("utilisateurtest");

        // Alors
        assertNotNull(resultat);
        assertEquals(utilisateurTest.getUsername(), resultat.getUsername());
        assertNull(resultat.getCode()); // Vérifier la sécurité
    }

    /**
     * Teste que {@code findByUsername(String)} retourne {@code null}
     * lorsque l'utilisateur n'existe pas.
     */
    @Test
    void findByUsername_devrait_retourner_null_quand_non_trouve() {
        // Etant donné
        when(utilisateurDao.findByUsername("utilisateurinconnu")).thenReturn(Optional.empty());

        // Quand
        UtilisateurDTO resultat = utilisateurService.findByUsername("utilisateurinconnu");

        // Alors
        assertNull(resultat);
    }

    /**
     * Teste que {@code deleteUser(Integer)} appelle {@code deleteById()} sur le DAO
     * lorsque l'utilisateur existe.
     */
    @Test
    void deleteUser_devrait_appeler_dao_delete_quand_utilisateur_existe() throws UtilisateurCreationException {
        // Etant donné
        Integer idUtilisateur = 1;
        when(utilisateurDao.existsById(idUtilisateur)).thenReturn(true);

        // Quand
        utilisateurService.deleteUser(idUtilisateur);

        // Alors
        verify(utilisateurDao, times(1)).deleteById(idUtilisateur);
    }

    /**
     * Teste que {@code deleteUser(Integer)} lève une {@link UtilisateurCreationException}
     * avec le message attendu lorsque l'utilisateur n'existe pas, sans appeler
     * {@code deleteById()}.
     */
    @Test
    void deleteUser_devrait_lever_exception_quand_utilisateur_non_trouve() {
        // Etant donné
        Integer idUtilisateur = 99;
        when(utilisateurDao.existsById(idUtilisateur)).thenReturn(false);

        // Quand & Alors
        UtilisateurCreationException exception = assertThrows(UtilisateurCreationException.class, () -> {
            utilisateurService.deleteUser(idUtilisateur);
        });
        assertEquals("Utilisateur non trouvé avec l'ID: 99", exception.getMessage());
        verify(utilisateurDao, never()).deleteById(anyInt());
    }

    /**
     * Teste que {@code updateCode(Integer, char[])} encode le nouveau mot de passe,
     * appelle {@code updateCodeAndMustChangeFlag()} sur le DAO et efface le tableau
     * de caractères ({@code '\0'}) après l'opération.
     */
    @Test
    void updateCode_devrait_mettre_a_jour_mot_de_passe_avec_succes() throws UtilisateurCreationException {
        // Etant donné
        Integer idUtilisateur = 1;
        char[] nouveauMotDePasse = "nouveauMotDePasse123".toCharArray();
        char[] copieMotDePasse = Arrays.copyOf(nouveauMotDePasse, nouveauMotDePasse.length);

        when(utilisateurDao.findById(idUtilisateur)).thenReturn(Optional.of(utilisateurTest));
        when(passwordEncoder.encode(CharBuffer.wrap(nouveauMotDePasse))).thenReturn("nouveauMotDePasseHache");

        when(utilisateurDao.updateCodeAndMustChangeFlag(idUtilisateur, "nouveauMotDePasseHache", false))
                .thenReturn(1);

        // Quand
        utilisateurService.updateCode(idUtilisateur, nouveauMotDePasse);

        // Alors
        verify(utilisateurDao).updateCodeAndMustChangeFlag(idUtilisateur, "nouveauMotDePasseHache", false);
        verify(utilisateurDao, never()).save(any(Utilisateur.class));

        // Vérification que le mot de passe a été effacé avec des caractères null
        char[] motDePasseEffaceAttendu = new char[copieMotDePasse.length];
        Arrays.fill(motDePasseEffaceAttendu, '\0');
        assertArrayEquals(motDePasseEffaceAttendu, nouveauMotDePasse);
    }


    /**
     * Teste que {@code updateCode(Integer, char[])} lève une
     * {@link UtilisateurCreationException} lorsque {@code updateCodeAndMustChangeFlag()}
     * retourne {@code 0} (aucune ligne mise à jour).
     */
    @Test
    void updateCode_devrait_lancer_exception_si_echec_mise_a_jour() {
        // Etant donné
        Integer idUtilisateur = 1;
        char[] nouveauMotDePasse = "nouveauMotDePasse123".toCharArray();

        when(utilisateurDao.findById(idUtilisateur)).thenReturn(Optional.of(utilisateurTest));
        when(passwordEncoder.encode(CharBuffer.wrap(nouveauMotDePasse))).thenReturn("nouveauMotDePasseHache");

        when(utilisateurDao.updateCodeAndMustChangeFlag(idUtilisateur, "nouveauMotDePasseHache", false))
                .thenReturn(0);

        // Quand & Alors
        UtilisateurCreationException exception = assertThrows(UtilisateurCreationException.class, () -> {
            utilisateurService.updateCode(idUtilisateur, nouveauMotDePasse);
        });

        assertEquals("Échec de la mise à jour du code", exception.getMessage());
    }

    /**
     * Teste que {@code updateCode(Integer, char[])} lève une
     * {@link UtilisateurCreationException} lorsque le mot de passe fourni
     * contient moins de 8 caractères, sans appeler le DAO.
     */
    @Test
    void updateCode_devrait_lever_exception_pour_mot_de_passe_trop_court() {
        // Etant donné
        char[] motDePasseCourt = "court".toCharArray();

        // Quand & Alors
        UtilisateurCreationException ex = assertThrows(UtilisateurCreationException.class, () -> {
            utilisateurService.updateCode(1, motDePasseCourt);
        });

        assertEquals("Le mot de passe est requis et doit contenir au moins 8 caractères.", ex.getMessage());
        verify(utilisateurDao, never()).save(any());
    }

    /**
     * Teste que {@code mustChangeCode(Integer)} retourne {@code true}
     * lorsque le flag {@code mustChangeCode} de l'utilisateur est activé.
     */
    @Test
    void mustChangeCode_devrait_retourner_true_quand_flag_active() throws UtilisateurCreationException {
        // Etant donné
        utilisateurTest.setMustChangeCode(true);
        when(utilisateurDao.findById(1)).thenReturn(Optional.of(utilisateurTest));

        // Quand
        boolean resultat = utilisateurService.mustChangeCode(1);

        // Alors
        assertTrue(resultat);
    }

    /**
     * Teste que {@code mustChangeCodeByUsername(String)} retourne {@code false}
     * lorsque l'utilisateur n'existe pas.
     */
    @Test
    void mustChangeCodeByUsername_devrait_retourner_false_quand_utilisateur_non_trouve() {
        // Etant donné
        when(utilisateurDao.findByUsername("utilisateurinconnu")).thenReturn(Optional.empty());

        // Quand
        boolean resultat = utilisateurService.mustChangeCodeByUsername("utilisateurinconnu");

        // Alors
        assertFalse(resultat);
    }

    /**
     * Teste que {@code forceMustChangeCode(Integer)} active le flag
     * {@code mustChangeCode} et sauvegarde l'utilisateur via le DAO.
     */
    @Test
    void forceMustChangeCode_devrait_activer_flag_et_sauvegarder() throws UtilisateurCreationException {
        // Etant donné
        utilisateurTest.setMustChangeCode(false);
        when(utilisateurDao.findById(1)).thenReturn(Optional.of(utilisateurTest));
        ArgumentCaptor<Utilisateur> utilisateurCaptor = ArgumentCaptor.forClass(Utilisateur.class);

        // Quand
        utilisateurService.forceMustChangeCode(1);

        // Alors
        verify(utilisateurDao).save(utilisateurCaptor.capture());
        assertTrue(utilisateurCaptor.getValue().isMustChangeCode());
    }

    /**
     * Teste que {@code changeCodeWithVerification(String, char[], char[])} met à jour
     * le mot de passe lorsque l'ancien mot de passe est correct, efface les deux tableaux
     * de caractères ({@code '\0'}) et utilise la méthode sécurisée
     * {@code findByUsernameForAuthentication()}.
     */
    @Test
    void changeCodeWithVerification_devrait_reussir_avec_ancien_mot_de_passe_correct() throws UtilisateurCreationException {
        // Etant donné
        char[] ancienMdp = "motdepasse".toCharArray();
        char[] nouveauMdp = "nouveauMotDePasseRobuste".toCharArray();

        when(utilisateurDao.findByUsernameForAuthentication("utilisateurtest")).thenReturn(Optional.of(utilisateurTest));
        when(passwordEncoder.matches(CharBuffer.wrap(ancienMdp), utilisateurTest.getCode())).thenReturn(true);
        when(passwordEncoder.encode(CharBuffer.wrap(nouveauMdp))).thenReturn("nouveauMotDePasseHache");

        // Quand
        utilisateurService.changeCodeWithVerification("utilisateurtest", ancienMdp, nouveauMdp);

        // Alors
        verify(utilisateurDao).updatePasswordAndResetFlag("utilisateurtest", "nouveauMotDePasseHache", false);
        // Vérifier l'utilisation de la nouvelle méthode sécurisée
        verify(utilisateurDao).findByUsernameForAuthentication("utilisateurtest");
        verify(utilisateurDao, never()).findByUsername("utilisateurtest");

        // Vérification que les mots de passe ont été effacés avec des caractères null
        char[] ancienMdpEffaceAttendu = new char[ancienMdp.length];
        Arrays.fill(ancienMdpEffaceAttendu, '\0');
        assertArrayEquals(ancienMdpEffaceAttendu, ancienMdp);

        char[] nouveauMdpEffaceAttendu = new char[nouveauMdp.length];
        Arrays.fill(nouveauMdpEffaceAttendu, '\0');
        assertArrayEquals(nouveauMdpEffaceAttendu, nouveauMdp);
    }

    /**
     * Teste que {@code changeCodeWithVerification(String, char[], char[])} lève une
     * {@link SecurityException} lorsque l'ancien mot de passe est incorrect, sans
     * appeler {@code updatePasswordAndResetFlag()}, et efface les deux tableaux
     * de caractères ({@code '\0'}) même en cas d'échec.
     */
    @Test
    void changeCodeWithVerification_devrait_lever_exception_securite_avec_ancien_mot_de_passe_incorrect() {
        // Etant donné
        char[] ancienMdp = "mauvaisMotDePasse".toCharArray();
        char[] nouveauMdp = "nouveauMotDePasseRobuste".toCharArray();

        when(utilisateurDao.findByUsernameForAuthentication("utilisateurtest")).thenReturn(Optional.of(utilisateurTest));
        when(passwordEncoder.matches(CharBuffer.wrap(ancienMdp), utilisateurTest.getCode())).thenReturn(false);

        // Quand & Alors
        SecurityException ex = assertThrows(SecurityException.class, () -> {
            utilisateurService.changeCodeWithVerification("utilisateurtest", ancienMdp, nouveauMdp);
        });

        assertEquals("L'ancien mot de passe est incorrect.", ex.getMessage());
        verify(utilisateurDao, never()).updatePasswordAndResetFlag(anyString(), anyString(), any(Boolean.class));

        // Vérification que les mots de passe ont été effacés avec des caractères null
        char[] ancienMdpEffaceAttendu = new char[ancienMdp.length];
        Arrays.fill(ancienMdpEffaceAttendu, '\0');
        assertArrayEquals(ancienMdpEffaceAttendu, ancienMdp);

        char[] nouveauMdpEffaceAttendu = new char[nouveauMdp.length];
        Arrays.fill(nouveauMdpEffaceAttendu, '\0');
        assertArrayEquals(nouveauMdpEffaceAttendu, nouveauMdp);
    }

    /**
     * Teste que {@code changeUserCode(String, char[])} encode le nouveau mot de passe,
     * appelle {@code updatePasswordAndResetFlag()} via la méthode sécurisée
     * {@code findByUsernameForAuthentication()}, et efface le tableau de caractères
     * ({@code '\0'}) après l'opération.
     */
    @Test
    void changeUserCode_devrait_mettre_a_jour_mot_de_passe_pour_utilisateur() throws UtilisateurCreationException {
        // Etant donné
        char[] nouveauMdp = "nouveauMotDePasseParAdmin".toCharArray();
        when(utilisateurDao.findByUsernameForAuthentication("utilisateurtest")).thenReturn(Optional.of(utilisateurTest));
        when(passwordEncoder.encode(CharBuffer.wrap(nouveauMdp))).thenReturn("motDePasseDefiniParAdmin");

        // Quand
        utilisateurService.changeUserCode("utilisateurtest", nouveauMdp);

        // Alors
        verify(utilisateurDao).updatePasswordAndResetFlag("utilisateurtest", "motDePasseDefiniParAdmin", false);
        // Vérifier l'utilisation de la nouvelle méthode sécurisée
        verify(utilisateurDao).findByUsernameForAuthentication("utilisateurtest");
        verify(utilisateurDao, never()).save(any(Utilisateur.class));

        // Vérification du nettoyage mémoire
        char[] nouveauMdpEffaceAttendu = new char[nouveauMdp.length];
        Arrays.fill(nouveauMdpEffaceAttendu, '\0');
        assertArrayEquals(nouveauMdpEffaceAttendu, nouveauMdp);
    }

    /**
     * Teste que {@code findAllPendingCodeUpdates()} retourne une liste de
     * {@link UtilisateurDTO} pour les utilisateurs ayant {@code mustChangeCode=true},
     * sans exposer le mot de passe ({@code code=null}).
     */
    @Test
    void findAllPendingCodeUpdates_devrait_retourner_utilisateurs_avec_changement_obligatoire() {
        // Etant donné
        Utilisateur utilisateurAvecChangement = new Utilisateur();
        utilisateurAvecChangement.setIdUtilisateur(2);
        utilisateurAvecChangement.setUsername("userPending");
        utilisateurAvecChangement.setMustChangeCode(true);

        when(utilisateurDao.findAllPendingCodeUpdates()).thenReturn(Collections.singletonList(utilisateurAvecChangement));

        // Quand
        List<UtilisateurDTO> resultat = utilisateurService.findAllPendingCodeUpdates();

        // Alors
        assertNotNull(resultat);
        assertEquals(1, resultat.size());
        assertEquals("userPending", resultat.get(0).getUsername());
        assertTrue(resultat.get(0).isMustChangeCode());
        assertNull(resultat.get(0).getCode()); // Vérifier la sécurité
        verify(utilisateurDao).findAllPendingCodeUpdates();
    }

    /**
     * Teste que {@code existsByUsername(String)} retourne {@code true}
     * lorsque le nom d'utilisateur existe en base.
     */
    @Test
    void existsByUsername_devrait_retourner_true_si_utilisateur_existe() {
        // Etant donné
        when(utilisateurDao.existsByUsername("utilisateurExistant")).thenReturn(true);

        // Quand
        boolean resultat = utilisateurService.existsByUsername("utilisateurExistant");

        // Alors
        assertTrue(resultat);
        verify(utilisateurDao).existsByUsername("utilisateurExistant");
    }

    /**
     * Teste que {@code existsByUsername(String)} retourne {@code false}
     * lorsque le nom d'utilisateur n'existe pas en base.
     */
    @Test
    void existsByUsername_devrait_retourner_false_si_utilisateur_nexiste_pas() {
        // Etant donné
        when(utilisateurDao.existsByUsername("utilisateurInexistant")).thenReturn(false);

        // Quand
        boolean resultat = utilisateurService.existsByUsername("utilisateurInexistant");

        // Alors
        assertFalse(resultat);
        verify(utilisateurDao).existsByUsername("utilisateurInexistant");
    }

    /**
     * Teste que la conversion interne vers {@link UtilisateurDTO} ne expose jamais
     * le mot de passe ({@code code=null}), et que tous les autres champs
     * ({@code username}, {@code idUtilisateur}, {@code mustChangeCode}) sont
     * correctement mappés.
     */
    @Test
    void convertToDTO_ne_devrait_jamais_exposer_le_mot_de_passe() {
        // Etant donné
        when(utilisateurDao.findById(1)).thenReturn(Optional.of(utilisateurTest));

        // Quand
        UtilisateurDTO dto = utilisateurService.findById(1);

        // Alors
        assertNotNull(dto);
        assertEquals(utilisateurTest.getUsername(), dto.getUsername());
        assertEquals(utilisateurTest.getIdUtilisateur(), dto.getIdUtilisateur());
        assertFalse(dto.isAdmin()); // Toujours false selon convertToDTO
        assertEquals(utilisateurTest.isMustChangeCode(), dto.isMustChangeCode());
        assertNull(dto.getCode()); // Le mot de passe ne doit JAMAIS être exposé
    }
}
