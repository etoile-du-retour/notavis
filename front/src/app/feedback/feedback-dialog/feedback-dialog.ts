import {
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  afterRenderEffect,
  inject,
  input,
  model,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { COMMENTAIRE_MAX_LENGTH, FeedbackCreation } from '../feedback.model';
import { FeedbackService } from '../feedback.service';
import { StarRating } from '../star-rating/star-rating';

let nextId = 0;

type Statut = 'saisie' | 'envoi' | 'envoye' | 'erreur';

/**
 * Fenêtre modale « Laissez votre avis » : note des composants, note du site
 * et commentaire libre, envoyés à `POST /feedback/addFeedback`.
 *
 * Usage :
 * ```html
 * <app-feedback-dialog [(open)]="avisOuvert" librairie="ma-librairie" applicationUtilisatrice="mon-app" />
 * ```
 */
@Component({
  selector: 'app-feedback-dialog',
  imports: [ReactiveFormsModule, StarRating],
  templateUrl: './feedback-dialog.html',
  styleUrl: './feedback-dialog.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FeedbackDialog {
  /** Librairie ou composant évalué (obligatoire côté API). */
  readonly librairie = input.required<string>();
  /** Application qui affiche le formulaire. */
  readonly applicationUtilisatrice = input<string>();
  /** Ticket Jira à rattacher à l'avis. */
  readonly idTicketJira = input<string>();
  /** Ouverture de la fenêtre, utilisable en liaison bidirectionnelle `[(open)]`. */
  readonly open = model(false);
  /** Émis quand l'avis a été enregistré par l'API. */
  readonly envoye = output<FeedbackCreation>();

  private readonly feedbackService = inject(FeedbackService);
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly ids = (id => ({
    titre: `feedback-titre-${id}`,
    commentaire: `feedback-commentaire-${id}`,
  }))(nextId++);
  protected readonly commentaireMax = COMMENTAIRE_MAX_LENGTH;
  protected readonly statut = signal<Statut>('saisie');

  protected readonly form = inject(NonNullableFormBuilder).group({
    noteComposants: [0, Validators.min(1)],
    noteDocumentation: [0, Validators.min(1)],
    commentaire: ['', Validators.maxLength(COMMENTAIRE_MAX_LENGTH)],
  });

  constructor() {
    // Synchronise l'élément <dialog> natif avec `open` (après rendu, quand le DOM existe).
    afterRenderEffect(() => {
      const dialog = this.dialog().nativeElement;
      if (this.open() && !dialog.open) {
        this.reinitialiser();
        dialog.showModal();
      } else if (!this.open() && dialog.open) {
        dialog.close();
      }
    });
  }

  protected erreurNote(controle: 'noteComposants' | 'noteDocumentation'): string | null {
    const c = this.form.controls[controle];
    return c.invalid && c.touched ? 'Veuillez sélectionner une note.' : null;
  }

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.statut() === 'envoi') {
      return;
    }

    const { noteComposants, noteDocumentation, commentaire } = this.form.getRawValue();
    const feedback: FeedbackCreation = {
      librairie: this.librairie(),
      noteComposants,
      noteDocumentation,
      commentaire: commentaire.trim(),
      ...optionnel('applicationUtilisatrice', this.applicationUtilisatrice()),
      ...optionnel('idTicketJira', this.idTicketJira()),
    };

    this.statut.set('envoi');
    this.form.disable();
    this.feedbackService.envoyer(feedback).subscribe({
      next: () => {
        this.statut.set('envoye');
        this.envoye.emit(feedback);
      },
      error: () => {
        this.statut.set('erreur');
        this.form.enable();
      },
    });
  }

  protected fermer(): void {
    this.open.set(false);
  }

  /** Ferme la fenêtre sur un clic dans le fond assombri (hors du panneau). */
  protected clicFond(event: MouseEvent): void {
    if (event.target === this.dialog().nativeElement) {
      this.fermer();
    }
  }

  private reinitialiser(): void {
    this.form.reset();
    this.form.enable();
    this.statut.set('saisie');
  }
}

/** N'inclut le champ que s'il contient autre chose que des espaces (règle de l'API). */
function optionnel<K extends string>(cle: K, valeur: string | undefined): Partial<Record<K, string>> {
  const v = valeur?.trim();
  return v ? ({ [cle]: v } as Record<K, string>) : {};
}
