import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { FeedbackCreation } from '../feedback.model';
import { FEEDBACK_API_URL } from '../feedback.service';
import { FeedbackDialog } from './feedback-dialog';

@Component({
  imports: [FeedbackDialog],
  template: `
    <app-feedback-dialog
      [(open)]="ouvert"
      librairie="ma-librairie"
      applicationUtilisatrice="  mon-app  "
      (envoye)="recu = $event"
    />
  `,
})
class Hote {
  readonly ouvert = signal(true);
  recu?: FeedbackCreation;
}

describe('FeedbackDialog', () => {
  let http: HttpTestingController;

  beforeAll(() => {
    // jsdom n'implémente pas showModal()/close() sur <dialog>.
    HTMLDialogElement.prototype.showModal ??= function (this: HTMLDialogElement) {
      this.open = true;
    };
    HTMLDialogElement.prototype.close ??= function (this: HTMLDialogElement) {
      this.open = false;
      this.dispatchEvent(new Event('close'));
    };
  });

  function configurer() {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: FEEDBACK_API_URL, useValue: 'http://api' },
      ],
    });
    http = TestBed.inject(HttpTestingController);
  }

  async function creer() {
    const fixture = TestBed.createComponent(Hote);
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    const noter = async (groupe: number, note: number) => {
      el.querySelectorAll('app-star-rating')[groupe].querySelectorAll<HTMLInputElement>('input')[note - 1].click();
      await fixture.whenStable();
    };
    const commenter = async (texte: string) => {
      const textarea = el.querySelector('textarea')!;
      textarea.value = texte;
      textarea.dispatchEvent(new Event('input'));
      await fixture.whenStable();
    };
    const valider = async () => {
      el.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
      await fixture.whenStable();
    };
    return { fixture, el, noter, commenter, valider };
  }

  afterEach(() => http.verify());

  it("s'ouvre avec le contenu de la maquette", async () => {
    configurer();
    const { el } = await creer();
    expect(el.querySelector('dialog')?.open).toBe(true);
    expect(el.querySelector('h2')?.textContent).toContain('Laissez votre avis');
    expect(el.querySelectorAll('app-star-rating')).toHaveLength(2);
    expect(el.textContent).toContain('Comment évaluez-vous la qualité de nos composants ?');
    expect(el.textContent).toContain('Comment évaluez-vous la qualité de notre site ?');
    expect(el.textContent).toContain('Avez-vous des commentaires ou des suggestions à nous faire ?');
    expect(el.querySelector('button[type=submit]')?.textContent?.trim()).toBe('Valider');
  });

  it("n'envoie rien tant que les deux notes ne sont pas choisies", async () => {
    configurer();
    const { el, noter, valider } = await creer();
    await noter(0, 4);
    await valider();
    http.expectNone('http://api/feedback/addFeedback');
    expect(el.querySelectorAll('app-star-rating .error')).toHaveLength(1);
  });

  it("envoie l'avis puis affiche le remerciement", async () => {
    configurer();
    const { fixture, el, noter, commenter, valider } = await creer();
    await noter(0, 4);
    await noter(1, 2);
    await commenter('  Très bien  ');
    await valider();

    const req = http.expectOne('http://api/feedback/addFeedback');
    expect(req.request.method).toBe('POST');
    const attendu: FeedbackCreation = {
      librairie: 'ma-librairie',
      noteComposants: 4,
      noteDocumentation: 2,
      commentaire: 'Très bien',
      applicationUtilisatrice: 'mon-app',
    };
    expect(req.request.body).toEqual(attendu);

    req.flush(null, { status: 201, statusText: 'Created' });
    await fixture.whenStable();
    expect(el.querySelector('[role=status]')?.textContent).toContain('Merci pour votre avis');
    expect(fixture.componentInstance.recu).toEqual(attendu);
  });

  it("affiche une erreur et garde la saisie si l'API échoue", async () => {
    configurer();
    const { fixture, el, noter, valider } = await creer();
    await noter(0, 3);
    await noter(1, 3);
    await valider();
    http.expectOne('http://api/feedback/addFeedback').flush(null, { status: 500, statusText: 'Erreur' });
    await fixture.whenStable();
    expect(el.querySelector('[role=alert]')?.textContent).toContain("n'a pas pu être envoyé");
    expect(el.querySelector<HTMLInputElement>('app-star-rating input:checked')?.value).toBe('3');
  });

  it('se ferme avec le bouton × et repart vierge à la réouverture', async () => {
    configurer();
    const { fixture, el, noter } = await creer();
    await noter(0, 5);
    el.querySelector<HTMLButtonElement>('button.close')!.click();
    await fixture.whenStable();
    expect(fixture.componentInstance.ouvert()).toBe(false);
    expect(el.querySelector('dialog')?.open).toBe(false);

    fixture.componentInstance.ouvert.set(true);
    await fixture.whenStable();
    expect(el.querySelector('dialog')?.open).toBe(true);
    expect(el.querySelector('app-star-rating input:checked')).toBeNull();
  });
});
