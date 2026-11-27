package fr.bpce.digital.outilfeedback.service;

import fr.bpce.digital.outilfeedback.dao.UtilisateurDao;
import fr.bpce.digital.outilfeedback.model.Utilisateur;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.logging.Logger;

/**
 * Composant Spring exécuté au démarrage pour encoder les codes {@link Utilisateur}
 * encore stockés en texte clair dans la base de données.
 *
 * <p>Implémente {@link CommandLineRunner} : la méthode {@link #run(String...)} est
 * appelée automatiquement par Spring Boot après l'initialisation du contexte.
 * Les codes sont encodés via {@link PasswordEncoder} et persistés via {@link UtilisateurDao}.
 * L'encodage individuel est délégué à {@link #migrateUser(Utilisateur)}.</p>
 *
 * @see CommandLineRunner
 * @see UtilisateurDao#findAllPendingCodeUpdates()
 */
@Component
public class PasswordMigrationService implements CommandLineRunner {

    private static final Logger logger = Logger.getLogger(PasswordMigrationService.class.getName());

    private final UtilisateurDao utilisateurDao;
    private final PasswordEncoder passwordEncoder;

    /**
     * Construit le service avec les dépendances nécessaires à la migration.
     *
     * @param utilisateurDao  le DAO d'accès aux utilisateurs
     * @param passwordEncoder l'encodeur utilisé pour hacher les codes
     */
    public PasswordMigrationService(UtilisateurDao utilisateurDao, PasswordEncoder passwordEncoder) {
        this.utilisateurDao = utilisateurDao;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Point d'entrée de la migration, appelé automatiquement par Spring Boot au démarrage.
     *
     * <p>Récupère les {@link Utilisateur} dont le code est en attente de migration via
     * {@link UtilisateurDao#findAllPendingCodeUpdates()}, puis délègue l'encodage
     * de chacun à {@link #migrateUser(Utilisateur)}.
     * Si la liste est vide, la migration se termine immédiatement sans traitement.</p>
     *
     * @param args arguments de la ligne de commande (non utilisés)
     * @throws Exception si une erreur non gérée survient durant la migration
     */
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        logger.info("Démarrage de la migration des mots de passe...");

        List<Utilisateur> usersToMigrate = utilisateurDao.findAllPendingCodeUpdates();

        if (usersToMigrate.isEmpty()) {
            logger.info("Migration terminée. Aucun mot de passe en clair à migrer.");
            return;
        }

        for (Utilisateur user: usersToMigrate){
            String rawCode = user.getCode();
            // Ne migrer que si le code n'est PAS déjà un hash BCrypt (commence par "$2a$", "$2b$" ou "$2y$")
            if(rawCode != null && !rawCode.isEmpty() && !rawCode.startsWith("$2")){
                user.setCode(passwordEncoder.encode(rawCode));
                utilisateurDao.save(user);
            }
        }

        usersToMigrate.clear();
        logger.info("Migration effectuée avec succès.");
    }

    /**
     * Encode le code d'un {@link Utilisateur} et persiste la mise à jour.
     *
     * <p>Si le code est {@code null} ou vide, l'utilisateur est ignoré.
     * En cas d'exception, l'erreur est loggée (identifiant sanitizé via
     * {@link #sanitizeForLog}) sans propager l'exception, afin de ne pas
     * interrompre la migration des autres utilisateurs.</p>
     *
     * @param user l'{@link Utilisateur} dont le code doit être encodé et persisté
     */
    @Transactional
    public void migrateUser(Utilisateur user){
        try{
            if(user.getCode() != null && !user.getCode().isEmpty()){
                String encodedCode = passwordEncoder.encode(user.getCode());
                user.setCode(encodedCode);
                utilisateurDao.save(user);
            }
        } catch (Exception e){
            String safeId = sanitizeForLog(String.valueOf(user.getIdUtilisateur()));
            logger.severe("Erreur lors de la migration de l'utilisateur: " + safeId);
        }
    }

    /**
     * Sanitise une chaîne avant écriture dans les logs pour prévenir le Log Forging.
     *
     * <p>Remplace les caractères {@code \r}, {@code \n}, {@code \t} et tous les
     * caractères de contrôle ({@code \p{Cntrl}}) par {@code _}.</p>
     *
     * @param input la chaîne à sanitiser ; {@code null} produit {@code "null"}
     * @return la chaîne sanitisée et élaguée ({@link String#trim()})
     */
    private String sanitizeForLog(String input) {
        if (input == null) {
            return "null";
        }

        // Supprime ou remplace les caractères dangereux pour les logs
        return input.replaceAll("[\r\n\t]", "_")  // Remplace retours chariot, nouvelles lignes, tabulations
                .replaceAll("[\\p{Cntrl}]", "_")  // Remplace tous les caractères de contrôle
                .trim();
    }
}
