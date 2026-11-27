import { ChangeDetectionStrategy, Component, signal } from '@angular/core';

import { FeedbackDialog } from './feedback/feedback-dialog/feedback-dialog';

/** Page de démonstration du formulaire d'avis. */
@Component({
  selector: 'app-root',
  imports: [FeedbackDialog],
  templateUrl: './app.html',
  styleUrl: './app.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class App {
  protected readonly avisOuvert = signal(false);
}
