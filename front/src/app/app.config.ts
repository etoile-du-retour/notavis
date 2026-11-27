import { provideHttpClient, withFetch } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';

import { FEEDBACK_API_URL } from './feedback/feedback.service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withFetch()),
    // Vide : les appels passent par le proxy du serveur de dev (proxy.conf.json).
    // En production, mettre l'URL de l'API (son origine doit être autorisée en CORS côté back).
    { provide: FEEDBACK_API_URL, useValue: '' },
  ],
};
