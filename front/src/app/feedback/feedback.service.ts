import { HttpClient } from '@angular/common/http';
import { Injectable, InjectionToken, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { FeedbackCreation } from './feedback.model';

/**
 * URL de base de l'API Outil Feedback, sans slash final (ex. `https://feedback.example.com`).
 * Vide par défaut : même origine que l'application, ou proxy du serveur de dev Angular.
 */
export const FEEDBACK_API_URL = new InjectionToken<string>('FEEDBACK_API_URL', {
  providedIn: 'root',
  factory: () => '',
});

@Injectable({ providedIn: 'root' })
export class FeedbackService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(FEEDBACK_API_URL);

  /** Envoie un avis. L'API répond `201 Created` sans corps. */
  envoyer(feedback: FeedbackCreation): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/feedback/addFeedback`, feedback);
  }
}
