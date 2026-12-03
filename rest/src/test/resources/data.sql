-- Jeu de données du profil test (base H2 en mémoire), chargé au démarrage
-- (spring.sql.init.mode=embedded, après la création du schéma par Hibernate).
--
-- Comptes utilisés par les scénarios Karate (src/test/resources/features) :
--   admin / password  -> rôle ADMIN
--   user1 / password  -> rôle USER
-- Le mot de passe est stocké haché en BCrypt et must_change_password vaut false,
-- pour que les comptes soient utilisables sans changement de mot de passe.
--
-- Les insertions sont conditionnelles : RoleService crée aussi les rôles au démarrage,
-- et l'ordre entre ce script et RoleService n'est pas garanti.

INSERT INTO Role (name, description)
SELECT 'ADMIN', 'Administrateur - Accès complet au système'
WHERE NOT EXISTS (SELECT 1 FROM Role WHERE name = 'ADMIN');
INSERT INTO Role (name, description)
SELECT 'USER', 'Utilisateur standard - Accès aux fonctionnalités de base'
WHERE NOT EXISTS (SELECT 1 FROM Role WHERE name = 'USER');

INSERT INTO Utilisateur (username, code, must_change_password)
SELECT 'admin', '$2a$10$6yMjeZ9etFDpKGBOHI1eyun1x623qt88hdJtMAVJP9H0REYoxYaCy', false
WHERE NOT EXISTS (SELECT 1 FROM Utilisateur WHERE username = 'admin');
INSERT INTO Utilisateur (username, code, must_change_password)
SELECT 'user1', '$2a$10$6yMjeZ9etFDpKGBOHI1eyun1x623qt88hdJtMAVJP9H0REYoxYaCy', false
WHERE NOT EXISTS (SELECT 1 FROM Utilisateur WHERE username = 'user1');

INSERT INTO Utilisateur_role (id_utilisateur, id_role)
SELECT u.idUtilisateur, r.idRole FROM Utilisateur u, Role r
WHERE u.username = 'admin' AND r.name = 'ADMIN'
  AND NOT EXISTS (SELECT 1 FROM Utilisateur_role ur WHERE ur.id_utilisateur = u.idUtilisateur AND ur.id_role = r.idRole);
INSERT INTO Utilisateur_role (id_utilisateur, id_role)
SELECT u.idUtilisateur, r.idRole FROM Utilisateur u, Role r
WHERE u.username = 'user1' AND r.name = 'USER'
  AND NOT EXISTS (SELECT 1 FROM Utilisateur_role ur WHERE ur.id_utilisateur = u.idUtilisateur AND ur.id_role = r.idRole);

-- Feedbacks de démonstration (le scénario [GET] /all de feedback.feature attend une liste non vide)
INSERT INTO Feedback (applicationUtilisatrice, commentaire, idTicketJira, librairie, noteDocumentation, noteComposants, dateAjout)
SELECT 'application-demo', 'Documentation claire, exemples utiles', 'DEMO-1', 'librairie-demo', 4, 5, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Feedback WHERE idTicketJira = 'DEMO-1');
INSERT INTO Feedback (applicationUtilisatrice, commentaire, idTicketJira, librairie, noteDocumentation, noteComposants, dateAjout)
SELECT NULL, 'Il manque un guide de migration', NULL, 'librairie-demo', 2, 3, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Feedback WHERE commentaire = 'Il manque un guide de migration');
