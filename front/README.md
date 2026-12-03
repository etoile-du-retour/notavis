# Formulaire d'avis (Angular)

Fenêtre modale « Laissez votre avis » qui envoie un feedback à l'API Notavis (`POST /feedback/addFeedback`).

Elle contient deux notes de 1 à 5 étoiles et un commentaire libre :

| Champ du formulaire | Champ de l'API |
|---|---|
| Qualité de nos composants | `noteComposants` |
| Qualité de notre site | `noteDocumentation` |
| Commentaires ou suggestions | `commentaire` (1000 caractères max., peut rester vide) |

Les champs `librairie` (obligatoire), `applicationUtilisatrice` et `idTicketJira` sont passés en entrée du composant.

Angular 22, composants standalone, sans zone.js, sans bibliothèque d'UI.

## Lancer la démo

```bash
# 1. L'API, depuis rest/ (profil test, port 8080)
mvn clean spring-boot:test-run -P test -Dspring-boot.run.profiles=test

# 2. Le front, depuis front/
npm install
npm start
```

Ouvrir `http://localhost:4200` puis cliquer sur « Laissez votre avis ». Le serveur de dev Angular renvoie les appels `/feedback/**` vers `http://localhost:8080` (`proxy.conf.json`). Pour viser le profil `dev` (port 8081, MySQL), lancer `npm run start:dev` à la place de `npm start` : il utilise `proxy.conf.dev.json`.

```bash
npm test        # tests unitaires (Vitest)
npm run build   # build de production dans dist/front
```

## Réutiliser le composant

Copier `src/app/feedback/` dans l'application, puis :

```ts
// app.config.ts
providers: [
  provideHttpClient(withFetch()),
  { provide: FEEDBACK_API_URL, useValue: 'https://url-de-l-api' }, // vide = même origine
]
```

```html
<button type="button" (click)="avisOuvert.set(true)">Donner mon avis</button>

<app-feedback-dialog
  [(open)]="avisOuvert"
  librairie="ma-librairie"
  applicationUtilisatrice="mon-application"
  (envoye)="onAvisEnvoye($event)"
/>
```

| Entrée / sortie | Rôle |
|---|---|
| `open` (liaison `[(open)]`) | Ouvre ou ferme la fenêtre |
| `librairie` | Bibliothèque évaluée, obligatoire |
| `applicationUtilisatrice` | Application qui affiche le formulaire, optionnelle |
| `idTicketJira` | Ticket Jira à rattacher, optionnel |
| `(envoye)` | Émis avec l'avis une fois enregistré (`201`) |

Si l'application et l'API n'ont pas la même origine, l'origine de l'application doit figurer dans `ALLOWED_ORIGINS` (`AppConfig`, côté back), sinon le navigateur bloque l'appel. Seule `http://localhost:4200` y est aujourd'hui : ajoutez l'origine exacte de chaque application qui intègre le formulaire. Attention, `http://127.0.0.1:4200` est une autre origine que `http://localhost:4200`.

## Comportement

- Les deux notes sont obligatoires. Sans elles, « Valider » affiche « Veuillez sélectionner une note. » sous chaque note manquante et n'envoie rien. Une note à 0 fausserait les moyennes du tableau de bord.
- Sous les étoiles, le libellé suit la note survolée ou choisie : « Pas de choix sélectionné », puis de « Très insatisfait » à « Très satisfait ».
- Pendant l'envoi, le formulaire est désactivé et le bouton affiche « Envoi… ». En cas de succès, un message de remerciement remplace le formulaire. En cas d'erreur, un message s'affiche et la saisie est conservée.
- La fenêtre se ferme avec ×, la touche Échap ou un clic sur le fond. À chaque ouverture, le formulaire repart vide.
- Accessibilité : `<dialog>` natif (focus piégé dans la fenêtre), chaque note est un groupe de boutons radio natifs (Tab pour y entrer, flèches pour changer la note), libellés reliés aux champs.

## Fichiers

```
src/app/feedback/
├── feedback.model.ts            # FeedbackCreation (miroir de FeedbackCreationDTO)
├── feedback.service.ts          # POST /feedback/addFeedback, jeton FEEDBACK_API_URL
├── star-rating/                 # note en étoiles, ControlValueAccessor (formControlName)
└── feedback-dialog/             # la fenêtre modale et son formulaire réactif
```

Les couleurs se règlent par variables CSS sur `app-feedback-dialog` : `--feedback-primary`, `--feedback-primary-hover`, `--feedback-text`, `--feedback-muted`, `--feedback-border`, `--feedback-error`.
