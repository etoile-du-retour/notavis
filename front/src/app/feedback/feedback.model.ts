/**
 * Corps attendu par `POST /feedback/addFeedback`
 * (miroir de `FeedbackCreationDTO` côté back).
 */
export interface FeedbackCreation {
  /** Librairie ou composant évalué. Obligatoire. */
  librairie: string;
  /** Note des composants, de 1 à 5. */
  noteComposants: number;
  /** Note du site de documentation, de 1 à 5. */
  noteDocumentation: number;
  /** Commentaire libre, 1000 caractères maximum (chaîne vide acceptée). */
  commentaire: string;
  /** Application qui affiche le formulaire. Optionnelle, jamais composée uniquement d'espaces. */
  applicationUtilisatrice?: string;
  /** Ticket Jira associé. Optionnel. */
  idTicketJira?: string;
}

/** Longueur maximale du commentaire, alignée sur la contrainte `@Size(max = 1000)` du back. */
export const COMMENTAIRE_MAX_LENGTH = 1000;
